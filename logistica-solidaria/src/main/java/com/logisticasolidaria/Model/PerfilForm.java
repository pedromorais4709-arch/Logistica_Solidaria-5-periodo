package com.logisticasolidaria.Model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Campos que o próprio usuário pode alterar no perfil (e-mail e tipo não mudam por aqui). */
public class PerfilForm {

    @NotBlank(message = "Informe seu nome.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    private String nome;

    @NotBlank(message = "Informe um telefone.")
    @Pattern(regexp = "^[0-9()+\\-\\s]{8,20}$", message = "Informe um telefone válido.")
    private String telefone;

    @Size(max = 150, message = "O endereço deve ter no máximo 150 caracteres.")
    private String endereco;

    public static PerfilForm de(Usuario u) {
        PerfilForm f = new PerfilForm();
        f.setNome(u.getNome());
        f.setTelefone(u.getTelefone());
        f.setEndereco(u.getEndereco());
        return f;
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
}
