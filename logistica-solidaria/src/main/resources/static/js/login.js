const loginForm = document.getElementById("loginForm");
if (loginForm) {
  // Validação rápida no navegador; a autenticação real é feita pelo servidor.
  loginForm.addEventListener("submit", e => {
    const email = document.getElementById("email");
    const senha = document.getElementById("senha");
    const emailError = document.getElementById("emailError");
    const senhaError = document.getElementById("senhaError");

    emailError.textContent = "";
    senhaError.textContent = "";

    let valid = true;
    if (!email.value.trim() || !email.value.includes("@")) {
      emailError.textContent = "Digite um e-mail válido.";
      valid = false;
    }
    if (!senha.value) {
      senhaError.textContent = "Digite sua senha.";
      valid = false;
    }

    if (!valid) e.preventDefault();
  });
}

const forgotPassword = document.getElementById("forgotPassword");
if (forgotPassword) {
  forgotPassword.addEventListener("click", e => {
    e.preventDefault();
    alert("Demonstração acadêmica: a recuperação de senha seria enviada por e-mail.");
  });
}
