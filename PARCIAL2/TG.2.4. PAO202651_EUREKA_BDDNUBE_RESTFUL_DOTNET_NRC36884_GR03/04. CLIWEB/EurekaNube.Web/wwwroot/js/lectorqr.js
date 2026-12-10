/*
 * Pago con QR (RF-18): lee el código con html5-qrcode 2.3.8 (la misma librería del Taller 2.3),
 * desde la cámara o desde una foto. El QR del cobro trae el enlace .../PagosQR/Resolver/<token>
 * (o solo el token); al leerlo se copia en el campo "Contenido del QR o token" y se envía a validar
 * al servidor. Sin cámara o sin
 * este archivo la página sigue funcionando: se pega el contenido o el token a mano.
 */
(function () {
    'use strict';

    // El mismo formato que acepta el servidor: el enlace del cobro o solo su token (Base64Url)
    var CONTENIDO_QR = /^(https?:\/\/[^\s]+\/PagosQR\/Resolver\/)?[A-Za-z0-9_-]{8,64}$/;

    var contenedor = document.getElementById('lector');
    var estado = document.getElementById('estado-lector');
    var botonCamara = document.getElementById('abrir-camara');
    var archivo = document.getElementById('imagen-qr');
    var formulario = document.getElementById('formulario-qr');
    var campo = document.getElementById('contenido');
    if (!contenedor || !estado || !formulario || !campo) {
        return;
    }

    function avisar(texto, esError) {
        estado.textContent = texto;
        estado.classList.toggle('texto-error', !!esError);
    }

    if (typeof Html5Qrcode === 'undefined') {
        avisar('No se pudo cargar el lector de códigos. Pega el contenido del QR o su token.', true);
        botonCamara.disabled = true;
        return;
    }
    if (!window.isSecureContext) {
        avisar('La cámara solo funciona en https:// o en http://localhost. Puedes leer una foto del código o pegar su contenido.', true);
    }

    var lector = new Html5Qrcode('lector');
    var leyendo = false;
    var enviado = false;

    function usarTexto(texto) {
        var contenido = String(texto || '').trim();
        if (!CONTENIDO_QR.test(contenido)) {
            avisar('Ese código no es un QR de pago de EurekaBank.', true);
            return false;
        }
        if (enviado) {
            return true;
        }
        enviado = true;
        campo.value = contenido;
        avisar('Código leído. Validando con el banco...', false);
        var enviar = function () {
            if (typeof formulario.requestSubmit === 'function') {
                formulario.requestSubmit();
            } else {
                formulario.submit();
            }
        };
        if (leyendo) {
            lector.stop().then(enviar, enviar);
        } else {
            enviar();
        }
        return true;
    }

    botonCamara.addEventListener('click', function () {
        if (leyendo) {
            lector.stop().then(function () {
                leyendo = false;
                lector.clear();
                botonCamara.querySelector('.boton-texto-contenido').textContent = 'Abrir cámara';
                avisar('', false);
            });
            return;
        }
        avisar('Pidiendo permiso para usar la cámara...', false);
        lector.start({ facingMode: 'environment' }, { fps: 10, qrbox: { width: 240, height: 240 } },
            usarTexto, function () {
                // Cuadro sin código QR: se sigue leyendo.
            }).then(function () {
                leyendo = true;
                botonCamara.querySelector('.boton-texto-contenido').textContent = 'Cerrar cámara';
                avisar('Apunta la cámara al código QR del comercio.', false);
            }, function () {
                avisar('No se pudo abrir la cámara. Lee una foto del código o pega su contenido.', true);
            });
    });

    archivo.addEventListener('change', function () {
        if (!archivo.files || archivo.files.length === 0) {
            return;
        }
        var leer = function () {
            lector.scanFile(archivo.files[0], false).then(usarTexto, function () {
                avisar('No se encontró un código QR en esa imagen. Prueba con otra foto más nítida.', true);
            });
            archivo.value = '';
        };
        if (leyendo) {
            lector.stop().then(function () {
                leyendo = false;
                botonCamara.querySelector('.boton-texto-contenido').textContent = 'Abrir cámara';
                leer();
            });
        } else {
            leer();
        }
    });
})();
