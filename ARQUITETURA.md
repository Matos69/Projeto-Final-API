# Arquitetura do Sistema GRUENGS — Monólito Modular e Estratégia de Extração

## 1. Visão Geral

O **GRUENGS** é o sistema de caronas solidárias sem fins lucrativos do **IFSP — Câmpus Guarulhos**, projetado conforme os padrões da disciplina **APIs e Microsserviços (GRUAPIM)**, combinando **Domain-Driven Design (DDD)** estratégico e tático com **Arquitetura em Camadas com DTOs** sobre **Spring Boot 3 (Java 21)**.

A arquitetura segue uma evolução incremental (estratégia *Monolith-First* / *Modular Monolith* descrita por Sam Newman e aplicada na disciplina):
- **Fase 4 (atual):** consolidação de um **Monólito Modular** com fronteiras explícitas entre 6 *Bounded Contexts*, isolamento de persistência (zero `@ManyToOne` entre contextos) e comunicação controlada por contratos públicos (`Port` + `DTO`).
- **Fase 5 (futura):** extração do contexto **`rateio`** para um microsserviço independente usando **Arquitetura em Camadas com DTOs**, substituindo a implementação local de `RateioPort` no monólito por um adaptador HTTP (`RestClient`/`WebClient`) sem alterar as regras de negócio de `caronas`.

---

## 2. Mapeamento dos 6 Bounded Contexts

| Bounded Context | Classificação DDD | Responsabilidade Exclusiva | Principais Termos da Linguagem Ubíqua | Dados Próprios |
| :--- | :--- | :--- | :--- | :--- |
| `identidade` | Supporting Subdomain | Cadastro institucional, verificação de vínculo com o IFSP Câmpus Guarulhos e papéis de acesso | Usuário, Prontuário (`GU...`), Papel (`MOTORISTA`, `PASSAGEIRO`, `CAE`), Vínculo Ativo | Perfil institucional, prontuário, papéis |
| `rotas` | Supporting Subdomain | Catálogo de trajetos frequentes até o câmpus, pontos de embarque/desembarque e estimativa de distância/custo | Rota, Ponto de Embarque, Origem, Destino (`IFSP Guarulhos`), Distância (km), Custo Estimado | Rotas e pontos de parada |
| `caronas` | **Core Domain** | Oferta de viagens, gestão de vagas, criação e cancelamento de reservas de passageiros | Viagem, Reserva, Vaga, Ponto de Embarque, Status da Reserva (`CONFIRMADA`, `CANCELADA`) | Reservas e estado de viagens |
| `rateio` | Supporting Subdomain (Financeiro) | Cálculo proporcional da divisão de custos entre participantes, controle de pagamento e estorno em cancelamentos | Rateio, Cota, Custo Total, Total de Participantes, `StatusRateio` (`PENDENTE`, `PAGO`, `ESTORNADO`), Estorno | Registros de rateio e histórico de status financeiro |
| `reputacao` | Supporting Subdomain | Avaliações pós-viagem entre motoristas e passageiros, cálculo de nota média e selos de confiança | Avaliação, Nota Média, Índice de Pontualidade, Selo | Notas e comentários de avaliação |
| `cae` | Supporting / Reporting (Agregador) | Consolidação de indicadores institucionais para a Coordenadoria de Apoio ao Ensino (adesão, ocupação média, CO₂ evitado) | Indicador Institucional, Taxa de Ocupação, Viagens Concluídas, CO₂ Evitado, Conformidade | Visões agregadas e métricas |

### Detalhamento dos Contextos

1. **`identidade`** (`br.edu.ifsp.gruengs.identidade`): autentica e expõe o perfil institucional da comunidade do IFSP Guarulhos. Na Fase 4, fornece endpoint dummy (`GET /api/identidade/perfil/{id}`).
2. **`rotas`** (`br.edu.ifsp.gruengs.rotas`): padroniza os trajetos urbanos até o câmpus (ex.: Centro de Guarulhos, Shopping Maia, Estação Guarulhos-Cecap). Na Fase 4, fornece endpoint dummy (`GET /api/rotas`).
3. **`caronas`** (`br.edu.ifsp.gruengs.caronas`): núcleo da proposta de valor do GRUENGS. Gerencia reservas e cancelamentos de viagens, orquestrando o cálculo e o estorno de cotas exclusivamente através da interface pública `RateioPort`.
4. **`rateio`** (`br.edu.ifsp.gruengs.rateio`): encapsula integralmente as regras de divisão proporcional de despesas da carona solidária (sem fins lucrativos), confirmação de pagamento da cota e estorno idempotente por viagem.
5. **`reputacao`** (`br.edu.ifsp.gruengs.reputacao`): mantém a confiança da comunidade acadêmica com pontuação e histórico de pontualidade. Na Fase 4, fornece endpoint dummy (`GET /api/reputacao/{usuarioId}`).
6. **`cae`** (`br.edu.ifsp.gruengs.cae`): provê métricas de impacto acadêmico e ambiental para a CAE, atuando como consumidor agregador. Na Fase 4, fornece endpoint dummy (`GET /api/cae/indicadores`).

