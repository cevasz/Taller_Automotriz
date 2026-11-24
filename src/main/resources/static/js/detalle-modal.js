const dialogoDetalle = document.createElement('dialog');

if (typeof dialogoDetalle.showModal === 'function') {
    const cerrar = document.createElement('button');
    cerrar.type = 'button';
    cerrar.className = 'boton-secundario boton-volver';
    cerrar.textContent = 'Volver al listado';
    cerrar.addEventListener('click', () => dialogoDetalle.close());

    const contenido = document.createElement('section');
    contenido.className = 'ficha-detalle';
    dialogoDetalle.className = 'detalle-modal';
    dialogoDetalle.setAttribute('aria-labelledby', 'titulo-detalle-modal');
    dialogoDetalle.append(cerrar, contenido);
    document.body.append(dialogoDetalle);

    let enlacePendiente;
    dialogoDetalle.addEventListener('close', () => {
        contenido.replaceChildren();
        enlacePendiente?.focus();
        enlacePendiente = undefined;
    });

    for (const enlace of document.querySelectorAll('[data-detalle-modal]')) {
        enlace.addEventListener('click', async (evento) => {
            if (evento.defaultPrevented || evento.button !== 0 ||
                evento.ctrlKey || evento.metaKey || evento.shiftKey || evento.altKey) return;

            evento.preventDefault();
            if (enlacePendiente) return;
            enlacePendiente = enlace;
            enlace.setAttribute('aria-busy', 'true');

            try {
                const respuesta = await fetch(enlace.href);
                if (!respuesta.ok || respuesta.redirected) {
                    location.assign(respuesta.redirected ? respuesta.url : enlace.href);
                    return;
                }

                const documento = new DOMParser().parseFromString(await respuesta.text(), 'text/html');
                const ficha = documento.querySelector('.ficha-detalle');
                const titulo = ficha?.querySelector('h1');
                if (!titulo) {
                    location.assign(enlace.href);
                    return;
                }

                ficha.querySelector('.boton-volver')?.remove();
                titulo.id = 'titulo-detalle-modal';
                contenido.replaceChildren(...ficha.childNodes);
                dialogoDetalle.showModal();
                cerrar.focus();
            } catch {
                location.assign(enlace.href);
            } finally {
                enlace.removeAttribute('aria-busy');
                if (!dialogoDetalle.open) enlacePendiente = undefined;
            }
        });
    }
}
