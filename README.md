# Appcopapro - Plataforma Digital de Álbum de Figurinhas (Copa 2026)

Este projeto é uma plataforma digital completa para colecionadores de figurinhas da Copa do Mundo 2026, desenvolvida com foco em alta concorrência, consistência de dados e arquitetura distribuída.

## 🏗️ Arquitetura e Stack Tecnológica

O sistema utiliza uma arquitetura de microserviços/serviços especializados:

*   **Backend Core (Java 21):** Responsável pelas transações financeiras, gestão de usuários, inventário e o motor de sorteio (Gacha Engine).
    *   *Tecnologias:* Spring Boot 3.x, JPA/Hibernate, PostgreSQL, Flyway, Redis, RabbitMQ.
*   **Trading Service (Node.js/TypeScript):** Gerencia as trocas em tempo real via WebSockets.
    *   *Tecnologias:* Socket.io, Redis Adapter (escalabilidade), amqplib (RabbitMQ).
*   **Banco de Dados:** PostgreSQL para persistência relacional.
*   **Cache:** Redis para performance de leitura no Gacha e sincronismo de WebSockets.
*   **Mensageria:** RabbitMQ para desacoplamento entre o serviço de trocas e o core financeiro/JPA.
*   **Infraestrutura:** Docker e Docker Compose para orquestração de todos os serviços.

## 📁 Estrutura do Projeto

```text
appcopapro/
├── backend/ (Implícito no root)
│   ├── src/main/java/br/com/solivos/appcopapro/
│   │   ├── domain/
│   │   │   ├── dto/        # Records (Java 21) para imutabilidade
│   │   │   ├── entity/     # Entidades JPA com UUID v4
│   │   │   └── enums/      # Tipos de cards e status
│   │   ├── repository/     # Interfaces Spring Data JPA
│   │   └── service/        # GachaEngineService (Lógica de sorteio)
│   └── src/main/resources/
│       ├── db/migration/   # Scripts Flyway (V1__Initial_Setup.sql)
│       └── application.properties
├── trading-service/        # Microserviço de trocas (Node.js)
│   ├── src/
│   │   └── index.ts        # WebSocket Server e RabbitMQ Publisher
│   ├── package.json
│   └── tsconfig.json
├── docker-compose.yml      # Orquestração de containers
└── pom.xml                 # Gerenciamento de dependências Maven
```

## 🚀 Funcionalidades Implementadas

### 1. Gacha Engine (Motor de Sorteio)
Localizado em `GachaEngineService.java`, o motor segue as probabilidades exatas:
*   **Card Regular:** 82%
*   **Card Destaque:** 15%
*   **Card Revelação:** 3%
*   **Regra:** Cada pacote contém exatamente 10 figurinhas.
*   **Performance:** Utiliza `@Cacheable` (Redis) para buscar cards ativos, evitando acessos desnecessários ao disco.

### 2. Trading em Tempo Real
O `trading-service` utiliza WebSockets para garantir que as trocas sejam rápidas:
*   **Matchmaking:** Notificação em tempo real de novas propostas.
*   **Atomicidade:** Ao aceitar uma troca, o serviço Node.js publica um evento no RabbitMQ (`trocas_concluidas_queue`), garantindo que o backend Java processe a mudança de posse de forma segura.

### 3. Modelagem de Dados
Configurada via Flyway para garantir consistência em todos os ambientes:
*   **UUID v4:** Todas as chaves primárias utilizam identificadores universais.
*   **Soft-Delete:** Suporte nativo para jogadores cortados (`esta_ativo = false`).
*   **Histórico:** Sistema de posse que permite que usuários mantenham figurinhas de jogadores cortados como itens "Históricos".

## 🛠️ Como Executar

1.  Certifique-se de ter o **Docker** e **Docker Compose** instalados.
2.  Na raiz do projeto, execute:
    ```bash
    docker-compose up --build
    ```
3.  O Backend Java estará disponível em `http://localhost:8080`.
4.  O Serviço de Trading (WebSockets) estará em `ws://localhost:3000`.

## 🛡️ Diretrizes de Engenharia Aplicadas

*   **Java 21:** Uso extensivo de `record`, `switch expressions` e melhorias de performance.
*   **Clean Code:** Métodos pequenos, responsabilidade única e tratamento rigoroso de `NullPointerException`.
*   **Segurança de Dados:** Nenhuma marca de terceiros (ex: Panini) é citada no código ou banco de dados.
*   **Resiliência:** Uso de filas para garantir que transações críticas não se percam em caso de instabilidade.