---

## 3. Context Map

O diagrama abaixo representa os relacionamentos estratégicos entre os 6 *Bounded Contexts* segundo o DDD estratégico (Aula 10 e Aula 11 — GRUAPIM):

```mermaid
flowchart LR
    IDENTIDADE["identidade\n(Supporting)"]
    ROTAS["rotas\n(Supporting)"]
    CARONAS["caronas\n(Core Domain)"]
    RATEIO["rateio\n(Supporting Financeiro /\nCandidato à Extração)"]
    REPUTACAO["reputacao\n(Supporting)"]
    CAE["cae\n(Agregador / Reporting)"]

    CARONAS -->|"Customer/Supplier\n(Referência por ID: passageiroId)"| IDENTIDADE
    CARONAS -->|"Customer/Supplier\n(Referência por ID: rotaId)"| ROTAS
    CARONAS -->|"Customer/Supplier + OHS / Published Language\n(RateioPort + DTOs públicos)"| RATEIO
    REPUTACAO -->|"Customer/Supplier\n(Consumo por viagemId / usuarioId)"| CARONAS
    CAE -->|"ACL (Anti-Corruption Layer)\nAgregação de Indicadores"| CARONAS
    CAE -->|"ACL"| RATEIO
    CAE -->|"ACL"| IDENTIDADE
```

### Tabela de Relacionamentos

| Upstream (Fornecedor) | Downstream (Consumidor) | Padrão de Relacionamento | Mecanismo no Monólito Modular (Fase 4) |
| :--- | :--- | :--- | :--- |
| `rateio` | `caronas` | **Customer/Supplier** + **Open Host Service (OHS)** / **Published Language** | Interface pública `RateioPort` e DTOs imutáveis (`record`) em `rateio.dto` |
| `identidade` | `caronas` | **Customer/Supplier** | Referência apenas por ID escalar (`passageiroId`) |
| `rotas` | `caronas` | **Customer/Supplier** | Referência apenas por ID escalar / ponto de embarque |
| `caronas` | `reputacao` | **Customer/Supplier** | Referência por `viagemId` e `usuarioId` |
| `caronas`, `rateio`, `identidade` | `cae` | **Anti-Corruption Layer (ACL)** | Agregação desacoplada para indicadores da CAE |

---

## 4. Decisão Arquitetural: Escolha do Contexto `rateio` para Futura Extração

Seguindo os critérios estratégicos da **Aula 10 (Projeto Final)** e **Aula 11** do GRUAPIM, o contexto **`rateio`** foi selecionado como o primeiro candidato à extração para microsserviço independente, adotando **Arquitetura em Camadas com DTOs**.

### 4.1 Justificativa Estratégica da Escolha

1. **Taxa de Mudança Independente:** regras de divisão proporcional, arredondamento monetário, futuros meios de pagamento (ex.: Pix) e políticas de estorno evoluem em ritmo próprio em relação à gestão de reservas e vagas de `caronas`.
2. **Criticidade e Auditabilidade Financeira:** operações financeiras exigem rastreabilidade estrita de estado (`PENDENTE` → `PAGO` → `ESTORNADO`), idempotência no estorno e isolamento de dados.
3. **Baixo Acoplamento na Fronteira:** toda a interação com `caronas` resume-se a 4 operações claras (`calcular`, `listarPorViagem`, `confirmarPagamento`, `estornarPorViagem`) usando apenas identificadores escalares (`viagemId`, `reservaId`, `passageiroId`), sem dependências cíclicas nem compartilhamento de entidades JPA.
4. **Escalabilidade e Evolução Autónoma:** permite implantação, monitoramento e evolução independentes por uma squad dedicada sem interromper o fluxo de ofertas/reservas do domínio principal.

### 4.2 Estilo Interno: Arquitetura em Camadas com DTOs

