package com.exemplo.pedido;

/** Evento publicado na fila quando um pedido é criado. */
public record PedidoCriado(int id, String produto, int quantidade) {}
