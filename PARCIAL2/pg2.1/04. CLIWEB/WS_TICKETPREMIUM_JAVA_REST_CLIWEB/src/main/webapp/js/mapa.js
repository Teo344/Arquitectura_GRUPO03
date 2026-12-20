/*
 * Mashup del mapa de estadios con Leaflet 1.9.4 y mosaicos de OpenStreetMap (como en el Taller 2.3).
 * Solo dibuja los datos que la JSP recibe del servidor RESTful (script#datos-mapa): los estadios y, si se
 * calculó, la línea de cada ruta (la elegida resaltada). El navegador nunca llama a OSRM: la ruta la
 * calcula el servidor. Aquí solo se ayuda a llenar el formulario: tocar un estadio lo elige, tocar el
 * mapa fija el origen, el GPS del navegador da la ubicación y el botón del aeropuerto la rellena.
 * Los textos que vienen del servidor se insertan con textContent, nunca con innerHTML.
 */
(function () {
    'use strict';

    var NORTEAMERICA = [37.5, -97];
    var contenedor = document.getElementById('mapa');
    var fuente = document.getElementById('datos-mapa');
    var formulario = document.getElementById('formulario-ruta');
    if (!contenedor || !fuente || !formulario) {
        return;
    }
    var selectorEstadio = document.getElementById('estadio');
    var campoLat = document.getElementById('lat');
    var campoLon = document.getElementById('lon');
    var estado = document.getElementById('estado-ubicacion');
    var botonUbicacion = document.getElementById('usar-ubicacion');
    var botonAeropuerto = document.getElementById('usar-aeropuerto');

    function avisar(texto, esError) {
        estado.textContent = texto;
        estado.classList.toggle('texto-error', !!esError);
    }

    var datos;
    try {
        datos = JSON.parse(fuente.textContent);
    } catch (e) {
        datos = { estadios: [] };
    }
    var porCodigo = {};
    (datos.estadios || []).forEach(function (e) { porCodigo[e.codigo] = e; });

    function elegirEstadio(codigo) {
        selectorEstadio.value = codigo;
        selectorEstadio.focus();
        formulario.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    document.querySelectorAll('[data-elegir-estadio]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            elegirEstadio(boton.getAttribute('data-elegir-estadio'));
        });
    });

    if (typeof L === 'undefined') {
        contenedor.textContent = 'No se pudo cargar el mapa. Revisa tu conexión a internet; puedes calcular la ruta igual con el formulario.';
        contenedor.classList.add('estado-vacio');
        botonAeropuerto.addEventListener('click', function () { usarAeropuerto(null); });
        return;
    }

    var mapa = L.map(contenedor).setView(NORTEAMERICA, 4);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(mapa);

    // Estadios: el popup muestra nombre, ciudad y el botón para elegirlo
    var limites = [];
    (datos.estadios || []).forEach(function (estadio) {
        var punto = [estadio.lat, estadio.lon];
        limites.push(punto);
        var popup = document.createElement('div');
        var nombre = document.createElement('strong');
        nombre.textContent = estadio.nombre;
        var ciudad = document.createElement('div');
        ciudad.textContent = estadio.ciudad;
        var boton = document.createElement('button');
        boton.type = 'button';
        boton.className = 'boton boton-primario espacio-xs';
        boton.textContent = 'Cómo llegar';
        boton.addEventListener('click', function () {
            mapa.closePopup();
            elegirEstadio(estadio.codigo);
        });
        popup.appendChild(nombre);
        popup.appendChild(ciudad);
        popup.appendChild(boton);
        L.marker(punto, { title: estadio.nombre }).addTo(mapa).bindPopup(popup);
    });

    // Origen: un círculo verde que se mueve al tocar el mapa, usar el GPS o el aeropuerto
    var marcadorOrigen = null;
    function ponerOrigen(lat, lon, centrar) {
        var punto = [lat, lon];
        if (marcadorOrigen) {
            marcadorOrigen.setLatLng(punto);
        } else {
            marcadorOrigen = L.circleMarker(punto, {
                radius: 9, color: '#1D3B30', weight: 3, fillColor: '#6CC39B', fillOpacity: 0.95
            }).addTo(mapa).bindTooltip('Tu punto de partida');
        }
        if (centrar) {
            mapa.setView(punto, 11);
        }
    }
    function fijarCampos(lat, lon) {
        campoLat.value = lat.toFixed(6);
        campoLon.value = lon.toFixed(6);
        ponerOrigen(lat, lon, false);
    }
    function usarAeropuerto(evento) {
        var estadio = porCodigo[selectorEstadio.value];
        if (!estadio) {
            avisar('Primero elige el estadio.', true);
            return;
        }
        if (estadio.latPunto === undefined) {
            avisar('Ese estadio no tiene un aeropuerto registrado. Toca el mapa o usa tu ubicación.', true);
            return;
        }
        campoLat.value = estadio.latPunto;
        campoLon.value = estadio.lonPunto;
        if (typeof L !== 'undefined') {
            ponerOrigen(estadio.latPunto, estadio.lonPunto, true);
        }
        avisar('Saldrás desde ' + estadio.punto + '. Ahora pulsa Calcular ruta.', false);
    }
    if (datos.origen) {
        ponerOrigen(datos.origen.lat, datos.origen.lon, false);
    } else if (campoLat.value && campoLon.value && !isNaN(parseFloat(campoLat.value)) && !isNaN(parseFloat(campoLon.value))) {
        ponerOrigen(parseFloat(campoLat.value), parseFloat(campoLon.value), false);
    }

    mapa.on('click', function (evento) {
        fijarCampos(evento.latlng.lat, evento.latlng.lng);
        avisar('Punto de partida marcado en el mapa.', false);
    });

    botonAeropuerto.addEventListener('click', usarAeropuerto);

    botonUbicacion.addEventListener('click', function () {
        if (!navigator.geolocation) {
            avisar('Tu navegador no permite obtener la ubicación. Toca el mapa o usa el aeropuerto.', true);
            return;
        }
        if (!window.isSecureContext) {
            avisar('La ubicación solo funciona en https:// o en http://localhost. Toca el mapa o usa el aeropuerto.', true);
            return;
        }
        avisar('Buscando tu ubicación...', false);
        navigator.geolocation.getCurrentPosition(function (posicion) {
            fijarCampos(posicion.coords.latitude, posicion.coords.longitude);
            mapa.setView([posicion.coords.latitude, posicion.coords.longitude], 12);
            avisar('Ubicación encontrada. Ahora pulsa Calcular ruta.', false);
        }, function () {
            avisar('No se pudo obtener tu ubicación (permiso negado o sin señal). Toca el mapa o usa el aeropuerto.', true);
        }, { enableHighAccuracy: true, timeout: 15000, maximumAge: 60000 });
    });

    // Ruta calculada por el servidor: las otras alternativas en gris punteado, la elegida en verde
    var ruta = datos.ruta;
    if (ruta && ruta.alternativas && ruta.alternativas.length > 0) {
        var capaElegida = null;
        ruta.alternativas.forEach(function (alternativa, indice) {
            if (!alternativa.puntos || alternativa.puntos.length < 2) {
                return;
            }
            var elegida = indice === ruta.elegida;
            var capa = L.polyline(alternativa.puntos, elegida
                ? { color: '#2E8B67', weight: 6, opacity: 0.95 }
                : { color: '#6B857B', weight: 4, opacity: 0.7, dashArray: '6 8' }).addTo(mapa);
            if (elegida) {
                capaElegida = capa;
            }
        });
        if (capaElegida) {
            capaElegida.bringToFront();
            mapa.fitBounds(capaElegida.getBounds(), { padding: [30, 30] });
        }
    } else if (limites.length > 0) {
        mapa.fitBounds(limites, { padding: [30, 30] });
    }
})();
