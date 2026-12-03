package com.exemplo.catalogo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Microserviço de Catálogo (porta 8081): expõe os produtos por uma API REST. */
@SpringBootApplication
@RestController
@RequestMapping("/produtos")
public class CatalogoApplication {

    public record Produto(int id, String nome, double preco) {}

    private static final Map<Integer, Produto> PRODUTOS = new TreeMap<>(Map.of(
            1, new Produto(1, "Livro", 49.90),
            2, new Produto(2, "Caneca", 29.90),
            3, new Produto(3, "Camiseta", 59.90)));

    public static void main(String[] args) {
        SpringApplication.run(CatalogoApplication.class, args);
    }

    @GetMapping
    public List<Produto> listar() {
        return new ArrayList<>(PRODUTOS.values());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produto> buscar(@PathVariable int id) {
        Produto p = PRODUTOS.get(id);
        return p == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(p);
    }
}
