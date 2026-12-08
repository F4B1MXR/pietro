(function () {
  'use strict';

  var form = document.getElementById('formLogin');
  if (!form) { return; }

  var correo = document.getElementById('username');
  var contrasena = document.getElementById('password');

  function mostrarError(campo, mensaje) {
    campo.classList.add('is-invalid');
    campo.setAttribute('aria-invalid', 'true');
    document.getElementById(campo.id === 'username' ? 'errorUsername' : 'errorPassword').textContent = mensaje;
  }

  function limpiarError(campo) {
    campo.classList.remove('is-invalid');
    campo.setAttribute('aria-invalid', 'false');
  }

  form.addEventListener('submit', function (e) {
    var primerCampoInvalido = null;

    if (!correo.value.trim()) {
      mostrarError(correo, 'Ingresa tu correo electrónico.');
      primerCampoInvalido = correo;
    } else if (correo.validity.typeMismatch) {
      mostrarError(correo, 'Ingresa un correo válido, por ejemplo nombre@dominio.com.');
      primerCampoInvalido = correo;
    } else {
      limpiarError(correo);
    }

    if (!contrasena.value) {
      mostrarError(contrasena, 'Ingresa tu contraseña.');
      if (!primerCampoInvalido) { primerCampoInvalido = contrasena; }
    } else {
      limpiarError(contrasena);
    }

    if (primerCampoInvalido) {
      e.preventDefault();
      primerCampoInvalido.focus();
    }
  });

  [correo, contrasena].forEach(function (campo) {
    campo.addEventListener('input', function () {
      limpiarError(campo);
    });
  });
})();
