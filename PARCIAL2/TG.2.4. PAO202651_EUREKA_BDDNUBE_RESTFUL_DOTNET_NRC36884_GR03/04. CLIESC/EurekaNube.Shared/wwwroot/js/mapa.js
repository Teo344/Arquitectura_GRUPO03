// Mapa de agencias para EurekaBank v2 (escritorio y móvil, dentro del BlazorWebView).
// Leaflet solo dibuja: las agencias, la ruta (geometría de OSRM) y la recomendación las calcula el servidor.
// Paleta "Azul": ruta elegida #1D56CC, alternativas #8798B3, origen #12A9C9, agencia resaltada #138A5B.

const mapas = new Map();
const QUITO = [-0.1807, -78.4844];

export function crear(contenedor, dotnet) {
    if (typeof L === "undefined") {
        contenedor.textContent = "No se pudo cargar Leaflet (lib/leaflet/leaflet.js).";
        return false;
    }
    const mapa = L.map(contenedor, { zoomControl: true }).setView(QUITO, 12);
    L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: "&copy; colaboradores de OpenStreetMap"
    }).addTo(mapa);
    const capas = { agencias: L.layerGroup().addTo(mapa), ruta: L.layerGroup().addTo(mapa), origen: L.layerGroup().addTo(mapa) };
    mapa.on("click", e => dotnet.invokeMethodAsync("PuntoElegido", e.latlng.lat, e.latlng.lng));
    mapas.set(contenedor, { mapa, capas, ultimaRuta: null, ultimoOrigen: null });
    // El contenedor puede cambiar de tamaño cuando Blazor termina de pintar la pantalla
    setTimeout(() => mapa.invalidateSize(), 200);
    return true;
}

function circulo(lat, lon, color, radio) {
    return L.circleMarker([lat, lon], { radius: radio, color: "#FFFFFF", weight: 2, fillColor: color, fillOpacity: 1 });
}

export function actualizar(contenedor, datos) {
    const item = mapas.get(contenedor);
    if (!item) {
        return;
    }
    const { mapa, capas } = item;
    capas.agencias.clearLayers();
    capas.ruta.clearLayers();
    capas.origen.clearLayers();

    for (const a of datos.agencias || []) {
        const resaltada = a.codigo === datos.resaltada;
        circulo(a.lat, a.lon, resaltada ? "#138A5B" : "#1D56CC", resaltada ? 11 : 8)
            .bindTooltip(`<strong>${escapar(a.nombre)}</strong><br>${escapar(a.direccion || "")}`)
            .addTo(capas.agencias);
    }
    if (datos.origen) {
        circulo(datos.origen.lat, datos.origen.lon, "#12A9C9", 9).bindTooltip("Origen").addTo(capas.origen);
    }

    const alternativas = datos.alternativas || [];
    alternativas.forEach((puntos, i) => {
        if (i !== datos.elegida && puntos.length > 1) {
            L.polyline(puntos, { color: "#8798B3", weight: 4, opacity: 0.8, dashArray: "6 6" }).addTo(capas.ruta);
        }
    });
    const elegida = alternativas[datos.elegida];
    if (elegida && elegida.length > 1) {
        const linea = L.polyline(elegida, { color: "#1D56CC", weight: 6, opacity: 0.95 }).addTo(capas.ruta);
        const clave = JSON.stringify([elegida[0], elegida[elegida.length - 1], elegida.length]);
        if (item.ultimaRuta !== clave) {
            item.ultimaRuta = clave;
            mapa.fitBounds(linea.getBounds(), { padding: [32, 32] });
        }
    } else {
        item.ultimaRuta = null;
    }
    // Solo se centra cuando cambia el origen, para no deshacer lo que el usuario movió
    const origen = datos.origen ? datos.origen.lat + "," + datos.origen.lon : null;
    if (origen !== item.ultimoOrigen) {
        item.ultimoOrigen = origen;
        if (datos.origen && !elegida) {
            mapa.panTo([datos.origen.lat, datos.origen.lon]);
        }
    }
}

export function destruir(contenedor) {
    const item = mapas.get(contenedor);
    if (item) {
        item.mapa.remove();
        mapas.delete(contenedor);
    }
}

function escapar(texto) {
    return String(texto).replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}
