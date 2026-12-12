# GRUENGS — Sistema de Caronas do IFSP Câmpus Guarulhos

Projeto da disciplina **APIs e Microsserviços (GRUAPIM)** — IFSP Câmpus Guarulhos, evoluído do **Monólito Modular (Fase 4, tag `monolito-modular`)** para a **Arquitetura Distribuída com Microsserviço Extraído (Fase 5)** em Spring Boot 3 (Java 21).

## Arquitetura (Fase 5 — Extração de `rateio-service`)

- **`rateio-service/` (porta `8081`):** microsserviço independente dono do Bounded Context `rateio` (entidade JPA `Rateio`, repositório H2 `rateiodb`, `RateioService` e `RateioController`).
- **`monolito/` (porta `8080`):** mantém os módulos `caronas`, `identidade`, `rotas`, `reputacao` e `cae` com banco H2 próprio (`gruengs`). O pacote `rateio` no monólito agora expõe apenas o contrato público (`RateioPort` + DTOs de domínio) e uma **Camada Anticorrupção (ACL)** implementada com `RestClient` (`RateioHttpClientAdapter`), configurada via `rateio.service.url=http://localhost:8081`.

Consulte [ARQUITETURA.md](ARQUITETURA.md) para o mapeamento completo dos 6 *Bounded Contexts*, *Context Map* e decisões estratégicas de DDD.

## Estrutura do Repositório

```text
Projeto-Final-API/
├── ARQUITETURA.md
├── README.md
├── monolito/                        # Porta 8080 (caronas + ACL RestClient + módulos dummy)
│   ├── mvnw / mvnw.cmd
│   ├── pom.xml
│   └── src/main/java/br/edu/ifsp/gruengs/
│       ├── GruengsMonolitoApplication.java
│       ├── caronas/                 # Reserva, CaronaService (usa apenas RateioPort), CaronaController
│       ├── rateio/
│       │   ├── api/RateioPort.java
│       │   ├── dto/
│       │   └── acl/                 # RestClient + tradutores ACL para http://localhost:8081
│       ├── identidade/
│       ├── rotas/
│       ├── reputacao/
│       └── cae/
└── rateio-service/                  # Porta 8081 (microsserviço extraído de Rateio)
    ├── mvnw / mvnw.cmd
    ├── pom.xml
    └── src/main/java/br/edu/ifsp/gruengs/rateio/
        ├── RateioServiceApplication.java
        ├── controller/RateioController.java
        ├── service/RateioService.java
        ├── repository/RateioRepository.java
        ├── model/
        ├── dto/
        └── exception/
```

## Como Compilar e Subir os Dois Projetos

### 1. Subir o `rateio-service` (Terminal 1 — Porta `8081`)

```bash
cd rateio-service
./mvnw clean package
./mvnw spring-boot:run
```

### 2. Subir o `monolito` (Terminal 2 — Porta `8080`)

```bash
cd monolito
./mvnw clean package
./mvnw spring-boot:run
```

> Em Windows PowerShell, use `.\mvnw.cmd` caso o script `mvnw` não esteja no contexto Bash. O `monolito` aponta para o microsserviço pela propriedade `rateio.service.url=http://localhost:8081` em [application.properties](monolito/src/main/resources/application.properties).

## Sequência `curl` — Fluxo Distribuído Ponta a Ponta

1. **Criar reserva no `monolito` (`8080`)** — salva a reserva e chama `POST http://localhost:8081/api/rateios/calcular` via `RestClient` + ACL:
```bash
curl -i -X POST http://localhost:8080/api/caronas/reservas \
  -H "Content-Type: application/json" \
  -d '{"viagemId":10,"passageiroId":2,"pontoEmbarque":"Centro de Guarulhos","custoTotalViagem":30.00,"totalParticipantes":3}'
```

2. **Consultar o rateio diretamente no `rateio-service` (`8081`)**:
```bash
curl -i http://localhost:8081/api/rateios/viagem/10
```

3. **Confirmar pagamento diretamente no `rateio-service` (`8081`)**:
```bash
curl -i -X POST http://localhost:8081/api/rateios/1/confirmar-pagamento
```

4. **Cancelar a viagem `10` no `monolito` (`8080`)** — cancela as reservas no monólito e chama `POST http://localhost:8081/api/rateios/viagem/10/estorno` via `RestClient` + ACL:
```bash
curl -i -X POST http://localhost:8080/api/caronas/viagens/10/cancelar \
  -H "Content-Type: application/json" \
  -d '{"motivo":"Imprevisto do motorista"}'
```

5. **Conferir estorno no `rateio-service` (`8081`) e reservas canceladas no `monolito` (`8080`)**:
```bash
curl -i http://localhost:8081/api/rateios/viagem/10
curl -i http://localhost:8080/api/caronas/viagens/10/reservas
```
