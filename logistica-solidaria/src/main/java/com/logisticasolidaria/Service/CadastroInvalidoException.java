package com.logisticasolidaria.Service;

/** Violação de regra de negócio no cadastro, associada a um campo do formulário. */
public class CadastroInvalidoException extends RuntimeException {

    private final String campo;

    public CadastroInvalidoException(String campo, String mensagem) {
        super(mensagem);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
