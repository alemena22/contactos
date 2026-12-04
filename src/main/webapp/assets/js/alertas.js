document.addEventListener("DOMContentLoaded", () => {
    const alerta = document.getElementById("alertaFlotante");
    if (alerta) {
        const mensaje = alerta.getAttribute("data-mensaje");
        const tipo = alerta.getAttribute("data-tipo");
        if (mensaje && mensaje.trim() !== "") {
            mostrarAlertaFlotante(mensaje, tipo);
            if (window.location.search.includes("exito=")) {
                window.history.replaceState({}, document.title, window.location.pathname);
            }
        }
    }
});

async function enviarFormularioAjax(form) {
    try {
        const body = new URLSearchParams(new FormData(form));
        const response = await fetch(form.action, {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
            body: body
        });

        const urlFinal = new URL(response.url);
        if (response.redirected && urlFinal.searchParams.has("exito")) {
            window.location.href = "index.jsp?exito=" + encodeURIComponent(urlFinal.searchParams.get("exito"));
            return;
        }

        const html = await response.text();
        const doc = new DOMParser().parseFromString(html, "text/html");
        const alerta = doc.getElementById("alertaFlotante");
        const msg = alerta ? alerta.getAttribute("data-mensaje") : "El servidor rechazó la operación";
        mostrarAlertaFlotante(msg, "error");
    } catch (error) {
        mostrarAlertaFlotante("Error de conexión con el servidor", "error");
    }
}

function mostrarAlertaFlotante(mensaje, tipo) {
    const contenedor = document.createElement("div");
    contenedor.className = "toast-flotante " + (tipo === "exito" ? "toast-exito" : "toast-error");

    const icono = document.createElement("i");
    icono.className = tipo === "exito" ? "bi bi-check-circle-fill" : "bi bi-exclamation-circle-fill";

    const texto = document.createElement("span");
    texto.textContent = mensaje;

    contenedor.appendChild(icono);
    contenedor.appendChild(texto);
    document.body.appendChild(contenedor);

    requestAnimationFrame(() => contenedor.classList.add("visible"));

    setTimeout(() => {
        contenedor.classList.remove("visible");
        setTimeout(() => contenedor.remove(), 300);
    }, 4000);
}
