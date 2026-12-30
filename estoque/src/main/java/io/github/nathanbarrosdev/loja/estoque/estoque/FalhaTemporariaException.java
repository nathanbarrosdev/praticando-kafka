package io.github.nathanbarrosdev.loja.estoque.estoque;

public class FalhaTemporariaException extends RuntimeException {
    public FalhaTemporariaException(String message) {
        super(message);
    }
}
