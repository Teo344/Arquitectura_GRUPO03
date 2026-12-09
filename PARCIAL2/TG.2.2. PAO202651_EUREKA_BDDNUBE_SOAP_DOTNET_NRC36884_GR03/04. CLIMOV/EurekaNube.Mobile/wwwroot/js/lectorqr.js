/*
 * Lector del QR de cobro (RF-18) con html5-qrcode 2.3.8, la misma librería del cliente web, desde
 * la cámara del teléfono o desde una foto. El QR trae el enlace .../PagosQR/Resolver/<token> (o
 * solo el token); al leerlo se avisa a la vista Blazor (invokeMethodAsync) para validarlo con el
 * servidor. Sin cámara se puede pegar el contenido a mano.
 */
window.eurekaLector = (function () {
    'use strict';

    var CONTENIDO_QR = /^(https?:\/\/[^\s]+\/PagosQR\/Resolver\/)?[A-Za-z0-9_-]{8,64}$/;
    var lector = null;
    var leyendo = false;
    var vista = null;

    function disponible() {
        return typeof Html5Qrcode !== 'undefined';
    }

    function preparar(idContenedor, referencia) {
        vista = referencia;
        if (!lector) {
            lector = new Html5Qrcode(idContenedor);
        }
    }

    function entregar(texto) {
        var contenido = String(texto || '').trim();
        if (!CONTENIDO_QR.test(contenido)) {
            if (vista) {
                vista.invokeMethodAsync('Avisar', 'Ese código no es un QR de cobro de EurekaBank.', true);
            }
            return;
        }
        detener().then(function () {
            if (vista) {
                vista.invokeMethodAsync('CodigoLeido', contenido);
            }
        });
    }

    /** Abre la cámara trasera. Devuelve un texto de error o '' si arrancó. */
    function iniciar(idContenedor, referencia) {
        if (!disponible()) {
            return Promise.resolve('No se pudo cargar el lector de códigos. Revisa la conexión a internet o pega el contenido del QR.');
        }
        preparar(idContenedor, referencia);
        if (leyendo) {
            return Promise.resolve('');
        }
        return lector.start({ facingMode: 'environment' }, { fps: 10, qrbox: { width: 220, height: 220 } },
            entregar, function () { /* cuadro sin QR: se sigue leyendo */ })
            .then(function () { leyendo = true; return ''; },
                function () { return 'No se pudo abrir la cámara (permiso negado o sin cámara). Lee una foto del código o pega su contenido.'; });
    }

    /** Lee el QR de la imagen elegida en el input de archivo. */
    function leerArchivo(idContenedor, idArchivo, referencia) {
        var archivo = document.getElementById(idArchivo);
        if (!disponible() || !archivo || !archivo.files || archivo.files.length === 0) {
            return Promise.resolve('');
        }
        preparar(idContenedor, referencia);
        var imagen = archivo.files[0];
        archivo.value = '';
        return detener().then(function () {
            return lector.scanFile(imagen, false).then(function (texto) { entregar(texto); return ''; },
                function () { return 'No se encontró un código QR en esa imagen. Prueba con otra foto más nítida.'; });
        });
    }

    function detener() {
        if (lector && leyendo) {
            leyendo = false;
            return lector.stop().then(function () { lector.clear(); }, function () { });
        }
        return Promise.resolve();
    }

    /** La vista se cerró: se apaga la cámara y se libera el lector. */
    function liberar() {
        return detener().then(function () { lector = null; vista = null; });
    }

    return { iniciar: iniciar, leerArchivo: leerArchivo, detener: detener, liberar: liberar };
})();
