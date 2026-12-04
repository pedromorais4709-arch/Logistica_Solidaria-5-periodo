package com.logisticasolidaria.Service;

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
