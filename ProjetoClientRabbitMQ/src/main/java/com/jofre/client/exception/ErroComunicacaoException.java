package com.jofre.client.exception;

public class ErroComunicacaoException extends RuntimeException {

    public ErroComunicacaoException(String mensagem) {
        super(mensagem);
    }

    public ErroComunicacaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
