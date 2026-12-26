/*
 * CS_MARKET · app.js
 * Código común a todas las páginas:
 *   - pregunta al servidor si hay sesión (api/sesion) y ajusta la barra superior
 *   - login y registro (solo en index.html)
 *   - cerrar sesión
 *   - avisos flotantes ("toasts")
 *
 * Todas las URL son relativas ("api/login" y no "/api/login") para que
 * funcionen con el context path de Tomcat (/ProyectoGradoFinal2_Daw).
 */

/** fetch + JSON. Devuelve {ok, estado, datos}. */
async function pedirJson(url, opciones = {}) {
    const respuesta = await fetch(url, { credentials: 'same-origin', ...opciones });
    let datos = null;
    try {
        datos = await respuesta.json();
    } catch (e) {
        // la respuesta no era JSON (por ejemplo, una página de error de Tomcat)
    }
    return { ok: respuesta.ok, estado: respuesta.status, datos };
}

/** Aviso que entra desde abajo y desaparece solo. tipo: 'ok' | 'error' */
function mostrarAviso(texto, tipo = 'ok') {
    const aviso = document.getElementById('aviso');
    if (!aviso) return;
    aviso.textContent = texto;
    aviso.className = 'aviso visible ' + tipo;
    clearTimeout(mostrarAviso.temporizador);
    mostrarAviso.temporizador = setTimeout(() => { aviso.className = 'aviso ' + tipo; }, 3200);
}

/* ---------- Sesión ---------- */

/** Pinta la página según haya o no usuario logueado. */
function aplicarSesion(sesion) {
    const logueado = Boolean(sesion && sesion.logueado);
    document.body.classList.toggle('logueado', logueado);

    const zona = document.getElementById('zonaUsuario');
    if (zona) zona.hidden = !logueado;
    const nombre = document.getElementById('nombreUsuario');
    if (nombre) nombre.textContent = logueado ? sesion.usuario : '';
    const entrar = document.getElementById('botonEntrar');
    if (entrar) entrar.hidden = logueado;

    const panel = document.getElementById('panelAuth');
    if (panel) panel.hidden = logueado;

    const saludo = document.getElementById('saludo');
    if (saludo) {
        saludo.hidden = !logueado;
        saludo.textContent = logueado ? `Hola, ${sesion.usuario}. ¿Qué miramos hoy?` : '';
    }
}

async function comprobarSesion() {
    try {
        const r = await pedirJson('api/sesion');
        aplicarSesion(r.ok ? r.datos : null);
    } catch (e) {
        aplicarSesion(null); // si el servidor no responde, tratamos al usuario como invitado
    }
}

async function cerrarSesion() {
    await pedirJson('api/logout', { method: 'POST' });
    mostrarAviso('Sesión cerrada. ¡Hasta pronto!');
    aplicarSesion(null);
}

/* ---------- Login y registro (index.html) ---------- */

function prepararPanelAuth() {
    const panel = document.getElementById('panelAuth');
    if (!panel) return;

    const mensaje = document.getElementById('mensajeForm');
    const pestanas = panel.querySelectorAll('.pestana');

    // Cambiar entre "Iniciar sesión" y "Registrarse"
    pestanas.forEach((pestana, indice) => {
        pestana.addEventListener('click', () => {
            pestanas.forEach(p => p.classList.toggle('activa', p === pestana));
            panel.style.setProperty('--pestana', indice); // mueve la rayita naranja (CSS)
            panel.querySelectorAll('.formulario').forEach(f => {
                f.hidden = f.id !== pestana.dataset.form;
            });
            mensaje.textContent = '';
            mensaje.className = 'mensaje-form';
        });
    });

    panel.querySelectorAll('.formulario').forEach(form => {
        form.addEventListener('submit', async evento => {
            evento.preventDefault(); // no recargar la página: lo mandamos con fetch

            // Validación rápida en el navegador (el servidor vuelve a validar todo)
            if (!form.checkValidity()) {
                form.classList.add('agitar');
                setTimeout(() => form.classList.remove('agitar'), 500);
                mostrarError('Revisa los campos marcados.');
                return;
            }
            if (form.password2 && form.password.value !== form.password2.value) {
                mostrarError('Las contraseñas no coinciden.');
                return;
            }

            const boton = form.querySelector('button[type=submit]');
            boton.disabled = true;
            boton.classList.add('cargando');
            try {
                // URLSearchParams envía los campos como application/x-www-form-urlencoded,
                // que es lo que lee request.getParameter() en el servlet.
                const r = await pedirJson(form.dataset.api, {
                    method: 'POST',
                    body: new URLSearchParams(new FormData(form))
                });
                if (r.ok && r.datos && r.datos.ok) {
                    mostrarAviso(r.datos.mensaje, 'ok');
                    form.reset();
                    // Animación de salida del panel y luego lo quitamos
                    panel.classList.add('saliendo');
                    setTimeout(() => {
                        panel.classList.remove('saliendo');
                        aplicarSesion({ logueado: true, usuario: r.datos.usuario });
                    }, 450);
                } else {
                    mostrarError(r.datos ? r.datos.mensaje : 'Error inesperado del servidor.');
                }
            } catch (e) {
                mostrarError('No se pudo contactar con el servidor.');
            } finally {
                boton.disabled = false;
                boton.classList.remove('cargando');
            }
        });
    });

    function mostrarError(texto) {
        mensaje.textContent = texto;
        mensaje.className = 'mensaje-form error';
    }
}

/* ---------- Imágenes de las tarjetas de categoría (index.html) ---------- */

async function cargarPreviews() {
    const tarjetas = document.querySelectorAll('[data-preview]');
    if (tarjetas.length === 0) return;
    try {
        const r = await pedirJson('api/skins?categoria=todas');
        if (!r.ok || !Array.isArray(r.datos)) return;
        const rifle = r.datos.find(s => s.categoria === 'rifles');
        const cuchillo = r.datos.find(s => s.categoria === 'cuchillos');
        const elegidas = {
            rifles: rifle,
            cuchillos: cuchillo,
            todas: r.datos.find(s => s.patron === 'Howl') || rifle
        };
        tarjetas.forEach(t => {
            const skin = elegidas[t.dataset.preview];
            const img = t.querySelector('img');
            if (skin && skin.imagen && img) {
                img.onload = () => { img.hidden = false; img.classList.add('aparecer'); };
                img.src = skin.imagen;
                img.alt = skin.nombre;
            }
        });
    } catch (e) {
        // sin imágenes no pasa nada: las tarjetas siguen funcionando
    }
}

/* ---------- Arranque ---------- */

document.addEventListener('DOMContentLoaded', () => {
    comprobarSesion();
    prepararPanelAuth();
    cargarPreviews();
    const logout = document.getElementById('botonLogout');
    if (logout) logout.addEventListener('click', cerrarSesion);
});
