const barra = document.querySelector('.barra-lateral');
if (barra) {
    const boton = barra.querySelector('.alternar-barra');
    const aplicar = plegada => {
        barra.classList.toggle('plegada', plegada);
        boton.setAttribute('aria-expanded', String(!plegada));
        const nombre = plegada ? 'Expandir menú' : 'Contraer menú';
        boton.setAttribute('aria-label', nombre);
        boton.title = nombre;
    };
    try {
        aplicar(localStorage.getItem('taller-menu-plegado') === 'true');
    } catch {
        aplicar(false);
    }
    boton.addEventListener('click', () => {
        const plegada = !barra.classList.contains('plegada');
        aplicar(plegada);
        try {
            localStorage.setItem('taller-menu-plegado', String(plegada));
        } catch {
            // El menú sigue funcionando si el navegador restringe el almacenamiento.
        }
    });
}

const confirmacionTaller = document.createElement('dialog');
if (typeof confirmacionTaller.showModal === 'function') {
    confirmacionTaller.className = 'detalle-modal';
    confirmacionTaller.setAttribute('aria-labelledby', 'titulo-confirmacion');
    confirmacionTaller.setAttribute('aria-describedby', 'texto-confirmacion');
    confirmacionTaller.innerHTML = `
        <h2 id="titulo-confirmacion">Confirmar acción</h2>
        <p id="texto-confirmacion"></p>
        <form method="dialog" class="acciones">
            <button class="boton-secundario" value="cancelar" autofocus>Cancelar</button>
            <button class="boton-riesgo" value="confirmar">Confirmar</button>
        </form>`;
    document.body.append(confirmacionTaller);
    const texto = confirmacionTaller.querySelector('#texto-confirmacion');
    let pendiente;
    let autorizado;

    document.addEventListener('submit', evento => {
        const boton = evento.submitter;
        if (!boton?.dataset.confirmar || autorizado === boton) return;
        evento.preventDefault();
        if (confirmacionTaller.open) return;
        pendiente = boton;
        texto.textContent = boton.dataset.confirmar;
        confirmacionTaller.returnValue = 'cancelar';
        confirmacionTaller.showModal();
    });

    confirmacionTaller.addEventListener('close', () => {
        const boton = pendiente;
        pendiente = undefined;
        if (confirmacionTaller.returnValue === 'confirmar' && boton?.form) {
            autorizado = boton;
            try {
                boton.form.requestSubmit(boton);
            } finally {
                autorizado = undefined;
            }
        } else {
            boton?.focus();
        }
    });
}
