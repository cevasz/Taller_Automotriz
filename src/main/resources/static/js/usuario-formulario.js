const formularioUsuario = document.querySelector('[data-validar-usuario]');

if (formularioUsuario) {
    const campos = [...formularioUsuario.querySelectorAll('[data-requerido]')];

    function mostrarError(campo, mensaje) {
        const salida = document.getElementById('error-' + campo.id);
        if (salida.textContent !== mensaje) salida.textContent = mensaje;
        if (mensaje) campo.setAttribute('aria-invalid', 'true');
        else campo.removeAttribute('aria-invalid');
        return !mensaje;
    }

    function validar(campo) {
        const { value, validity } = campo;
        let mensaje = '';

        if ((campo.required || campo.id === 'clave' && value) && !value.trim()) {
            mensaje = campo.dataset.requerido;
        } else if (campo.id === 'telefono' && validity.patternMismatch) {
            mensaje = 'Escribe un número de teléfono válido.';
        } else if (campo.id === 'gmail' && validity.typeMismatch) {
            mensaje = 'Escribe un correo válido.';
        } else if (campo.id === 'clave' && value && [...value].length < 8) {
            mensaje = 'La contraseña debe tener al menos 8 caracteres.';
        } else if (campo.id === 'clave' && new TextEncoder().encode(value).length > 72) {
            mensaje = 'La contraseña admite hasta 72 bytes.';
        } else if (!validity.valid) {
            mensaje = campo.validationMessage;
        }

        return mostrarError(campo, mensaje);
    }

    formularioUsuario.noValidate = true;
    for (const campo of campos) {
        const salida = document.getElementById('error-' + campo.id);
        if (salida.textContent.trim()) campo.setAttribute('aria-invalid', 'true');
        campo.addEventListener('blur', () => validar(campo));
        campo.addEventListener('input', () => {
            if (campo.hasAttribute('aria-invalid') || campo.value) validar(campo);
        });
    }

    formularioUsuario.addEventListener('submit', evento => {
        const invalidos = campos.filter(campo => !validar(campo));
        if (invalidos.length) {
            evento.preventDefault();
            invalidos[0].focus();
        }
    });
}
