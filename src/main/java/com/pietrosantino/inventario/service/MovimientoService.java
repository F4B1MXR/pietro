package com.pietrosantino.inventario.service;

import com.pietrosantino.inventario.dto.*;
import com.pietrosantino.inventario.exception.*;
import com.pietrosantino.inventario.model.*;
import com.pietrosantino.inventario.model.enums.*;
import com.pietrosantino.inventario.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.*;

/**
 * CU-03 (registrar entrada) y CU-04 (registrar salida).
 *
 * Garantías:
 *  - Atomicidad: Movimiento + Detalles + actualización de stock se confirman juntos o ninguno.
 *  - Sin stock negativo: se valida TODO antes de modificar nada, con las filas bloqueadas.
 *  - Concurrencia: SELECT ... FOR UPDATE sobre cada variante, siempre en orden alfabético
 *    de código para evitar deadlocks entre transacciones que tocan las mismas variantes.
 */
@Service
@RequiredArgsConstructor
public class MovimientoService {

    private static final Set<MotivoMovimiento> MOTIVOS_ENTRADA = EnumSet.of(
            MotivoMovimiento.CONFECCION_PROPIA,
            MotivoMovimiento.COMPRA_TERCEROS,
            MotivoMovimiento.AJUSTE_INVENTARIO);

    private static final Set<MotivoMovimiento> MOTIVOS_SALIDA = EnumSet.of(
            MotivoMovimiento.TRASLADO_TIENDA,
            MotivoMovimiento.MERMA,
            MotivoMovimiento.AJUSTE_INVENTARIO);

    /** Motivos que exigen observaciones para dejar rastro de auditoría. */
    private static final Set<MotivoMovimiento> MOTIVOS_CON_OBSERVACION = EnumSet.of(
            MotivoMovimiento.MERMA,
            MotivoMovimiento.AJUSTE_INVENTARIO);

    private final MovimientoRepository movimientoRepository;
    private final ProductoVariacionRepository variacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final TiendaRepository tiendaRepository;

    /** Una línea ya resuelta: variante bloqueada + cantidad total consolidada. */
    private record Linea(ProductoVariacion variacion, int cantidad) {
    }

    // ------------------------------------------------------------------
    // API pública
    // ------------------------------------------------------------------

    @Transactional(rollbackFor = Exception.class)
    public MovimientoResultado registrarEntrada(MovimientoRequest request, Integer idUsuario) {
        return registrar(TipoMovimiento.ENTRADA, request, idUsuario);
    }

    @Transactional(rollbackFor = Exception.class)
    public MovimientoResultado registrarSalida(MovimientoRequest request, Integer idUsuario) {
        return registrar(TipoMovimiento.SALIDA, request, idUsuario);
    }

    // ------------------------------------------------------------------
    // Consultas de apoyo para la capa web
    // ------------------------------------------------------------------

    /** Motivos válidos para el tipo indicado (la vista los usa para llenar el desplegable). */
    public static Set<MotivoMovimiento> motivosPermitidos(TipoMovimiento tipo) {
        return Collections.unmodifiableSet(tipo == TipoMovimiento.ENTRADA ? MOTIVOS_ENTRADA : MOTIVOS_SALIDA);
    }

    /** Últimos 200 movimientos; tipo null = todos. */
    @Transactional(readOnly = true)
    public List<Movimiento> listarHistorial(TipoMovimiento tipo) {
        Pageable limite = PageRequest.of(0, 200);
        return (tipo == null)
                ? movimientoRepository.listarRecientes(limite)
                : movimientoRepository.listarRecientesPorTipo(tipo, limite);
    }

    @Transactional(readOnly = true)
    public Movimiento obtenerDetalle(Integer idMovimiento) {
        return movimientoRepository.buscarDetalle(idMovimiento)
                .orElseThrow(() -> new RecursoNoEncontradoException("Movimiento no encontrado: " + idMovimiento));
    }

    @Transactional(readOnly = true)
    public List<Tienda> listarTiendasOperativas() {
        return tiendaRepository.findByEstado(EstadoTienda.OPERATIVA);
    }

    // ------------------------------------------------------------------
    // Lógica común
    // ------------------------------------------------------------------

    private MovimientoResultado registrar(TipoMovimiento tipo, MovimientoRequest request, Integer idUsuario) {
        validarSolicitud(tipo, request);

        Usuario usuario = obtenerUsuarioActivo(idUsuario);
        Tienda tienda = resolverTienda(request);

        // 1) Consolidar códigos repetidos y bloquear filas en orden determinista
        Map<String, Integer> cantidadesPorCodigo = consolidarPorCodigo(request.getItems());
        Collection<Linea> lineas = bloquearVariaciones(cantidadesPorCodigo);

        // 2) Validar ANTES de tocar el stock (todo o nada)
        if (tipo == TipoMovimiento.SALIDA) {
            validarStockSuficiente(lineas);
        }

        // 3) Construir cabecera + detalles y aplicar el stock
        Movimiento movimiento = new Movimiento();
        movimiento.setTipoMovimiento(tipo);
        movimiento.setMotivo(request.getMotivo());
        movimiento.setObservaciones(limpiar(request.getObservaciones()));
        movimiento.setUsuario(usuario);
        movimiento.setTienda(tienda);

        int totalUnidades = 0;
        List<AlertaStock> alertas = new ArrayList<>();

        for (Linea linea : lineas) {
            ProductoVariacion variacion = linea.variacion();

            if (tipo == TipoMovimiento.ENTRADA) {
                variacion.incrementarStock(linea.cantidad());
            } else {
                variacion.descontarStock(linea.cantidad()); // segunda barrera de seguridad
            }

            DetalleMovimiento detalle = new DetalleMovimiento();
            detalle.setVariacion(variacion);
            detalle.setCantidad(linea.cantidad());
            movimiento.addDetalle(detalle);

            totalUnidades += linea.cantidad();

            if (variacion.isStockBajo()) {
                alertas.add(new AlertaStock(
                        variacion.getCodigoVariacion(),
                        variacion.getProducto().getModelo(),
                        variacion.getTalla(),
                        variacion.getColor(),
                        variacion.getStockActual(),
                        variacion.getStockMinimo()));
            }
        }

        // Las variantes son entidades gestionadas: el flush del commit persiste su nuevo stock.
        Movimiento guardado = movimientoRepository.save(movimiento);

        return new MovimientoResultado(guardado.getId(), lineas.size(), totalUnidades, alertas);
    }

