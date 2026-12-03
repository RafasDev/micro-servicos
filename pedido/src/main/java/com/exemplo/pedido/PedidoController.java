package com.exemplo.pedido;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    public record Produto(int id, String nome, double preco) {}

    public record Pedido(int id, int quantidade, Produto produto) {}

    private final List<Pedido> pedidos = new CopyOnWriteArrayList<>();
    private final AtomicInteger sequencia = new AtomicInteger();
    private final RestClient catalogo;
    private final RabbitTemplate rabbit;

    public PedidoController(RestClient catalogo, RabbitTemplate rabbit) {
        this.catalogo = catalogo;
        this.rabbit = rabbit;
    }

    @GetMapping
    public List<Pedido> listar() {
        return pedidos;
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestParam int produtoId,
                                   @RequestParam(defaultValue = "1") int quantidade) {
        Produto produto;
        try {
            // 1) REST (síncrono): pergunta ao serviço de Catálogo e ESPERA a resposta
            produto = catalogo.get()
                    .uri("/produtos/{id}", produtoId)
                    .retrieve()
                    .body(Produto.class);
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.badRequest().body(Map.of("erro", "produto nao existe"));
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("erro", "servico de catalogo indisponivel"));
        }

        Pedido pedido = new Pedido(sequencia.incrementAndGet(), quantidade, produto);
        pedidos.add(pedido);

        // 2) Mensageria (assíncrono): publica o evento na fila e SEGUE em frente
        rabbit.convertAndSend(PedidoApplication.FILA,
                new PedidoCriado(pedido.id(), produto.nome(), quantidade));

        return ResponseEntity.status(HttpStatus.CREATED).body(pedido);
    }
}
