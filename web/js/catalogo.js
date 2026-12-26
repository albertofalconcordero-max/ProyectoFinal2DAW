/*
 * CS_MARKET · catalogo.js
 * Página del catálogo: pide las skins a api/skins y las pinta en tarjetas.
 *   catalogo.html?cat=rifles | cuchillos | todas
 * El orden por precio lo hace el servidor (parámetro &orden=asc|desc).
 */

const TITULOS = {
    rifles: 'Rifles',
    cuchillos: 'Cuchillos',
    todas: 'Todas las skins'
};

/** Nombres oficiales en español del desgaste. */
const ESTADOS = {
    'Factory New': 'Recién fabricado',
    'Minimal Wear': 'Casi nuevo',
    'Field-Tested': 'Algo desgastado',
    'Well-Worn': 'Bastante desgastado',
    'Battle-Scarred': 'Deplorable'
};

const formatoEuros = new Intl.NumberFormat('es-ES', { style: 'currency', currency: 'EUR' });

let categoriaActual = 'todas';

/** Crea un elemento con clase y texto. Usamos textContent (no innerHTML) para no inyectar HTML. */
function crear(etiqueta, clase, texto) {
    const el = document.createElement(etiqueta);
    if (clase) el.className = clase;
    if (texto !== undefined && texto !== null) el.textContent = texto;
    return el;
}

function tarjetaSkin(skin, indice) {
    const tarjeta = crear('article', 'skin');
    // Variables CSS: color de la rareza y retraso de la animación de entrada (efecto cascada)
    tarjeta.style.setProperty('--rareza', skin.colorRareza || '#8b98a9');
    tarjeta.style.setProperty('--i', indice);

    const caja = crear('div', 'skin-imagen');
    const img = crear('img');
    img.src = skin.imagen;
    img.alt = skin.nombre;
    img.loading = 'lazy';
    img.onerror = () => { img.hidden = true; }; // si la imagen de Steam no carga, no se ve el icono roto
    caja.appendChild(img);

    const info = crear('div', 'skin-info');
    const esCuchillo = skin.categoria === 'cuchillos';
    info.appendChild(crear('span', 'skin-arma', (esCuchillo ? '★ ' : '') + (skin.arma || '')));
    info.appendChild(crear('h3', 'skin-patron', skin.patron || skin.nombre));
    const detalles = crear('div', 'skin-detalles');
    detalles.appendChild(crear('span', 'skin-estado', ESTADOS[skin.estado] || skin.estado));
    detalles.appendChild(crear('span', 'skin-rareza', skin.rareza));
    info.appendChild(detalles);

    const pie = crear('div', 'skin-pie');
    const precio = crear('div', 'skin-precio');
    if (typeof skin.precio === 'number') {
        precio.appendChild(crear('small', null, 'Desde'));
        precio.appendChild(crear('strong', null, formatoEuros.format(skin.precio)));
        if (typeof skin.cantidad === 'number') {
            precio.appendChild(crear('small', 'skin-cantidad', `${skin.cantidad} en venta`));
        }
    } else {
        precio.appendChild(crear('small', null, 'Precio'));
        precio.appendChild(crear('strong', 'sin-precio', 'No disponible'));
    }
    pie.appendChild(precio);

    if (skin.urlSkinport) {
        const enlace = crear('a', 'skin-enlace', 'Skinport ↗');
        enlace.href = skin.urlSkinport;
        enlace.target = '_blank';
        enlace.rel = 'noopener';
        pie.appendChild(enlace);
    }

    tarjeta.append(caja, info, pie);
    return tarjeta;
}

function pintarEsqueletos(rejilla, cuantos) {
    rejilla.replaceChildren();
    for (let i = 0; i < cuantos; i++) {
        rejilla.appendChild(crear('div', 'skin esqueleto'));
    }
}

async function cargarSkins() {
    const rejilla = document.getElementById('rejilla');
    const contador = document.getElementById('contador');
    const orden = document.getElementById('orden').value;

    document.getElementById('tituloCatalogo').textContent = TITULOS[categoriaActual];
    document.title = `${TITULOS[categoriaActual]} · CS_MARKET`;
    document.querySelectorAll('[data-cat]').forEach(b => {
        b.classList.toggle('activa', b.dataset.cat === categoriaActual);
    });

    contador.textContent = 'Cargando precios…';
    pintarEsqueletos(rejilla, categoriaActual === 'todas' ? 20 : 10);

    try {
        const url = `api/skins?categoria=${encodeURIComponent(categoriaActual)}&orden=${encodeURIComponent(orden)}`;
        const r = await pedirJson(url);
        if (!r.ok || !Array.isArray(r.datos)) {
            throw new Error(r.datos && r.datos.mensaje ? r.datos.mensaje : 'Error del servidor');
        }
        rejilla.replaceChildren(...r.datos.map(tarjetaSkin));
        const conPrecio = r.datos.filter(s => typeof s.precio === 'number').length;
        contador.textContent = `${r.datos.length} skins · ${conPrecio} con precio de Skinport`;
        if (conPrecio === 0 && r.datos.length > 0) {
            mostrarAviso('Skinport no ha respondido; los precios saldrán en unos minutos.', 'error');
        }
    } catch (e) {
        rejilla.replaceChildren(crear('p', 'catalogo-error', 'No se pudieron cargar las skins. ' + e.message));
        contador.textContent = '';
    }
}

document.addEventListener('DOMContentLoaded', () => {
    const parametro = new URLSearchParams(location.search).get('cat');
    categoriaActual = TITULOS[parametro] ? parametro : 'todas';

    // Botones de categoría: cambian sin recargar la página y actualizan la URL
    document.querySelectorAll('.filtro').forEach(boton => {
        boton.addEventListener('click', () => {
            categoriaActual = boton.dataset.cat;
            history.replaceState(null, '', `catalogo.html?cat=${categoriaActual}`);
            cargarSkins();
        });
    });
    document.getElementById('orden').addEventListener('change', cargarSkins);

    cargarSkins();
});
