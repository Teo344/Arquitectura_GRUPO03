// Comportamiento opcional: sin JavaScript las páginas siguen funcionando.
document.addEventListener('DOMContentLoaded', () => {
    // Selección de asientos: cantidad y subtotal
    const seleccion = document.querySelector('.seleccion');
    if (seleccion) {
        const actualizar = () => {
            const marcados = [...seleccion.querySelectorAll('input[name=asiento]:checked')];
            const total = marcados.reduce((s, c) => s + (parseFloat(c.dataset.precio) || 0), 0);
            document.getElementById('cantidad').textContent = marcados.length;
            document.getElementById('subtotal').textContent = '$' + total.toFixed(2);
        };
        seleccion.addEventListener('change', actualizar);
        actualizar();
    }

    // Cuenta atrás de las reservas del carrito
    const contadores = document.querySelectorAll('.cuenta-atras');
    if (contadores.length) {
        setInterval(() => contadores.forEach(c => {
            const s = Math.max(0, parseInt(c.dataset.segundos, 10) - 1);
            c.dataset.segundos = s;
            c.textContent = s ? Math.floor(s / 60) + ':' + String(s % 60).padStart(2, '0') : 'vencida';
        }), 1000);
    }

    // Confirmación antes de eliminar en la administración
    document.querySelectorAll('form[data-confirmar]').forEach(f =>
        f.addEventListener('submit', e => { if (!confirm(f.dataset.confirmar)) e.preventDefault(); }));

    // Mapa de estadios (Leaflet + OpenStreetMap)
    const mapa = document.getElementById('mapa-estadios');
    if (mapa && window.L) {
        const estadios = JSON.parse(mapa.dataset.estadios || '[]');
        const m = L.map(mapa).setView([37, -98], 3);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 18, attribution: '&copy; OpenStreetMap'
        }).addTo(m);
        estadios.filter(e => e.latitud != null).forEach(e => {
            const marca = L.marker([e.latitud, e.longitud]).addTo(m);
            marca.bindPopup(document.createTextNode(e.nombre + ' · ' + e.ciudad + ' · ' + e.capacidadTotal + ' personas'));
        });
    }
});
