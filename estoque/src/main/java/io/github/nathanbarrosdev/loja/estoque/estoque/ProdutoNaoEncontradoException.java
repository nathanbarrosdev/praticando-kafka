package io.github.nathanbarrosdev.loja.estoque.estoque;

public class ProdutoNaoEncontradoException extends RuntimeException {
    public ProdutoNaoEncontradoException(String produtoId) {
        super("Produto não encontrado no estoque: " + produtoId);
    }
}
