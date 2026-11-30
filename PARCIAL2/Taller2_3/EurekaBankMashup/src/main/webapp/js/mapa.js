/*
 * Localizador de agencias EurekaBank (Persona B).
 *
 * Integra en el navegador:
 *   1. /api/agencias de EurekaBank (MySQL vía Hibernate)       -> marcadores y datos
 *   2. Leaflet + teselas de OpenStreetMap                       -> mapa
 *   3. Geolocation API del navegador (o ubicación escrita/tocada) -> punto del cliente
 *   4. OSRM (router.project-osrm.org)                           -> rutas alternativas
 *   5. Nominatim (OpenStreetMap), solo si se escribe una dirección
 *
 * Privacidad: la ubicación del cliente nunca se envía al servidor de EurekaBank ni se guarda.
 * Seguridad: los textos que vienen de la base se insertan con textContent, nunca con innerHTML.
 */
(function () {
    'use strict';

    var contenedor = document.getElementById('mapa');
    if (!contenedor) {
        return;
    }
    var raiz = document.querySelector('[data-raiz]').dataset.raiz;

    var QUITO = [-0.2, -78.5];
    var OSRM = 'https://router.project-osrm.org/route/v1/driving/';
    var NOMINATIM = 'https://nominatim.openstreetmap.org/search';
    var TIEMPO_MAXIMO_MS = 15000;

    var avisos = document.getElementById('avisos');
    var estadoUbicacion = document.getElementById('estadoUbicacion');
    var estadoAgencias = document.getElementById('estadoAgencias');
    var estadoRutas = document.getElementById('estadoRutas');
    var listaAgencias = document.getElementById('listaAgencias');
    var listaRutas = document.getElementById('listaRutas');
    var botonUbicacion = document.getElementById('usarUbicacion');
    var botonRutas = document.getElementById('calcularRuta');
    var formUbicacion = document.getElementById('formUbicacion');
    var campoUbicacion = document.getElementById('ubicacionManual');
    var cajaInstrucciones = document.getElementById('instrucciones');
    var listaInstrucciones = document.getElementById('listaInstrucciones');

    // Estado de la página
    var agencias = [];
    var marcadores = {};          // codigo -> marcador de Leaflet
    var agenciaElegida = null;
    var ubicacion = null;         // {lat, lon}
    var marcadorCliente = null;
    var rutasDisponibles = [];
    var capasRutas = [];
    var indiceRuta = -1;
    var criterio = 'rapida';

    if (typeof L === 'undefined') {
        avisar('No se pudo cargar la librería de mapas (Leaflet). Revisa tu conexión a internet y recarga la página.', true);
        estadoAgencias.textContent = 'El mapa no está disponible.';
        return;
    }

    // ================================================================
    // 1. Mapa (MAP01)
    // ================================================================
    var mapa = L.map(contenedor).setView(QUITO, 12);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(mapa);

    mapa.on('click', function (evento) {
        fijarUbicacion(evento.latlng.lat, evento.latlng.lng, 'Punto marcado en el mapa.');
    });

    // ================================================================
    // 2. Agencias desde MySQL (MAP02, MAP03, MAP04, MAP07, MAP12)
    // ================================================================
    function cargarAgencias() {
        fetch(raiz + '/api/agencias', { headers: { 'Accept': 'application/json' }, credentials: 'same-origin' })
            .then(function (respuesta) {
                if (respuesta.status === 401) {
                    window.location.href = raiz + '/login';
                    throw new Error('sesion');
                }
                if (!respuesta.ok) {
                    throw new Error('http ' + respuesta.status);
                }
                return respuesta.json();
            })
            .then(function (datos) {
                agencias = Array.isArray(datos) ? datos : [];
                pintarAgencias();
            })
            .catch(function (error) {
                if (error.message === 'sesion') {
                    return;
                }
                estadoAgencias.textContent = 'No fue posible consultar las agencias.';
                avisar('No fue posible consultar las agencias de EurekaBank. Intenta de nuevo en unos minutos.', true);
            });
    }

    function pintarAgencias() {
        listaAgencias.textContent = '';
        if (agencias.length === 0) {
            estadoAgencias.textContent = 'No hay agencias disponibles.';
            return;
        }
        estadoAgencias.textContent = agencias.length + ' agencias activas. Elige una en la lista o en el mapa.';
        var limites = [];
        agencias.forEach(function (agencia, indice) {
            var punto = [agencia.latitud, agencia.longitud];
            limites.push(punto);

            var marcador = L.marker(punto, { title: agencia.nombre, alt: agencia.nombre }).addTo(mapa);
            marcador.bindPopup(crearPopup(agencia));
            marcador.on('click', function () { elegirAgencia(agencia.codigo, false); });
            marcadores[agencia.codigo] = marcador;

            var item = document.createElement('li');
            var boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'agencias-opcion';
            boton.dataset.codigo = agencia.codigo;
            boton.setAttribute('aria-pressed', 'false');
            var marca = document.createElement('span');
            marca.className = 'marca';
            marca.textContent = String(indice + 1);
            var textos = document.createElement('span');
            textos.className = 'agencias-opcion-textos';
            var nombre = document.createElement('span');
            nombre.className = 'cuerpo-grande-seminegrita';
            nombre.textContent = agencia.nombre;
            var direccion = document.createElement('span');
            direccion.className = 'leyenda';
            direccion.textContent = agencia.direccion;
            textos.appendChild(nombre);
            textos.appendChild(direccion);
            var distancia = document.createElement('span');
            distancia.className = 'etiqueta';
            distancia.hidden = true;
            boton.appendChild(marca);
            boton.appendChild(textos);
            boton.appendChild(distancia);
            boton.addEventListener('click', function () { elegirAgencia(agencia.codigo, true); });
            item.appendChild(boton);
            listaAgencias.appendChild(item);
        });
        mapa.fitBounds(limites, { padding: [40, 40], maxZoom: 14 });
        actualizarDistancias();
    }

    function crearPopup(agencia) {
        var caja = document.createElement('div');
        caja.className = 'agencias-popup';
        var nombre = document.createElement('strong');
        nombre.textContent = agencia.nombre;
        caja.appendChild(nombre);
        [agencia.direccion, agencia.horario, agencia.telefono].forEach(function (texto) {
            if (texto) {
                var linea = document.createElement('span');
                linea.textContent = texto;
                caja.appendChild(linea);
            }
        });
        return caja;
    }

    function elegirAgencia(codigo, abrirPopup) {
        var agencia = agencias.find(function (a) { return a.codigo === codigo; });
        if (!agencia) {
            return;
        }
        agenciaElegida = agencia;
        listaAgencias.querySelectorAll('.agencias-opcion').forEach(function (boton) {
            boton.setAttribute('aria-pressed', boton.dataset.codigo === codigo ? 'true' : 'false');
        });
        mostrarDetalle(agencia);
        if (abrirPopup) {
            marcadores[codigo].openPopup();
            mapa.panTo([agencia.latitud, agencia.longitud]);
        }
        limpiarRutas();
        actualizarBotonRutas();
        if (ubicacion) {
            calcularRutas();
        } else {
            estadoRutas.textContent = 'Falta tu ubicación (paso 1) para calcular la ruta.';
        }
    }

    function mostrarDetalle(agencia) {
        document.getElementById('detalleNombre').textContent = agencia.nombre;
        document.getElementById('detalleDireccion').textContent = valorO(agencia.direccion);
        document.getElementById('detalleTelefono').textContent = valorO(agencia.telefono);
        document.getElementById('detalleCorreo').textContent = valorO(agencia.correo);
        document.getElementById('detalleHorario').textContent = valorO(agencia.horario);
        document.getElementById('detalleServicios').textContent = valorO(agencia.servicios);
        document.getElementById('detalleAgencia').hidden = false;
    }

    // ================================================================
    // 3. Ubicación del cliente (MAP05, MAP06 y ubicación manual)
    // ================================================================
    botonUbicacion.addEventListener('click', function () {
        if (!('geolocation' in navigator)) {
            ubicacionNoDisponible('Tu navegador no permite obtener la ubicación.');
            return;
        }
        botonUbicacion.disabled = true;
        estadoUbicacion.textContent = 'Solicitando tu ubicación…';
        navigator.geolocation.getCurrentPosition(function (posicion) {
            botonUbicacion.disabled = false;
            fijarUbicacion(posicion.coords.latitude, posicion.coords.longitude,
                'Ubicación obtenida del navegador (precisión aproximada de ' + Math.round(posicion.coords.accuracy) + ' m).');
        }, function (error) {
            botonUbicacion.disabled = false;
            var motivo = error.code === 1 ? 'No autorizaste el acceso a tu ubicación.'
                : error.code === 3 ? 'El navegador tardó demasiado en obtener la ubicación.'
                    : 'El navegador no pudo obtener la ubicación.';
            ubicacionNoDisponible(motivo);
        }, { enableHighAccuracy: true, timeout: 12000, maximumAge: 60000 });
    });

    function ubicacionNoDisponible(motivo) {
        estadoUbicacion.textContent = 'No se obtuvo tu ubicación.';
        avisar(motivo + ' No se obtuvo tu ubicación: escríbela en el paso 1 o toca el mapa.', false);
        campoUbicacion.focus();
    }

    formUbicacion.addEventListener('submit', function (evento) {
        evento.preventDefault();
        var texto = campoUbicacion.value.trim();
        if (!texto) {
            estadoUbicacion.textContent = 'Escribe una dirección o unas coordenadas.';
            return;
        }
        var coordenadas = leerCoordenadas(texto);
        if (coordenadas) {
            fijarUbicacion(coordenadas[0], coordenadas[1], 'Ubicación escrita por ti.');
            return;
        }
        buscarDireccion(texto);
    });

    /** "lat, lon" en grados decimales, o null. */
    function leerCoordenadas(texto) {
        var partes = texto.match(/^\s*(-?\d{1,2}(?:\.\d+)?)\s*[,;\s]\s*(-?\d{1,3}(?:\.\d+)?)\s*$/);
        if (!partes) {
            return null;
        }
        var lat = parseFloat(partes[1]);
        var lon = parseFloat(partes[2]);
        if (Math.abs(lat) > 90 || Math.abs(lon) > 180) {
            return null;
        }
        return [lat, lon];
    }

    function buscarDireccion(texto) {
        estadoUbicacion.textContent = 'Buscando la dirección…';
        var url = NOMINATIM + '?format=jsonv2&limit=1&countrycodes=ec&accept-language=es&q=' + encodeURIComponent(texto);
        conTiempoMaximo(url)
            .then(function (respuesta) {
                if (!respuesta.ok) {
                    throw new Error('http ' + respuesta.status);
                }
                return respuesta.json();
            })
            .then(function (resultados) {
                if (!resultados || resultados.length === 0) {
                    estadoUbicacion.textContent = 'No se encontró esa dirección. Prueba con otra o toca el mapa.';
                    return;
                }
                fijarUbicacion(parseFloat(resultados[0].lat), parseFloat(resultados[0].lon),
                    'Dirección encontrada en OpenStreetMap.');
            })
            .catch(function () {
                estadoUbicacion.textContent = 'No se pudo buscar la dirección.';
                avisar('El buscador de direcciones no está disponible. Escribe coordenadas (por ejemplo -0.20, -78.49) o toca el mapa.', false);
            });
    }

    function fijarUbicacion(lat, lon, descripcion) {
        ubicacion = { lat: lat, lon: lon };
        if (marcadorCliente) {
            marcadorCliente.setLatLng([lat, lon]);
        } else {
            marcadorCliente = L.circleMarker([lat, lon], {
                radius: 9, color: '#FFFFFF', weight: 3, fillColor: '#12A9C9', fillOpacity: 1
            }).addTo(mapa).bindTooltip('Tu ubicación');
        }
        estadoUbicacion.textContent = descripcion;
        actualizarDistancias();
        actualizarBotonRutas();
        limpiarRutas();
        if (agenciaElegida) {
            calcularRutas();
        } else {
            mapa.setView([lat, lon], Math.max(mapa.getZoom(), 13));
            estadoRutas.textContent = 'Ahora elige una agencia (paso 2).';
        }
    }

    /** Distancia en línea recta a cada agencia: ayuda a elegir la más cercana. */
    function actualizarDistancias() {
        if (!ubicacion) {
            return;
        }
        listaAgencias.querySelectorAll('.agencias-opcion').forEach(function (boton) {
            var agencia = agencias.find(function (a) { return a.codigo === boton.dataset.codigo; });
            var etiqueta = boton.querySelector('.etiqueta');
            var metros = mapa.distance([ubicacion.lat, ubicacion.lon], [agencia.latitud, agencia.longitud]);
            etiqueta.textContent = kilometros(metros) + ' en línea recta';
            etiqueta.hidden = false;
        });
    }

    // ================================================================
    // 4. Rutas con OSRM (MAP08, MAP09, MAP10, MAP11)
    // ================================================================
    document.querySelectorAll('[data-criterio]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            criterio = boton.dataset.criterio;
            document.querySelectorAll('[data-criterio]').forEach(function (otro) {
                var elegido = otro === boton;
                otro.classList.toggle('elegido', elegido);
                otro.setAttribute('aria-pressed', elegido ? 'true' : 'false');
            });
            if (rutasDisponibles.length > 0) {
                seleccionarRuta(mejorRuta(rutasDisponibles));
            }
        });
    });

    botonRutas.addEventListener('click', calcularRutas);

    function actualizarBotonRutas() {
        botonRutas.disabled = !(ubicacion && agenciaElegida);
    }

    function calcularRutas() {
        if (!ubicacion || !agenciaElegida) {
            return;
        }
        limpiarRutas();
        botonRutas.disabled = true;
        botonRutas.classList.add('cargando');
        estadoRutas.textContent = 'Calculando rutas hacia ' + agenciaElegida.nombre + '…';
        // OSRM pide LONGITUD primero
        var url = OSRM + ubicacion.lon + ',' + ubicacion.lat + ';' + agenciaElegida.longitud + ',' + agenciaElegida.latitud
            + '?alternatives=true&steps=true&overview=full&geometries=geojson';
        conTiempoMaximo(url)
            .then(function (respuesta) {
                if (!respuesta.ok && respuesta.status !== 400) {
                    throw new Error('http ' + respuesta.status);
                }
                return respuesta.json();
            })
            .then(function (datos) {
                if (datos.code === 'NoRoute' || !datos.routes || datos.routes.length === 0) {
                    estadoRutas.textContent = 'No hay una ruta en auto entre tu ubicación y esta agencia.';
                    return;
                }
                if (datos.code !== 'Ok') {
                    throw new Error(datos.code);
                }
                mostrarRutas(datos.routes);
            })
            .catch(function () {
                estadoRutas.textContent = 'No se pudieron calcular las rutas.';
                avisar('El servicio de rutas no está disponible en este momento. El mapa y las agencias siguen disponibles; intenta de nuevo más tarde.', false);
            })
            .then(function () {
                botonRutas.classList.remove('cargando');
                actualizarBotonRutas();
            });
    }

    function mostrarRutas(rutas) {
        rutasDisponibles = rutas;
        capasRutas = rutas.map(function (ruta) {
            return L.geoJSON(ruta.geometry, { style: estiloRuta(false) }).addTo(mapa);
        });
        listaRutas.textContent = '';
        var masRapida = mejorPor(rutas, 'duration');
        var masCorta = mejorPor(rutas, 'distance');
        rutas.forEach(function (ruta, indice) {
            var item = document.createElement('li');
            var boton = document.createElement('button');
            boton.type = 'button';
            boton.className = 'agencias-opcion';
            boton.dataset.indice = String(indice);
            boton.setAttribute('aria-pressed', 'false');
            var marca = document.createElement('span');
            marca.className = 'marca';
            marca.textContent = String.fromCharCode(65 + indice); // A, B, C
            var textos = document.createElement('span');
            textos.className = 'agencias-opcion-textos';
            var titulo = document.createElement('span');
            titulo.className = 'cuerpo-grande-seminegrita';
            titulo.textContent = minutos(ruta.duration) + ' · ' + kilometros(ruta.distance);
            var detalle = document.createElement('span');
            detalle.className = 'leyenda';
            detalle.textContent = indice === 0 ? 'Ruta principal' : 'Alternativa ' + indice;
            textos.appendChild(titulo);
            textos.appendChild(detalle);
            boton.appendChild(marca);
            boton.appendChild(textos);
            var etiquetas = [];
            if (indice === masRapida) { etiquetas.push('Más rápida'); }
            if (indice === masCorta) { etiquetas.push('Más corta'); }
            if (etiquetas.length > 0) {
                var etiqueta = document.createElement('span');
                etiqueta.className = 'etiqueta';
                etiqueta.textContent = etiquetas.join(' · ');
                boton.appendChild(etiqueta);
            }
            boton.addEventListener('click', function () { seleccionarRuta(indice); });
            item.appendChild(boton);
            listaRutas.appendChild(item);
        });
        estadoRutas.textContent = rutas.length === 1 ? 'OSRM encontró 1 ruta.'
            : 'OSRM encontró ' + rutas.length + ' rutas. Puedes elegir otra en la lista.';
        seleccionarRuta(mejorRuta(rutas));
    }

    /** Índice de la ruta según el criterio: menor duración (rápida) o menor distancia (corta). */
    function mejorRuta(rutas) {
        return mejorPor(rutas, criterio === 'corta' ? 'distance' : 'duration');
    }

    function mejorPor(rutas, campo) {
        var mejor = 0;
        rutas.forEach(function (ruta, indice) {
            if (ruta[campo] < rutas[mejor][campo]) {
                mejor = indice;
            }
        });
        return mejor;
    }

    function seleccionarRuta(indice) {
        indiceRuta = indice;
        capasRutas.forEach(function (capa, i) {
            capa.setStyle(estiloRuta(i === indice));
            if (i === indice) {
                capa.bringToFront();
            }
        });
        listaRutas.querySelectorAll('.agencias-opcion').forEach(function (boton) {
            boton.setAttribute('aria-pressed', Number(boton.dataset.indice) === indice ? 'true' : 'false');
        });
        var limites = capasRutas[indice].getBounds();
        if (marcadorCliente) {
            limites.extend(marcadorCliente.getLatLng());
        }
        mapa.fitBounds(limites, { padding: [40, 40] });
        mostrarInstrucciones(rutasDisponibles[indice]);
    }

    function estiloRuta(elegida) {
        return elegida
            ? { color: '#1D56CC', weight: 6, opacity: 0.95 }
            : { color: '#627393', weight: 4, opacity: 0.55, dashArray: '6 8' };
    }

    function limpiarRutas() {
        capasRutas.forEach(function (capa) { mapa.removeLayer(capa); });
        capasRutas = [];
        rutasDisponibles = [];
        indiceRuta = -1;
        listaRutas.textContent = '';
        listaInstrucciones.textContent = '';
        cajaInstrucciones.hidden = true;
    }

    // ================================================================
    // 5. Instrucciones paso a paso (steps=true), en español
    // ================================================================
    var GIROS = {
        'left': 'a la izquierda', 'right': 'a la derecha',
        'slight left': 'levemente a la izquierda', 'slight right': 'levemente a la derecha',
        'sharp left': 'cerrado a la izquierda', 'sharp right': 'cerrado a la derecha',
        'straight': 'recto', 'uturn': 'en U'
    };

    function mostrarInstrucciones(ruta) {
        listaInstrucciones.textContent = '';
        ruta.legs.forEach(function (tramo) {
            tramo.steps.forEach(function (paso) {
                var item = document.createElement('li');
                item.textContent = textoPaso(paso);
                if (paso.distance > 0 && paso.maneuver.type !== 'arrive') {
                    var distancia = document.createElement('span');
                    distancia.className = 'distancia';
                    distancia.textContent = ' (' + kilometros(paso.distance) + ')';
                    item.appendChild(distancia);
                }
                listaInstrucciones.appendChild(item);
            });
        });
        cajaInstrucciones.hidden = false;
    }

    function textoPaso(paso) {
        var tipo = paso.maneuver.type;
        var giro = GIROS[paso.maneuver.modifier] || '';
        var via = paso.name ? ' por ' + paso.name : '';
        var en = paso.name ? ' en ' + paso.name : '';
        switch (tipo) {
            case 'depart': return 'Sal' + via;
            case 'arrive': return 'Llegas a ' + agenciaElegida.nombre;
            case 'turn': return giro === 'recto' ? 'Sigue recto' + via : 'Gira ' + giro + en;
            case 'new name': return 'Continúa' + via;
            case 'continue': return (giro && giro !== 'recto' ? 'Continúa ' + giro : 'Continúa recto') + via;
            case 'merge': return 'Incorpórate' + (giro ? ' ' + giro : '') + via;
            case 'on ramp': return 'Toma la rampa' + (giro ? ' ' + giro : '') + via;
            case 'off ramp': return 'Sal por la rampa' + (giro ? ' ' + giro : '') + via;
            case 'fork': return 'En la bifurcación, mantente ' + (giro || 'en tu carril') + via;
            case 'end of road': return 'Al final de la vía, gira ' + (giro || '') + en;
            case 'roundabout':
            case 'rotary':
                return 'En el redondel, toma la ' + (paso.maneuver.exit ? paso.maneuver.exit + '.ª ' : '') + 'salida' + via;
            case 'roundabout turn': return 'En el redondel, gira ' + giro + en;
            case 'exit roundabout':
            case 'exit rotary':
                return 'Sal del redondel' + via;
            default: return (giro ? 'Sigue ' + giro : 'Continúa') + via;
        }
    }

    // ================================================================
    // Utilidades
    // ================================================================
    /** fetch con tiempo máximo (AbortController): un servicio lento no bloquea la página. */
    function conTiempoMaximo(url) {
        var control = new AbortController();
        var temporizador = setTimeout(function () { control.abort(); }, TIEMPO_MAXIMO_MS);
        return fetch(url, { signal: control.signal, headers: { 'Accept': 'application/json' } })
            .finally(function () { clearTimeout(temporizador); });
    }

    function kilometros(metros) {
        return metros < 1000 ? Math.round(metros) + ' m' : (metros / 1000).toFixed(1) + ' km';
    }

    function minutos(segundos) {
        var total = Math.max(1, Math.round(segundos / 60));
        return total < 60 ? total + ' min' : Math.floor(total / 60) + ' h ' + (total % 60) + ' min';
    }

    function valorO(texto) {
        return texto ? texto : '-';
    }

    /** Aviso con icono y texto (no solo color), que se puede cerrar. */
    function avisar(texto, esError) {
        var caja = document.createElement('div');
        caja.className = 'alerta ' + (esError ? 'alerta-error' : 'alerta-advertencia');
        caja.setAttribute('role', esError ? 'alert' : 'status');
        var icono = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
        icono.setAttribute('class', 'icono');
        icono.setAttribute('width', '20');
        icono.setAttribute('height', '20');
        icono.setAttribute('viewBox', '0 0 24 24');
        icono.setAttribute('aria-hidden', 'true');
        var trazo = document.createElementNS('http://www.w3.org/2000/svg', 'path');
        trazo.setAttribute('fill', 'currentColor');
        trazo.setAttribute('d', esError
            ? 'M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,17h-2v-2h2v2zM13,13h-2L11,7h2v6z'
            : 'M1,21h22L12,2 1,21zM13,18h-2v-2h2v2zM13,14h-2v-4h2v4z');
        icono.appendChild(trazo);
        var parrafo = document.createElement('p');
        parrafo.textContent = texto;
        var cerrar = document.createElement('button');
        cerrar.type = 'button';
        cerrar.className = 'alerta-cerrar';
        cerrar.setAttribute('aria-label', 'Cerrar aviso');
        cerrar.textContent = '×';
        cerrar.addEventListener('click', function () { caja.remove(); });
        caja.appendChild(icono);
        caja.appendChild(parrafo);
        caja.appendChild(cerrar);
        avisos.textContent = '';   // un aviso a la vez
        avisos.appendChild(caja);
    }

    cargarAgencias();
})();
