package br.com.together.exception;

public class MapaIndisponivelException extends RuntimeException {
    public MapaIndisponivelException() {
        super("Não foi possível carregar o mapa.");
    }
}