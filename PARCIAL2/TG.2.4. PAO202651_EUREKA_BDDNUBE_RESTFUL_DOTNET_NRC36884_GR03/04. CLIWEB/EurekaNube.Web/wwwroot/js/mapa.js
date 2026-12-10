/*
 * Mapa de agencias (RF-11 a RF-13) con Leaflet 1.9.4 y mosaicos de OpenStreetMap (como en el Taller 2.3).
 * Solo dibuja los datos que la vista recibe del servidor REST (script#datos-mapa): las agencias, la
 * agencia más conveniente y, si se calculó, la línea de cada ruta (la elegida resaltada). El navegador nunca llama a OSRM: la ruta
 * la calcula el servidor. Aquí solo se ayuda a llenar el formulario: tocar una agencia la elige,
 * tocar el mapa fija el origen, el GPS del navegador da la ubicación y un punto conocido la rellena.
 * Los textos que vienen del servidor se insertan con textContent, nunca con innerHTML.
 */
(function () {
    'use strict';

    var QUITO = [-0.2, -78.5];
    var contenedor = document.getElementById('mapa');
    var fuente = document.getElementById('datos-mapa');
    var formulario = document.getElementById('formulario-ruta');
    if (!contenedor || !fuente || !formulario) {
        return;
    }
    var selectorAgencia = document.getElementById('agencia');
    var selectorPunto = document.getElementById('punto');
    var campoLat = document.getElementById('lat');
    var campoLon = document.getElementById('lon');
    var estado = document.getElementById('estado-ubicacion');
    var botonUbicacion = document.getElementById('usar-ubicacion');

    function avisar(texto, esError) {
        estado.textContent = texto;
        estado.classList.toggle('texto-error', !!esError);
    }

    function elegirAgencia(codigo) {
        selectorAgencia.value = codigo;
        selectorAgencia.focus();
        formulario.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    // Botones "Ir aquí" de la lista de agencias
    document.querySelectorAll('[data-elegir-agencia]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            elegirAgencia(boton.getAttribute('data-elegir-agencia'));
        });
    });

    var datos;
    try {
        datos = JSON.parse(fuente.textContent);
    } catch (e) {
        datos = { agencias: [] };
    }

    if (typeof L === 'undefined') {
        contenedor.textContent = 'No se pudo cargar el mapa. Revisa tu conexión a internet; puedes calcular la ruta igual con el formulario.';
        contenedor.classList.add('estado-vacio');
        return;
    }

    var mapa = L.map(contenedor).setView(QUITO, 12);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(mapa);

    // Agencias: el popup muestra nombre, dirección y el botón para elegirla
    var limites = [];
    var recomendada = null;
    (datos.agencias || []).forEach(function (agencia) {
        var punto = [agencia.lat, agencia.lon];
        limites.push(punto);
        var popup = document.createElement('div');
        var nombre = document.createElement('strong');
        nombre.textContent = agencia.nombre;
        var direccion = document.createElement('div');
        direccion.textContent = agencia.direccion;
        var boton = document.createElement('button');
        boton.type = 'button';
        boton.className = 'boton boton-primario boton-pequeno espacio-xs';
        boton.textContent = 'Ir a esta agencia';
        boton.addEventListener('click', function () {
            mapa.closePopup();
            elegirAgencia(agencia.codigo);
        });
        popup.appendChild(nombre);
        popup.appendChild(direccion);
        popup.appendChild(boton);
        var marcador = L.marker(punto, { title: agencia.nombre }).addTo(mapa).bindPopup(popup);
        // RF-13: la agencia más conveniente se muestra abierta y centrada
        if (datos.recomendada === agencia.codigo) {
            recomendada = punto;
            marcador.bindTooltip('Agencia más conveniente', { permanent: true, direction: 'top', offset: [-15, -12] });
        }
    });

    // Origen: un círculo cian que se mueve al tocar el mapa, usar el GPS o elegir un punto
    var marcadorOrigen = null;
    function ponerOrigen(lat, lon, centrar) {
        var punto = [lat, lon];
        if (marcadorOrigen) {
            marcadorOrigen.setLatLng(punto);
        } else {
            marcadorOrigen = L.circleMarker(punto, {
                radius: 9, color: '#0B6B83', weight: 3, fillColor: '#12A9C9', fillOpacity: 0.9
            }).addTo(mapa).bindTooltip('Tu punto de partida');
        }
        if (centrar) {
            mapa.panTo(punto);
        }
    }
    function fijarCampos(lat, lon) {
        campoLat.value = lat.toFixed(6);
        campoLon.value = lon.toFixed(6);
        selectorPunto.value = '';
        ponerOrigen(lat, lon, false);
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

    selectorPunto.addEventListener('change', function () {
        var opcion = selectorPunto.options[selectorPunto.selectedIndex];
        if (!opcion || !opcion.value) {
            return;
        }
        var lat = parseFloat(opcion.getAttribute('data-lat'));
        var lon = parseFloat(opcion.getAttribute('data-lon'));
        campoLat.value = lat;
        campoLon.value = lon;
        ponerOrigen(lat, lon, true);
        avisar('Saldrás desde ' + opcion.textContent.trim() + '.', false);
    });

    botonUbicacion.addEventListener('click', function () {
        if (!navigator.geolocation) {
            avisar('Tu navegador no permite obtener la ubicación. Toca el mapa o elige un punto conocido.', true);
            return;
        }
        if (!window.isSecureContext) {
            avisar('La ubicación solo funciona en https:// o en http://localhost. Toca el mapa o elige un punto conocido.', true);
            return;
        }
        avisar('Buscando tu ubicación...', false);
        navigator.geolocation.getCurrentPosition(function (posicion) {
            fijarCampos(posicion.coords.latitude, posicion.coords.longitude);
            mapa.setView([posicion.coords.latitude, posicion.coords.longitude], 14);
            avisar('Ubicación encontrada. Ahora pulsa Calcular ruta.', false);
        }, function () {
            avisar('No se pudo obtener tu ubicación (permiso negado o sin señal). Toca el mapa o elige un punto conocido.', true);
        }, { enableHighAccuracy: true, timeout: 15000, maximumAge: 60000 });
    });

    // Ruta calculada por el servidor: las otras alternativas en gris punteado, la elegida en azul
    var ruta = datos.ruta;
    if (ruta && ruta.alternativas && ruta.alternativas.length > 0) {
        var capaElegida = null;
        ruta.alternativas.forEach(function (alternativa, indice) {
            if (!alternativa.puntos || alternativa.puntos.length < 2) {
                return;
            }
            var elegida = indice === ruta.elegida;
            var capa = L.polyline(alternativa.puntos, elegida
                ? { color: '#1D56CC', weight: 6, opacity: 0.9 }
                : { color: '#627393', weight: 4, opacity: 0.7, dashArray: '6 8' }).addTo(mapa);
            if (elegida) {
                capaElegida = capa;
            }
        });
        if (capaElegida) {
            capaElegida.bringToFront();
            mapa.fitBounds(capaElegida.getBounds(), { padding: [30, 30] });
        }
    } else if (recomendada && datos.origen) {
        mapa.fitBounds([recomendada, [datos.origen.lat, datos.origen.lon]], { padding: [40, 40], maxZoom: 15 });
    } else if (limites.length > 0) {
        mapa.fitBounds(limites, { padding: [30, 30], maxZoom: 14 });
    }
})();
