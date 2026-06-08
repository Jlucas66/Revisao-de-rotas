package br.com.together.exception;

public class ParticipacaoNaoEncontradaException extends RuntimeException {
    public ParticipacaoNaoEncontradaException(String message) {
        super(message);
    }
}
