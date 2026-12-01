// Validação rápida no navegador. O servidor valida tudo de novo (a validação real é a do back-end).
const cadastroForm = document.getElementById("cadastroForm");
if (cadastroForm) {
  cadastroForm.addEventListener("submit", e => {
    const val = id => document.getElementById(id);
    const ids = ["nome", "telefone", "email", "tipo", "senha", "confirmarSenha", "aceitouTermos"];
    ids.forEach(id => { const el = val(id + "Error"); if (el) el.textContent = ""; });

    let valid = true;
    const show = (id, text) => { val(id + "Error").textContent = text; valid = false; };

    if (val("nome").value.trim().length < 3) show("nome", "Informe seu nome completo.");
    if (val("telefone").value.trim().length < 8) show("telefone", "Informe um telefone válido.");
    if (!val("email").value.includes("@")) show("email", "Digite um e-mail válido.");
    if (!val("tipo").value) show("tipo", "Selecione o tipo de usuário.");
    if (val("senha").value.length < 6) show("senha", "Use pelo menos 6 caracteres.");
    if (val("senha").value !== val("confirmarSenha").value) show("confirmarSenha", "As senhas não são iguais.");
    if (!val("aceitouTermos").checked) show("aceitouTermos", "Aceite os termos de uso para continuar.");

    if (!valid) e.preventDefault();
  });
}
