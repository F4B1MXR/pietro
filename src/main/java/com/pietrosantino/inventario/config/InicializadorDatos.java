package com.pietrosantino.inventario.config;

import com.pietrosantino.inventario.model.Categoria;
import com.pietrosantino.inventario.model.Tienda;
import com.pietrosantino.inventario.model.Usuario;
import com.pietrosantino.inventario.model.enums.EstadoTienda;
import com.pietrosantino.inventario.model.enums.EstadoUsuario;
import com.pietrosantino.inventario.model.enums.Rol;
import com.pietrosantino.inventario.repository.CategoriaRepository;
import com.pietrosantino.inventario.repository.TiendaRepository;
import com.pietrosantino.inventario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Carga inicial idempotente: solo inserta cuando la tabla correspondiente está vacía.
 * Los nombres de categorías y tiendas son un punto de partida: ajústelos desde la base de datos.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.datos-iniciales.habilitado", havingValue = "true", matchIfMissing = true)
public class InicializadorDatos implements CommandLineRunner {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final Pattern POLITICA = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,72}$");

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final TiendaRepository tiendaRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.nombre:Administrador}")
    private String adminNombre;

    @Value("${app.admin.correo}")
    private String adminCorreo;

    @Value("${app.admin.contrasena:}")
    private String adminContrasena;

    @Override
    public void run(String... args) {
        crearAdministradorInicial();
        crearCategorias();
        crearTiendas();
    }

    private void crearAdministradorInicial() {
        if (usuarioRepository.count() > 0) return;

        boolean generada = adminContrasena == null || adminContrasena.isBlank();
        String clave = generada ? generarClave() : adminContrasena;

        Usuario admin = new Usuario();
        admin.setNombre(adminNombre);
        admin.setCorreo(adminCorreo.trim().toLowerCase());
        admin.setContrasena(passwordEncoder.encode(clave));
        admin.setRol(Rol.ADMINISTRADOR);
        admin.setEstado(EstadoUsuario.ACTIVO);
        usuarioRepository.save(admin);

        if (generada) {
            log.warn("""

                    ================ ADMINISTRADOR INICIAL CREADO ================
                      Correo:      {}
                      Contraseña:  {}
                      Se muestra UNA sola vez. Cámbiela al ingresar (menú superior > su nombre).
                    ==============================================================
                    """, admin.getCorreo(), clave);
        } else {
            log.info("Administrador inicial creado: {} (contraseña tomada de la configuración)", admin.getCorreo());
        }
    }

    private void crearCategorias() {
        if (categoriaRepository.count() > 0) return;
        List<String[]> datos = List.of(
                new String[]{"Camisas", "Camisas de algodón"},
                new String[]{"Pantalones", "Pantalones de vestir y casuales"},
                new String[]{"Correas", "Correas y cinturones"},
                new String[]{"Accesorios", "Otros accesorios"});
        for (String[] d : datos) {
            Categoria c = new Categoria();
            c.setNombreCategoria(d[0]);
            c.setDescripcion(d[1]);
            categoriaRepository.save(c);
        }
        log.info("Categorías iniciales creadas: {}", datos.size());
    }

    private void crearTiendas() {
        if (tiendaRepository.count() > 0) return;
        crearTienda("Almacén Central", "Gamarra, Lima");
        for (int i = 1; i <= 4; i++) {
            crearTienda("Tienda Gamarra " + i, "Gamarra, Lima");
        }
        log.info("Tiendas iniciales creadas (almacén central + 4 sucursales)");
    }

    private void crearTienda(String nombre, String ubicacion) {
        Tienda t = new Tienda();
        t.setNombre(nombre);
        t.setUbicacion(ubicacion);
        t.setEstado(EstadoTienda.OPERATIVA);
        tiendaRepository.save(t);
    }

    private String generarClave() {
        SecureRandom azar = new SecureRandom();
        String clave;
        do {
            StringBuilder sb = new StringBuilder(16);
            for (int i = 0; i < 16; i++) sb.append(ALFABETO.charAt(azar.nextInt(ALFABETO.length())));
            clave = sb.toString();
        } while (!POLITICA.matcher(clave).matches());
        return clave;
    }
}
