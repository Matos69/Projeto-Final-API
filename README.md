# GRUENGS — Sistema de Caronas do IFSP Câmpus Guarulhos

Projeto da disciplina **APIs e Microsserviços (GRUAPIM)** — IFSP Câmpus Guarulhos, estruturado inicialmente como **Monólito Modular (Fase 4)** em Spring Boot 3 (Java 21) com 6 *Bounded Contexts* e fronteiras estritas via `RateioPort`.

## Documentação Arquitetural

Consulte [ARQUITETURA.md](ARQUITETURA.md) para detalhes completos sobre:
- Mapeamento dos 6 *Bounded Contexts* (`identidade`, `rotas`, `caronas`, `rateio`, `reputacao`, `cae`)
- Context Map e relacionamentos DDD
- Justificativa da escolha do contexto `rateio` (Arquitetura em Camadas com DTOs) para futura extração
- Regras de fronteira entre `caronas` e `rateio`

## Estrutura do Projeto

```text
Projeto-Final-API/
├── ARQUITETURA.md
├── README.md
└── monolito/
    ├── mvnw / mvnw.cmd
    ├── pom.xml
    └── src/
        ├── main/java/br/edu/ifsp/gruengs/
        │   ├── GruengsMonolitoApplication.java
        │   ├── identidade/
        │   ├── rotas/
        │   ├── caronas/
        │   ├── rateio/
        │   ├── reputacao/
        │   └── cae/
        └── test/java/br/edu/ifsp/gruengs/
```

## Como Compilar, Testar e Executar

Na pasta `monolito/`:

```bash
./mvnw clean package
./mvnw spring-boot:run
```

A aplicação sobe na porta **`8080`** com banco **H2 em memória** (`jdbc:h2:mem:gruengs`, console em `http://localhost:8080/h2-console`).

## Validação Rápida Ponta a Ponta

1. Criar reserva em `caronas` (dispara cálculo automático via `RateioPort`):
```bash
curl -X POST http://localhost:8080/api/caronas/reservas \
  -H "Content-Type: application/json" \
  -d '{"viagemId":10,"passageiroId":2,"pontoEmbarque":"Centro de Guarulhos","custoTotalViagem":30.00,"totalParticipantes":3}'
```

2. Consultar rateios da viagem `10`:
```bash
curl http://localhost:8080/api/rateios/viagem/10
```

3. Confirmar pagamento de um rateio (`{rateioId}`):
```bash
curl -X POST http://localhost:8080/api/rateios/1/confirmar-pagamento
```

4. Cancelar a viagem `10` (cancela reservas e aciona estorno via `RateioPort`):
```bash
curl -X POST http://localhost:8080/api/caronas/viagens/10/cancelar \
  -H "Content-Type: application/json" \
  -d '{"motivo":"Imprevisto do motorista"}'
```
