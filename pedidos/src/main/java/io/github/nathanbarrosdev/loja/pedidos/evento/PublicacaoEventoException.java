package io.github.nathanbarrosdev.loja.pedidos.evento;

public class PublicacaoEventoException extends RuntimeException {

    public PublicacaoEventoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

}
