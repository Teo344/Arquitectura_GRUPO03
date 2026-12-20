/*
 * Comportamiento de las pantallas. Todo funciona también sin JavaScript: esto solo mejora la
 * interacción (indicador de espera, ver contraseña y confirmaciones).
 */
(function () {
    'use strict';

    // Mientras responde el servidor el botón muestra el indicador y se deshabilita, así no se
    // envía dos veces la misma operación (por ejemplo, la compra).
    document.querySelectorAll('form').forEach(function (formulario) {
        formulario.addEventListener('submit', function (evento) {
            var boton = evento.submitter || formulario.querySelector('[data-cargando]');
            if (boton && boton.hasAttribute('data-cargando')) {
                boton.classList.add('cargando');
                setTimeout(function () { boton.disabled = true; }, 0);
            }
        });
    });

    // Botón para mostrar u ocultar la contraseña.
    document.querySelectorAll('[data-ver-clave]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            var campo = document.getElementById(boton.getAttribute('data-ver-clave'));
            var visible = campo.type === 'password';
            campo.type = visible ? 'text' : 'password';
            boton.classList.toggle('visible', visible);
            var texto = visible ? 'Ocultar contraseña' : 'Mostrar contraseña';
            boton.title = texto;
            boton.setAttribute('aria-label', texto);
            campo.focus();
        });
    });

    // Eliminar pide confirmación antes de enviar.
    document.querySelectorAll('[data-confirmar]').forEach(function (boton) {
        boton.addEventListener('click', function (evento) {
            if (!window.confirm(boton.getAttribute('data-confirmar'))) {
                evento.preventDefault();
            }
        });
    });

    // Las listas desplegables con data-enviar envían su formulario al cambiar (forma de pago, cuotas).
    document.querySelectorAll('select[data-enviar]').forEach(function (lista) {
        lista.addEventListener('change', function () { lista.form.submit(); });
    });

    // Diálogo de confirmación: llega abierto desde el servidor; aquí se vuelve modal y Esc cancela.
    var dialogo = document.querySelector('dialog[data-modal]');
    if (dialogo && typeof dialogo.showModal === 'function') {
        dialogo.close();
        dialogo.setAttribute('data-abierto', '');
        dialogo.showModal();
        dialogo.addEventListener('cancel', function (evento) {
            evento.preventDefault();
            window.location.href = dialogo.getAttribute('data-cancelar');
        });
    }
    // Cuenta regresiva de una reserva o de un cobro QR (data-vence: fecha y hora); al terminar se recarga.
    document.querySelectorAll('[data-vence]').forEach(function (texto) {
        var fin = new Date(texto.getAttribute('data-vence')).getTime();
        if (isNaN(fin) || fin <= Date.now()) {
            return;
        }
        var reloj = setInterval(mostrar, 1000);
        function mostrar() {
            var faltan = Math.ceil((fin - Date.now()) / 1000);
            if (faltan <= 0) {
                clearInterval(reloj);
                window.location.reload();
                return;
            }
            texto.textContent = Math.floor(faltan / 60) + ':' + String(faltan % 60).padStart(2, '0') + ' min';
        }
        mostrar();
    });

    // Cobro QR pendiente: si se paga o se cancela desde otro equipo, la página se actualiza sola.
    var cobro = document.querySelector('[data-cobro]');
    if (cobro) {
        setInterval(function () {
            fetch(cobro.getAttribute('data-cobro')).then(function (respuesta) {
                return respuesta.ok && !respuesta.redirected ? respuesta.text() : 'PENDIENTE';
            }).then(function (estado) {
                if (estado !== 'PENDIENTE') {
                    window.location.reload();
                }
            }).catch(function () {
                // Sin conexión: se intenta de nuevo en el siguiente turno
            });
        }, 5000);
    }

})();
