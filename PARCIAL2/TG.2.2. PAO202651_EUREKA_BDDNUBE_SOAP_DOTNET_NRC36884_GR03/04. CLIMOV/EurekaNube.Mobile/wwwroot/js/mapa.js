/*
 * Mapa de agencias (RF-11 a RF-13) con Leaflet 1.9.4 y mosaicos de OpenStreetMap, como en el
 * cliente web. Solo dibuja los datos que la vista recibe del servidor SOAP: las agencias, la
 * agencia más conveniente y la línea de cada ruta (la elegida resaltada). El teléfono nunca llama
 * a OSRM: la ruta la calcula el servidor. Tocar el mapa fija el origen y tocar una agencia la
 * elige (avisa a la vista Blazor con invokeMethodAsync). Los textos se insertan con textContent.
 */
window.eurekaMapa = (function () {
    'use strict';

    var QUITO = [-0.2, -78.5];
    var mapa = null;
    var capas = null;
    var vista = null;

    function crear(contenedor) {
        mapa = L.map(contenedor).setView(QUITO, 12);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        }).addTo(mapa);
        capas = L.layerGroup().addTo(mapa);
        mapa.on('click', function (evento) {
            if (vista) {
                vista.invokeMethodAsync('FijarOrigen', evento.latlng.lat, evento.latlng.lng);
            }
        });
    }

    /** Dibuja de nuevo agencias, origen y ruta. Devuelve false si Leaflet no cargó (sin internet). */
    function dibujar(idContenedor, json, referencia) {
        var contenedor = document.getElementById(idContenedor);
        if (!contenedor) {
            return false;
        }
        if (typeof L === 'undefined') {
            contenedor.textContent = 'No se pudo cargar el mapa. Revisa la conexión a internet; puedes calcular la ruta igual con el formulario.';
            return false;
        }
        vista = referencia;
        if (!mapa || mapa.getContainer() !== contenedor) {
            if (mapa) {
                mapa.remove();
            }
            crear(contenedor);
        }
        capas.clearLayers();
        mapa.invalidateSize();

        var datos = JSON.parse(json);
        var limites = [];
        var recomendada = null;
        (datos.agencias || []).forEach(function (agencia) {
            var punto = [agencia.lat, agencia.lon];
            limites.push(punto);
            var popup = document.createElement('div');
            var nombre = document.createElement('strong');
            nombre.textContent = agencia.nombre;
            var direccion = document.createElement('div');
            direccion.textContent = agencia.direccion || '';
            var boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'eb-boton eb-boton--primario eb-espacio-xs';
            boton.style.height = '36px';
            boton.textContent = 'Ir a esta agencia';
            boton.addEventListener('click', function () {
                mapa.closePopup();
                if (vista) {
                    vista.invokeMethodAsync('ElegirAgencia', agencia.codigo);
                }
            });
            popup.appendChild(nombre);
            popup.appendChild(direccion);
            popup.appendChild(boton);
            var marcador = L.marker(punto, { title: agencia.nombre }).addTo(capas).bindPopup(popup);
            if (datos.recomendada === agencia.codigo) {
                recomendada = punto;
                marcador.bindTooltip('Agencia más conveniente', { permanent: true, direction: 'top', offset: [-15, -12] });
            }
        });

        if (datos.origen) {
            L.circleMarker([datos.origen.lat, datos.origen.lon], {
                radius: 9, color: '#0B6B83', weight: 3, fillColor: '#12A9C9', fillOpacity: 0.9
            }).addTo(capas).bindTooltip('Tu punto de partida');
        }

        var ruta = datos.ruta;
        var capaElegida = null;
        if (ruta && ruta.alternativas) {
            ruta.alternativas.forEach(function (alternativa, indice) {
                if (!alternativa.puntos || alternativa.puntos.length < 2) {
                    return;
                }
                var elegida = indice === ruta.elegida;
                var capa = L.polyline(alternativa.puntos, elegida
                    ? { color: '#1D56CC', weight: 6, opacity: 0.9 }
                    : { color: '#627393', weight: 4, opacity: 0.7, dashArray: '6 8' }).addTo(capas);
                if (elegida) {
                    capaElegida = capa;
                }
            });
        }
        if (capaElegida) {
            capaElegida.bringToFront();
            mapa.fitBounds(capaElegida.getBounds(), { padding: [30, 30] });
        } else if (recomendada && datos.origen) {
            mapa.fitBounds([recomendada, [datos.origen.lat, datos.origen.lon]], { padding: [40, 40], maxZoom: 15 });
        } else if (limites.length > 0) {
            mapa.fitBounds(limites, { padding: [30, 30], maxZoom: 14 });
        }
        return true;
    }

    /** La vista se cerró: se libera el mapa. */
    function liberar() {
        if (mapa) {
            mapa.remove();
            mapa = null;
        }
        vista = null;
    }

    return { dibujar: dibujar, liberar: liberar };
})();
