package com.exemplo.notificacao;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** Microserviço de Notificações: apenas CONSOME mensagens da fila (não expõe API). */
@SpringBootApplication
public class NotificacaoApplication {

    public static final String FILA = "pedidos.criados";

    /** Mesmo formato do evento publicado pelo serviço de Pedidos. */
    public record PedidoCriado(int id, String produto, int quantidade) {}

    public static void main(String[] args) {
        SpringApplication.run(NotificacaoApplication.class, args);
    }

    @Bean
    Queue fila() {
        return new Queue(FILA, true);
    }

    @Bean
    Jackson2JsonMessageConverter conversorJson() {
        return new Jackson2JsonMessageConverter();
    }

    @RabbitListener(queues = FILA)
    public void receber(PedidoCriado evento) {
        System.out.println(">>> NOTIFICACAO: pedido #" + evento.id()
                + " criado: " + evento.quantidade() + "x " + evento.produto());
    }
}
