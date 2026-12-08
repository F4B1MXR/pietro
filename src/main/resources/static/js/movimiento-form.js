/**
 * Formulario de entradas/salidas:
 *  - filas dinámicas con índices contiguos (items[0], items[1], ...) para el binding de Spring
 *  - Enter en la cantidad crea/avanza de fila (carga rápida con teclado)
 *  - la tienda destino solo aplica (y se envía) en traslados
 *  - observaciones obligatorias en Merma y Ajuste de inventario
 *  - al enviar: descarta filas totalmente vacías y confirma las salidas
 */
(function () {
  'use strict';

  var form = document.getElementById('formMovimiento');
  if (!form) { return; }

  var cuerpo = document.getElementById('filasItems');
  var plantilla = document.getElementById('plantillaFila');
  var catalogo = document.getElementById('catalogoVariaciones');
  var btnAgregar = document.getElementById('btnAgregar');
  var selMotivo = document.getElementById('motivo');
  var obs = document.getElementById('observaciones');
  var ayudaObs = document.getElementById('ayudaObservaciones');
  var bloqueTienda = document.getElementById('bloqueTienda');   // solo existe en salidas
  var selTienda = document.getElementById('idTienda');
  var modalConfirmacion = document.getElementById('confirmarSalidaModal');
  var cantidadItemsConfirmar = document.getElementById('cantidadItemsConfirmar');
  var btnConfirmarSalida = document.getElementById('btnConfirmarSalida');
  var opcionesCatalogo = Array.prototype.slice.call(catalogo.content.querySelectorAll('[data-codigo]'));
  var confirmarEnvio = false;

  function filas() { return cuerpo.querySelectorAll('tr.fila-item'); }

  function marcarErrorSelector(selector) {
    selector.classList.add('is-invalid');
    selector.setAttribute('aria-invalid', 'true');
    selector.focus();
  }

  function limpiarErrorSelector(selector) {
    if (!selector) { return; }
    selector.classList.remove('is-invalid');
    selector.setAttribute('aria-invalid', 'false');
  }

  function validarSelector(selector) {
    if (!selector || !selector.required || selector.value) {
      limpiarErrorSelector(selector);
      return true;
    }

    marcarErrorSelector(selector);
    return false;
  }

  function normalizar(valor) {
    return valor.trim().toLocaleLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '');
  }

  function buscarVariacion(valor) {
    var buscado = normalizar(valor);
    if (!buscado) { return null; }
    return opcionesCatalogo.find(function (opcion) {
      return normalizar(opcion.dataset.label) === buscado ||
             normalizar(opcion.dataset.codigo) === buscado;
    }) || null;
  }

  function cerrarSugerencias(input) {
    var lista = input.closest('.buscador-producto').querySelector('.sugerencias-producto');
    lista.classList.add('d-none');
    lista.innerHTML = '';
    delete lista.dataset.indiceActivo;
    input.setAttribute('aria-expanded', 'false');
    input.removeAttribute('aria-activedescendant');
  }

  function mostrarSugerencias(input) {
    var lista = input.closest('.buscador-producto').querySelector('.sugerencias-producto');
    var consulta = normalizar(input.value);
    var coincidencias = opcionesCatalogo.filter(function (opcion) {
      return !consulta || normalizar(opcion.dataset.label).includes(consulta);
    }).slice(0, 8);

    lista.innerHTML = '';
    delete lista.dataset.indiceActivo;
    input.removeAttribute('aria-activedescendant');

    if (!coincidencias.length) {
      if (!consulta && opcionesCatalogo.length === 0) {
        cerrarSugerencias(input);
        return;
      }
      var vacio = document.createElement('div');
      vacio.className = 'sin-sugerencias';
      vacio.textContent = 'No encontramos coincidencias. Prueba con otro nombre, talla o código.';
      lista.appendChild(vacio);
    } else {
      coincidencias.forEach(function (opcion, indice) {
        var boton = document.createElement('button');
        boton.type = 'button';
        boton.className = 'opcion-sugerencia';
        boton.id = lista.id + '-opcion-' + indice;
        boton.dataset.codigo = opcion.dataset.codigo;
        boton.setAttribute('role', 'option');
        boton.setAttribute('aria-selected', 'false');

        var titulo = document.createElement('span');
        titulo.className = 'opcion-sugerencia-titulo';
        titulo.textContent = opcion.dataset.modelo + ' · ' + opcion.dataset.talla + ' · ' + opcion.dataset.color;

        var detalle = document.createElement('span');
        detalle.className = 'opcion-sugerencia-detalle';
        detalle.textContent = opcion.dataset.codigo + ' · Disponible: ' + opcion.dataset.stock;

        boton.appendChild(titulo);
        boton.appendChild(detalle);
        lista.appendChild(boton);
      });
    }

    lista.classList.remove('d-none');
    input.setAttribute('aria-expanded', 'true');
  }

  function seleccionarVariacion(input, codigo) {
    var opcion = buscarVariacion(codigo);
    if (!opcion) { return; }
    input.value = opcion.dataset.label;
    actualizarProducto(input);
    cerrarSugerencias(input);
    input.focus();
  }

  function moverSeleccion(input, direccion) {
    var lista = input.closest('.buscador-producto').querySelector('.sugerencias-producto');
    if (lista.classList.contains('d-none')) { mostrarSugerencias(input); }
    var botones = lista.querySelectorAll('.opcion-sugerencia');
    if (!botones.length) { return; }

    var actual = Number(lista.dataset.indiceActivo);
    if (!Number.isInteger(actual)) { actual = direccion > 0 ? -1 : botones.length; }
    var siguiente = Math.max(0, Math.min(botones.length - 1, actual + direccion));
    lista.dataset.indiceActivo = siguiente;
    botones.forEach(function (boton, indice) {
      var activo = indice === siguiente;
      boton.classList.toggle('activo', activo);
      boton.setAttribute('aria-selected', String(activo));
    });
    input.setAttribute('aria-activedescendant', botones[siguiente].id);
  }

  function actualizarProducto(input) {
    var tr = input.closest('tr');
    var codigo = tr.querySelector('.campo-codigo');
    var detalle = tr.querySelector('.detalle-variacion');
    var opcion = buscarVariacion(input.value);

    codigo.value = opcion ? opcion.dataset.codigo : '';
    input.setCustomValidity(input.value.trim() && !opcion
      ? 'Selecciona una variación del catálogo o escribe su código exacto.'
      : '');
    detalle.textContent = opcion
      ? 'Código: ' + opcion.dataset.codigo + ' · Stock actual: ' + opcion.dataset.stock + ' unidades.'
      : '';
  }

  function reindexar() {
    filas().forEach(function (tr, i) {
      var producto = tr.querySelector('.campo-producto');
      var cod = tr.querySelector('.campo-codigo');
      var cant = tr.querySelector('.campo-cantidad');
      var sugerencias = tr.querySelector('.sugerencias-producto');
      producto.id = 'producto' + i;
      sugerencias.id = 'sugerenciasProducto' + i;
      producto.setAttribute('aria-controls', sugerencias.id);
      cod.name = 'items[' + i + '].codigoVariacion';
      cod.id = 'items' + i + '.codigoVariacion';
      cant.name = 'items[' + i + '].cantidad';
      cant.id = 'items' + i + '.cantidad';
    });
  }

  function agregarFila() {
    cuerpo.appendChild(plantilla.content.cloneNode(true));
    reindexar();
    var todas = filas();
    todas[todas.length - 1].querySelector('.campo-producto').focus();
  }

  function filaVacia(tr) {
    return tr.querySelector('.campo-producto').value.trim() === '' &&
           tr.querySelector('.campo-cantidad').value.trim() === '';
  }

  btnAgregar.addEventListener('click', agregarFila);

  cuerpo.addEventListener('input', function (e) {
    if (e.target.classList.contains('campo-producto')) {
      actualizarProducto(e.target);
      mostrarSugerencias(e.target);
    }
  });

  cuerpo.addEventListener('change', function (e) {
    if (e.target.classList.contains('campo-producto')) {
      actualizarProducto(e.target);
    }
  });

  cuerpo.addEventListener('focusin', function (e) {
    if (e.target.classList.contains('campo-producto')) {
      mostrarSugerencias(e.target);
    }
  });

  cuerpo.addEventListener('focusout', function (e) {
    if (e.target.classList.contains('campo-producto')) {
      cerrarSugerencias(e.target);
    }
  });

  cuerpo.addEventListener('mousedown', function (e) {
    if (e.target.closest('.opcion-sugerencia')) { e.preventDefault(); }
  });

  cuerpo.addEventListener('click', function (e) {
    var sugerencia = e.target.closest('.opcion-sugerencia');
    if (sugerencia) {
      seleccionarVariacion(sugerencia.closest('tr').querySelector('.campo-producto'), sugerencia.dataset.codigo);
      return;
    }

    var btn = e.target.closest('.btn-quitar');
    if (!btn) { return; }
    var tr = btn.closest('tr');
    if (filas().length > 1) {
      tr.remove();
    } else {
      var producto = tr.querySelector('.campo-producto');
      producto.value = '';
      producto.setCustomValidity('');
      cerrarSugerencias(producto);
      tr.querySelector('.campo-codigo').value = '';
      tr.querySelector('.detalle-variacion').textContent = '';
      tr.querySelector('.campo-cantidad').value = '';
    }
    reindexar();
  });

  cuerpo.addEventListener('keydown', function (e) {
    if (e.target.classList.contains('campo-producto')) {
      if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        e.preventDefault();
        moverSeleccion(e.target, e.key === 'ArrowDown' ? 1 : -1);
      } else if (e.key === 'Escape') {
        cerrarSugerencias(e.target);
      } else if (e.key === 'Enter') {
        var lista = e.target.closest('.buscador-producto').querySelector('.sugerencias-producto');
        if (!lista.classList.contains('d-none')) {
          var activa = lista.querySelector('.opcion-sugerencia.activo') ||
                       lista.querySelector('.opcion-sugerencia');
          if (activa) {
            e.preventDefault();
            seleccionarVariacion(e.target, activa.dataset.codigo);
          }
        }
      }
      return;
    }

    if (e.key !== 'Enter' || !e.target.classList.contains('campo-cantidad')) { return; }
    e.preventDefault();
    var tr = e.target.closest('tr');
    var todas = Array.prototype.slice.call(filas());
    var idx = todas.indexOf(tr);
    if (idx === todas.length - 1) {
      agregarFila();
    } else {
      todas[idx + 1].querySelector('.campo-producto').focus();
    }
  });

  document.addEventListener('click', function (e) {
    if (e.target.closest('.buscador-producto')) { return; }
    Array.prototype.forEach.call(cuerpo.querySelectorAll('.campo-producto'), cerrarSugerencias);
  });

  function actualizarMotivo() {
    var m = selMotivo.value;

    if (bloqueTienda && selTienda) {
      var esTraslado = (m === 'TRASLADO_TIENDA');
      bloqueTienda.classList.toggle('d-none', !esTraslado);
      selTienda.disabled = !esTraslado;      // un select deshabilitado no se envía
      selTienda.required = esTraslado;
    }

    var exige = (m === 'MERMA' || m === 'AJUSTE_INVENTARIO');
    obs.required = exige;
    ayudaObs.classList.toggle('text-danger', exige);
    ayudaObs.textContent = exige
      ? 'Obligatorio para este motivo: deje constancia de lo ocurrido.'
      : 'Opcional.';

    if (!esTraslado && selTienda) { limpiarErrorSelector(selTienda); }
  }

  selMotivo.addEventListener('change', function () {
    limpiarErrorSelector(selMotivo);
    actualizarMotivo();
  });
  if (selTienda) {
    selTienda.addEventListener('change', function () {
      limpiarErrorSelector(selTienda);
    });
  }

  form.addEventListener('submit', function (e) {
    // Descartar filas vacías (dejando al menos una para que el servidor muestre el error)
    Array.prototype.slice.call(filas()).forEach(function (tr) {
      if (filas().length > 1 && filaVacia(tr)) { tr.remove(); }
    });
    filas().forEach(function (tr) {
      var producto = tr.querySelector('.campo-producto');
      producto.value = producto.value.trim();
      actualizarProducto(producto);
    });
    reindexar();

    if (!validarSelector(selMotivo) || !validarSelector(selTienda)) {
      e.preventDefault();
      return;
    }
    if (!form.reportValidity()) {
      e.preventDefault();
      return;
    }

    if (form.dataset.confirmar !== 'true') { return; }
    if (confirmarEnvio) {
      confirmarEnvio = false;
      return;
    }

    e.preventDefault();
    cantidadItemsConfirmar.textContent = filas().length;
    bootstrap.Modal.getOrCreateInstance(modalConfirmacion).show();
  });

  btnConfirmarSalida.addEventListener('click', function () {
    confirmarEnvio = true;
    bootstrap.Modal.getOrCreateInstance(modalConfirmacion).hide();
    form.requestSubmit();
  });

  reindexar();
  filas().forEach(function (tr) {
    var producto = tr.querySelector('.campo-producto');
    var codigo = tr.querySelector('.campo-codigo').value;
    var opcion = buscarVariacion(codigo);
    if (opcion) { producto.value = opcion.dataset.label; }
    actualizarProducto(producto);
  });
  actualizarMotivo();
})();
