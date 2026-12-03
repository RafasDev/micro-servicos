# Microserviços com Spring Boot, RabbitMQ e Docker

Único pré-requisito: **Docker** (com Docker Compose). Não precisa instalar Java nem Maven.

## Arquitetura
| Serviço | Porta | Papel |
|---|---|---|
| catalogo-service | 8081 | API REST de produtos (catálogo) |
| pedido-service | 8082 | Cria pedidos. Consulta o Catálogo por **REST** e publica evento no **RabbitMQ** |
| notificacao-service | - | Consome a fila `pedidos.criados` e "notifica" (log) |
| rabbitmq | 15672 | Broker de mensagens (painel: guest / guest) |

## Como rodar
    git clone <url-do-repositorio>
    cd microservicos-spring
    docker compose up --build

(A primeira vez demora alguns minutos: o Docker baixa as imagens e compila os projetos.)

## Testando Linux
    curl localhost:8081/produtos/1
    curl -X POST "localhost:8082/pedidos?produtoId=1&quantidade=2"
    curl localhost:8082/pedidos
    docker compose logs notificacao-service     # veja a mensagem consumida


## Testando Windowns
Invoke-RestMethod -Uri "http://localhost:8081/produtos/1" -Method Get
Invoke-RestMethod -Uri "http://localhost:8082/pedidos?produtoId=1&quantidade=2" -Method Post
Invoke-RestMethod -Uri "http://localhost:8082/pedidos" -Method Get
docker compose logs notificacao-service     # veja a mensagem consumida


## Roteiro de demonstração
1. **REST (síncrono):** `docker compose stop catalogo-service` e crie um pedido: erro 503 na hora.
   Depois `docker compose start catalogo-service`.
2. **Mensageria (assíncrono):** `docker compose logs notificacao-service` `docker compose stop notificacao-service`, crie pedidos (continuam funcionando)
   e veja as mensagens acumuladas na fila no painel (http://localhost:15672, aba Queues).
   Ao rodar `docker compose start notificacao-service`, ele consome tudo que ficou na fila.

## Parar tudo
    docker compose down
