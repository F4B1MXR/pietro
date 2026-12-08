(function () {
  'use strict';

  function etiquetaCampo(form, campo) {
    var etiquetas = form.querySelectorAll('label');
    for (var i = 0; i < etiquetas.length; i++) {
      if (etiquetas[i].htmlFor === campo.id) {
        return etiquetas[i].textContent.trim().replace(/[:*]+$/, '').toLocaleLowerCase();
      }
    }
    return 'este campo';
  }

  function mensajeCampo(form, campo) {
    var valor = campo.type === 'password' ? campo.value : campo.value.trim();
    var etiqueta = etiquetaCampo(form, campo);

    if (campo.required && !valor) {
      return campo.tagName === 'SELECT'
        ? 'Selecciona ' + etiqueta + '.'
        : 'Completa el campo ' + etiqueta + '.';
    }
    if (campo.validity.typeMismatch && campo.type === 'email') {
      return 'Ingresa un correo electrónico válido.';
    }
    if (campo.validity.badInput) {
      return 'Ingresa un valor válido para ' + etiqueta + '.';
    }
    if (campo.validity.rangeUnderflow) {
      return 'El valor mínimo para ' + etiqueta + ' es ' + campo.min + '.';
    }
    if (campo.validity.rangeOverflow) {
      return 'El valor máximo para ' + etiqueta + ' es ' + campo.max + '.';
    }
    return '';
  }

  function elementoMensaje(campo) {
    var siguiente = campo.nextElementSibling;
    if (siguiente && siguiente.classList.contains('invalid-feedback')) {
      return siguiente;
    }

    var mensaje = document.createElement('div');
    mensaje.className = 'invalid-feedback';
    mensaje.id = campo.id + 'MensajeValidacion';
    campo.parentNode.insertBefore(mensaje, siguiente);

    var descritos = (campo.getAttribute('aria-describedby') || '').split(/\s+/);
    if (descritos.indexOf(mensaje.id) === -1) {
      descritos.push(mensaje.id);
      campo.setAttribute('aria-describedby', descritos.join(' ').trim());
    }
    return mensaje;
  }

  function mostrarError(campo, texto) {
    campo.classList.add('is-invalid');
    campo.setAttribute('aria-invalid', 'true');
    elementoMensaje(campo).textContent = texto;
  }

  function limpiarError(campo) {
    campo.classList.remove('is-invalid');
    campo.setAttribute('aria-invalid', 'false');
  }

  function configurarValidacion(form) {
    form.addEventListener('submit', function (e) {
      var campos = Array.prototype.slice.call(form.querySelectorAll('input, select, textarea'));
      var primeroInvalido = null;

      campos.forEach(function (campo) {
        if (campo.disabled || campo.type === 'hidden' || campo.type === 'submit' ||
            campo.type === 'button' || campo.type === 'reset') {
          return;
        }

        var mensaje = mensajeCampo(form, campo);
        if (mensaje) {
          mostrarError(campo, mensaje);
          if (!primeroInvalido) { primeroInvalido = campo; }
        } else {
          limpiarError(campo);
        }
      });

      var contrasena = form.querySelector('#contrasena');
      var confirmar = form.querySelector('#confirmarContrasena');
      if (contrasena && confirmar && (contrasena.value || confirmar.value)) {
        if (contrasena.value && !/^(?=.*[A-Za-z])(?=.*\d).{8,72}$/.test(contrasena.value)) {
          mostrarError(contrasena, 'La contraseña debe tener entre 8 y 72 caracteres, con al menos una letra y un número.');
          if (!primeroInvalido) { primeroInvalido = contrasena; }
        }
        if (!confirmar.value || contrasena.value !== confirmar.value) {
          mostrarError(confirmar, confirmar.value
            ? 'Las contraseñas no coinciden.'
            : 'Confirma la nueva contraseña.');
          if (!primeroInvalido) { primeroInvalido = confirmar; }
        }
      }

      if (primeroInvalido) {
        e.preventDefault();
        primeroInvalido.focus();
      }
    });

    form.addEventListener('input', function (e) {
      if (!e.target.matches('input, select, textarea')) { return; }
      limpiarError(e.target);
      if (e.target.id === 'contrasena' || e.target.id === 'confirmarContrasena') {
        var confirmar = form.querySelector('#confirmarContrasena');
        if (confirmar) { limpiarError(confirmar); }
      }
    });

    form.addEventListener('change', function (e) {
      if (e.target.matches('input, select, textarea')) { limpiarError(e.target); }
    });
  }

  Array.prototype.forEach.call(
    document.querySelectorAll('form[data-validacion-personalizada]'),
    configurarValidacion
  );

  var modal = document.getElementById('modalConfirmacionAccion');
  if (!modal) { return; }

  var titulo = document.getElementById('tituloConfirmacionAccion');
  var texto = document.getElementById('textoConfirmacionAccion');
  var botonConfirmar = document.getElementById('botonConfirmarAccion');
  var formularioPendiente = null;

  document.addEventListener('submit', function (e) {
    var form = e.target;
    if (!form.matches('form[data-confirmacion]')) { return; }
    if (form.dataset.confirmado === 'true') {
      delete form.dataset.confirmado;
      return;
    }

    e.preventDefault();
    formularioPendiente = form;
    titulo.textContent = form.dataset.confirmacionTitulo || 'Confirmar acción';
    texto.textContent = form.dataset.confirmacionMensaje || '¿Deseas continuar?';
    botonConfirmar.textContent = form.dataset.confirmacionBoton || 'Confirmar';
    bootstrap.Modal.getOrCreateInstance(modal).show();
  });

  botonConfirmar.addEventListener('click', function () {
    if (!formularioPendiente) { return; }
    var form = formularioPendiente;
    formularioPendiente = null;
    form.dataset.confirmado = 'true';
    bootstrap.Modal.getOrCreateInstance(modal).hide();
    form.requestSubmit();
  });
})();
