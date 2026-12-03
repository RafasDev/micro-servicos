package com.exemplo.pedido;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

/** Microserviço de Pedidos (porta 8082): usa REST (para o Catálogo) e mensageria (para Notificações). */
@SpringBootApplication
public class PedidoApplication {

    public static final String FILA = "pedidos.criados";

    public static void main(String[] args) {
        SpringApplication.run(PedidoApplication.class, args);
    }

    @Bean
    Queue fila() {
        return new Queue(FILA, true);
    }

    @Bean
    Jackson2JsonMessageConverter conversorJson() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RestClient catalogoClient(@Value("${catalogo.url}") String url) {
        return RestClient.create(url);
    }
}
