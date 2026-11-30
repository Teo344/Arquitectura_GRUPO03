/*
 * Pagos con código QR (Persona C).
 * - /pago-qr: lee el QR con html5-qrcode 2.3.8 (cámara o foto). El contenido válido es
 *   EUREKABANK|PAY|<uuid>; al leerlo abre /pago/qr?token=<uuid>. Si no hay cámara, la página
 *   sigue funcionando con el campo para escribir el token.
 * - /pagos/comprobante: botón Imprimir.
 * Todo funciona también sin este archivo, salvo la lectura con la cámara.
 */
(function () {
    'use strict';

    var CONTENIDO_QR = /^EUREKABANK\|PAY\|([0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})$/;

    // Comprobante: imprimir
    document.querySelectorAll('[data-imprimir]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            window.print();
        });
    });

    // Escáner
    var contenedor = document.getElementById('lector');
    var estado = document.getElementById('estado-lector');
    if (!contenedor || !estado) {
        return;
    }
    var raiz = document.querySelector('[data-raiz]').dataset.raiz;

    function avisar(texto, esError) {
        estado.textContent = texto;
        estado.classList.toggle('texto-error', !!esError);
        estado.classList.toggle('secundario', !esError);
    }

    if (typeof Html5QrcodeScanner === 'undefined') {
        avisar('No se pudo cargar el lector de códigos. Escribe el token a mano.', true);
        return;
    }
    if (!window.isSecureContext) {
        avisar('La cámara solo funciona en https:// o en http://localhost. Puedes elegir una foto del código o escribir el token.', true);
    }

    var leido = false;
    var lector = new Html5QrcodeScanner('lector', {
        fps: 10,
        qrbox: { width: 240, height: 240 },
        rememberLastUsedCamera: true
    }, false);

    lector.render(function (texto) {
        if (leido) {
            return;
        }
        var coincidencia = CONTENIDO_QR.exec(String(texto || '').trim());
        if (!coincidencia) {
            avisar('Ese código no es un QR de pago de EurekaBank.', true);
            return;
        }
        leido = true;
        avisar('Código leído. Abriendo el pago...', false);
        var destino = raiz + '/pago/qr?token=' + encodeURIComponent(coincidencia[1].toLowerCase());
        lector.clear().then(function () {
            window.location.href = destino;
        }, function () {
            window.location.href = destino;
        });
    }, function () {
        // Cuadro sin código QR: se sigue leyendo.
    });
})();
