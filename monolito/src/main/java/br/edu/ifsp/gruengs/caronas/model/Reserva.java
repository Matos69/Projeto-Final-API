package br.edu.ifsp.gruengs.caronas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade JPA do módulo {@code caronas}.
 * <p>
 * Segue a regra de desacoplamento entre Bounded Contexts: não possui associações JPA para outros
 * módulos, armazenando apenas identificadores escalares ({@code viagemId}, {@code passageiroId}, {@code rateioId}).
 */
@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "viagem_id", nullable = false)
    private Long viagemId;

    @Column(name = "passageiro_id", nullable = false)
    private Long passageiroId;

    @Column(name = "ponto_embarque", length = 160)
    private String pontoEmbarque;

    @Column(name = "custo_total_viagem", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoTotalViagem;

    @Column(name = "total_participantes", nullable = false)
    private Integer totalParticipantes;

    @Column(name = "rateio_id")
    private Long rateioId;

    @Column(name = "valor_cota", precision = 10, scale = 2)
    private BigDecimal valorCota;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusReserva status;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    @Column(name = "atualizada_em", nullable = false)
    private LocalDateTime atualizadaEm;

    /** Construtor exigido pelo JPA/Hibernate; utilize {@link #criar} no código de domínio. */
    protected Reserva() {
    }

    /** Fábrica de domínio que inicializa uma reserva válida no estado {@link StatusReserva#CONFIRMADA}. */
    public static Reserva criar(
            Long viagemId,
            Long passageiroId,
            String pontoEmbarque,
            BigDecimal custoTotalViagem,
            Integer totalParticipantes
    ) {
        LocalDateTime agora = LocalDateTime.now();
        Reserva reserva = new Reserva();
        reserva.viagemId = viagemId;
        reserva.passageiroId = passageiroId;
        reserva.pontoEmbarque = pontoEmbarque;
        reserva.custoTotalViagem = custoTotalViagem;
        reserva.totalParticipantes = totalParticipantes;
        reserva.status = StatusReserva.CONFIRMADA;
        reserva.criadaEm = agora;
        reserva.atualizadaEm = agora;
        return reserva;
    }

    /** Registra o ID escalar do rateio gerado e o valor da cota sem criar vínculo JPA externo. */
    public void vincularRateio(Long rateioId, BigDecimal valorCota) {
        this.rateioId = rateioId;
        this.valorCota = valorCota;
        this.atualizadaEm = LocalDateTime.now();
    }

    /** Transita a reserva para {@link StatusReserva#CANCELADA} de forma idempotente. */
    public boolean cancelar() {
        if (this.status == StatusReserva.CANCELADA) {
            return false;
        }
        this.status = StatusReserva.CANCELADA;
        this.atualizadaEm = LocalDateTime.now();
        return true;
    }

    public Long getId() {
        return id;
    }

    public Long getViagemId() {
        return viagemId;
    }

    public Long getPassageiroId() {
        return passageiroId;
    }

    public String getPontoEmbarque() {
        return pontoEmbarque;
    }

    public BigDecimal getCustoTotalViagem() {
        return custoTotalViagem;
    }

    public Integer getTotalParticipantes() {
        return totalParticipantes;
    }

    public Long getRateioId() {
        return rateioId;
    }

    public BigDecimal getValorCota() {
        return valorCota;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public LocalDateTime getAtualizadaEm() {
        return atualizadaEm;
    }
}