Dentro de `br.edu.ifsp.gruengs.rateio`, aplica-se o padrão clássico consolidado nas Aulas 05, 06 e 07 do curso:
- `api/`: contrato público inter-modular (`RateioPort`).
- `dto/`: `record`s públicos de entrada/saída (`CalcularRateioRequestDTO`, `RateioResponseDTO`, `EstornoViagemResponseDTO`, `RateioErrorResponseDTO`), evitando vazar entidades JPA.
- `controller/`: `RateioController` REST (`/api/rateios/...`) usando `ResponseEntity` e `@Valid`.
- `service/`: `RateioService` (`@Service`, `@Transactional`) implementando `RateioPort`.
- `repository/`: `RateioRepository` (`JpaRepository<Rateio, Long>`).
- `model/`: entidade `Rateio` e enum `StatusRateio`, encapsulando invariantes:
  - `valorCota = custoTotalViagem / totalParticipantes` com escala `2` e `RoundingMode.HALF_UP`;
  - proibição de confirmar pagamento de rateio já `PAGO` ou `ESTORNADO`;
  - estorno idempotente por `viagemId`.
- `exception/`: exceções de domínio (`RateioNotFoundException`, `RateioBusinessException`) tratadas por `RateioExceptionHandler`.

---

## 5. Regras de Fronteira no Monólito Modular (Fase 4)

Para garantir que a futura extração de `rateio` na Fase 5 ocorra sem refatoração invasiva em `caronas`:

1. **Pacotes de Primeiro Nível Estritos:** `br.edu.ifsp.gruengs` contém apenas os 6 pacotes de contexto (`identidade`, `rotas`, `caronas`, `rateio`, `reputacao`, `cae`) além da classe de inicialização `GruengsMonolitoApplication`.
2. **Isolamento de Dependências (`caronas` -> `rateio`):**
   - `caronas` **não importa** nenhuma classe de `rateio.model`, `rateio.repository`, `rateio.service`, `rateio.controller` ou `rateio.exception`.
   - `caronas` depende **exclusivamente** de `br.edu.ifsp.gruengs.rateio.api.RateioPort` e dos DTOs públicos em `br.edu.ifsp.gruengs.rateio.dto.*`.
3. **Zero `@ManyToOne` entre Módulos:** a entidade `Reserva` (`caronas`) armazena apenas IDs escalares (`viagemId`, `passageiroId`, `rateioId`), assim como `Rateio` (`rateio`) armazena apenas `viagemId`, `reservaId` e `passageiroId`.
4. **Caminho de Extração (Strangler Fig):** na Fase 5, o pacote `rateio` será movido para um projeto Spring Boot próprio (ex.: `rateio-service`), enquanto no monólito bastará trocar o bean que implementa `RateioPort` por um adaptador REST (`RestClient`/`WebClient`) apontando para a API HTTP de `rateio`.

---

## 6. Contrato da API REST (Fase 4)

### 6.1 Endpoints Reais (Persistência H2 + Regras de Negócio)

| Módulo | Método & Rota | Descrição | Status de Sucesso |
| :--- | :--- | :--- | :--- |
| `rateio` | `POST /api/rateios/calcular` | Calcula a cota proporcional (`HALF_UP`) e cria rateio `PENDENTE` | `201 Created` |
| `rateio` | `GET /api/rateios/viagem/{viagemId}` | Lista todos os rateios associados a uma viagem | `200 OK` |
| `rateio` | `POST /api/rateios/{rateioId}/confirmar-pagamento` | Confirma pagamento do rateio (`PENDENTE` → `PAGO`) | `200 OK` |
| `rateio` | `POST /api/rateios/viagem/{viagemId}/estorno` | Estorna os rateios da viagem (`ESTORNADO`) | `200 OK` |
| `caronas` | `POST /api/caronas/reservas` | Persiste `Reserva` no H2 e chama `RateioPort.calcularRateio` | `201 Created` |
| `caronas` | `POST /api/caronas/viagens/{viagemId}/cancelar` | Cancela reservas da viagem e chama `RateioPort.estornarPorViagem` | `200 OK` |
| `caronas` | `GET /api/caronas/viagens/{viagemId}/reservas` | Lista reservas da viagem | `200 OK` |

#### Exemplos de Payload

**`POST /api/caronas/reservas`**
```json
{
  "viagemId": 10,
  "passageiroId": 2,
  "pontoEmbarque": "Centro de Guarulhos",
  "custoTotalViagem": 30.00,
  "totalParticipantes": 3
}
```

**`POST /api/caronas/viagens/10/cancelar`**
```json
{
  "motivo": "Imprevisto do motorista"
}
```

### 6.2 Endpoints Dummy (JSON Fixo)

| Módulo | Método & Rota | Finalidade |
| :--- | :--- | :--- |
| `identidade` | `GET /api/identidade/perfil/{id}` | Retorna perfil institucional simulado do IFSP Câmpus Guarulhos |
| `rotas` | `GET /api/rotas` | Retorna lista fixa de rotas de Guarulhos até o câmpus |
| `reputacao` | `GET /api/reputacao/{usuarioId}` | Retorna nota média e selos simulados do usuário |
| `cae` | `GET /api/cae/indicadores` | Retorna indicadores institucionais simulados da CAE |
