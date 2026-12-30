package io.github.nathanbarrosdev.loja.estoque.controller;

import io.github.nathanbarrosdev.loja.estoque.estoque.EstoqueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/estoque")
public class EstoqueController {

    private final EstoqueService estoqueService;

    public EstoqueController(EstoqueService estoqueService) {
        this.estoqueService = estoqueService;
    }

    @GetMapping
    public Map<String, Integer> listar() {
        return estoqueService.listar();
    }
}
