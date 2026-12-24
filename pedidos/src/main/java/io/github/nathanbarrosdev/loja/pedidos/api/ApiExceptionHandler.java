package io.github.nathanbarrosdev.loja.pedidos.api;

import io.github.nathanbarrosdev.loja.pedidos.evento.PublicacaoEventoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(PublicacaoEventoException.class)
    public ProblemDetail tratarFalhaPublicacao(PublicacaoEventoException e) {
        var problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Não foi possível registrar o pedido agora. Tente novamente em instantes."
        );

        problema.setTitle("Mensageria indisponível");
        return problema;
    }

}