    // ------------------------------------------------------------------
    // Validaciones y utilidades
    // ------------------------------------------------------------------

    private void validarSolicitud(TipoMovimiento tipo, MovimientoRequest request) {
        if (request == null || request.getMotivo() == null) {
            throw new OperacionInvalidaException("El motivo del movimiento es obligatorio");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new OperacionInvalidaException("Debe registrar al menos un ítem");
        }

        Set<MotivoMovimiento> permitidos = motivosPermitidos(tipo);
        if (!permitidos.contains(request.getMotivo())) {
            throw new OperacionInvalidaException("El motivo " + request.getMotivo()
                    + " no es válido para una " + tipo.name().toLowerCase());
        }

        if (MOTIVOS_CON_OBSERVACION.contains(request.getMotivo())
                && limpiar(request.getObservaciones()) == null) {
            throw new OperacionInvalidaException(
                    "Las observaciones son obligatorias para el motivo " + request.getMotivo());
        }

        for (ItemMovimiento item : request.getItems()) {
            if (item == null || item.getCodigoVariacion() == null || item.getCodigoVariacion().isBlank()) {
                throw new OperacionInvalidaException("Todos los ítems deben indicar el código de variación");
            }
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new OperacionInvalidaException("La cantidad de " + item.getCodigoVariacion()
                        + " debe ser mayor a 0");
            }
        }
    }

    private Usuario obtenerUsuarioActivo(Integer idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + idUsuario));
        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw new OperacionInvalidaException("El usuario está inactivo y no puede registrar movimientos");
        }
        return usuario;
    }

    /** La tienda solo aplica (y es obligatoria) en traslados; debe estar operativa. */
    private Tienda resolverTienda(MovimientoRequest request) {
        boolean esTraslado = request.getMotivo() == MotivoMovimiento.TRASLADO_TIENDA;

        if (!esTraslado) {
            if (request.getIdTienda() != null) {
                throw new OperacionInvalidaException("Solo los traslados a tienda llevan tienda destino");
            }
            return null;
        }
        if (request.getIdTienda() == null) {
            throw new OperacionInvalidaException("Debe seleccionar la tienda destino del traslado");
        }
        Tienda tienda = tiendaRepository.findById(request.getIdTienda())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Tienda no encontrada: " + request.getIdTienda()));
        if (tienda.getEstado() != EstadoTienda.OPERATIVA) {
            throw new OperacionInvalidaException("La tienda " + tienda.getNombre() + " no está operativa");
        }
        return tienda;
    }

    /** Suma cantidades de códigos repetidos. TreeMap = orden alfabético = orden de bloqueo estable. */
    private Map<String, Integer> consolidarPorCodigo(List<ItemMovimiento> items) {
        Map<String, Integer> resultado = new TreeMap<>();
        for (ItemMovimiento item : items) {
            resultado.merge(item.getCodigoVariacion().trim(), item.getCantidad(), Integer::sum);
        }
        return resultado;
    }

    /**
     * Carga cada variante con bloqueo pesimista. Si faltan códigos, informa todos a la vez.
     * Se consolida por id por si dos códigos distintos (p. ej. mayúsculas/minúsculas con
     * collation insensible) apuntan a la misma fila.
     */
    private Collection<Linea> bloquearVariaciones(Map<String, Integer> cantidadesPorCodigo) {
        Map<Integer, Linea> porId = new LinkedHashMap<>();
        List<String> noEncontrados = new ArrayList<>();

        cantidadesPorCodigo.forEach((codigo, cantidad) -> {
            Optional<ProductoVariacion> encontrada = variacionRepository.findByCodigoVariacionForUpdate(codigo);
            if (encontrada.isEmpty()) {
                noEncontrados.add(codigo);
                return;
            }
            ProductoVariacion v = encontrada.get();
            porId.merge(v.getId(), new Linea(v, cantidad),
                    (a, b) -> new Linea(a.variacion(), a.cantidad() + b.cantidad()));
        });

        if (!noEncontrados.isEmpty()) {
            throw new RecursoNoEncontradoException(
                    "No existen las variaciones con código: " + String.join(", ", noEncontrados));
        }
        return porId.values();
    }

    private void validarStockSuficiente(Collection<Linea> lineas) {
        List<FaltanteStock> faltantes = new ArrayList<>();
        for (Linea linea : lineas) {
            int disponible = linea.variacion().getStockActual();
            if (disponible < linea.cantidad()) {
                faltantes.add(new FaltanteStock(
                        linea.variacion().getCodigoVariacion(), disponible, linea.cantidad()));
            }
        }
        if (!faltantes.isEmpty()) {
            throw new StockInsuficienteException(faltantes);
        }
    }

    private String limpiar(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }
}
