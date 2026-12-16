window.eurekaLectorQr = (function () {
    'use strict';
    var lector = null;
    var leyendo = false;
    var elementoActivo = null;

    function asegurar(id) {
        if (typeof Html5Qrcode === 'undefined') return null;
        var el = document.getElementById(id);
        if (!el) return null;
        if (!lector || elementoActivo !== el) {
            lector = new Html5Qrcode(id);
            elementoActivo = el;
        }
        return lector;
    }

    async function detener() {
        if (lector && leyendo) {
            try { await lector.stop(); } catch (e) { }
            try { lector.clear(); } catch (e) { }
        }
        leyendo = false;
    }

    async function iniciarCamara(id, dotNetRef) {
        var instancia = asegurar(id);
        if (!instancia) {
            if (dotNetRef) await dotNetRef.invokeMethodAsync('AlErrorLector', 'No se pudo cargar la librería del lector QR. Pega el contenido o usa una foto.');
            return false;
        }
        if (leyendo) {
            await detener();
            return false;
        }
        try {
            await instancia.start(
                { facingMode: 'environment' },
                { fps: 10, qrbox: { width: 240, height: 240 } },
                async function (texto) {
                    if (!leyendo) return;
                    await detener();
                    if (dotNetRef) await dotNetRef.invokeMethodAsync('AlLeerQr', String(texto || '').trim());
                },
                function () { }
            );
            leyendo = true;
            return true;
        } catch (err) {
            leyendo = false;
            if (dotNetRef) await dotNetRef.invokeMethodAsync('AlErrorLector', 'No se pudo abrir la cámara. Puedes leer una foto del QR o pegar el contenido.');
            return false;
        }
    }

    async function leerArchivo(inputId, lectorId, dotNetRef) {
        var input = document.getElementById(inputId);
        if (!input || !input.files || input.files.length === 0) return;
        var archivo = input.files[0];
        input.value = '';
        await detener();
        var instancia = asegurar(lectorId);
        if (!instancia) {
            if (dotNetRef) await dotNetRef.invokeMethodAsync('AlErrorLector', 'No se pudo cargar la librería del lector QR.');
            return;
        }
        try {
            var texto = await instancia.scanFile(archivo, false);
            if (dotNetRef) await dotNetRef.invokeMethodAsync('AlLeerQr', String(texto || '').trim());
        } catch (err) {
            if (dotNetRef) await dotNetRef.invokeMethodAsync('AlErrorLector', 'No se encontró un código QR en esa imagen. Prueba con otra foto más nítida.');
        }
    }

    async function liberar() {
        await detener();
        lector = null;
        elementoActivo = null;
    }

    return { iniciarCamara: iniciarCamara, detener: detener, leerArchivo: leerArchivo, liberar: liberar };
})();
