package br.edu.ifsp.gruengs.rateio.model;

import br.edu.ifsp.gruengs.rateio.exception.RateioBusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Entidade de domínio rico do contexto {@code rateio} (DDD Tático).
 * <p>
 * Encapsula cálculo proporcional com {@link BigDecimal} ({@link RoundingMode#HALF_UP}),
 * máquina de estados ({@code PENDENTE -> PAGO -> ESTORNADO}) e usa apenas IDs escalares externos.
 */
@Entity
@Table(name = "rateios")
public class Rateio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "viagem_id", nullable = false)
    private Long viagemId;

    @Column(name = "reserva_id")
    private Long reservaId;

    @Column(name = "passageiro_id", nullable = false)
    private Long passageiroId;

    @Column(name = "custo_total_viagem", nullable = false, precision = 10, scale = 2)
    private BigDecimal custoTotalViagem;

    @Column(name = "total_participantes", nullable = false)
    private Integer totalParticipantes;

    @Column(name = "valor_cota", nullable = false, precision = 10, scale = 2)
    private BigDecimal valorCota;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusRateio status;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    /** Construtor exigido pelo JPA/Hibernate; use o método fábrica {@link #criar}. */
    protected Rateio() {
    }

    private Rateio(
            Long viagemId,
            Long reservaId,
            Long passageiroId,
            BigDecimal custoTotalViagem,
            Integer totalParticipantes,
            BigDecimal valorCota,
            StatusRateio status,
            LocalDateTime agora
    ) {
        this.viagemId = viagemId;
        this.reservaId = reservaId;
        this.passageiroId = passageiroId;
        this.custoTotalViagem = custoTotalViagem;
        this.totalParticipantes = totalParticipantes;
        this.valorCota = valorCota;
        this.status = status;
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    /**
     * Fábrica de domínio: valida invariantes de entrada e calcula a cota proporcional em reais
     * (escala 2 com {@link RoundingMode#HALF_UP}), iniciando o ciclo em {@link StatusRateio#PENDENTE}.
     */
    public static Rateio criar(
            Long viagemId,
            Long reservaId,
            Long passageiroId,
            BigDecimal custoTotalViagem,
            Integer totalParticipantes
    ) {
        if (custoTotalViagem == null || custoTotalViagem.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RateioBusinessException("O custo total da viagem deve ser maior que zero.");
        }
        if (totalParticipantes == null || totalParticipantes < 1) {
            throw new RateioBusinessException("O total de participantes deve ser de pelo menos 1.");
        }

        BigDecimal custoNormalizado = custoTotalViagem.setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorCota = custoNormalizado.divide(
                BigDecimal.valueOf(totalParticipantes),
                2,
                RoundingMode.HALF_UP
        );

        return new Rateio(
                viagemId,
                reservaId,
                passageiroId,
                custoNormalizado,
                totalParticipantes,
                valorCota,
                StatusRateio.PENDENTE,
                LocalDateTime.now()
        );
    }

    /** Transita de {@code PENDENTE} para {@code PAGO}, protegendo contra dupla confirmação ou pagamento após estorno. */
    public void confirmarPagamento() {
        if (this.status == StatusRateio.ESTORNADO) {
            throw new RateioBusinessException("Não é possível confirmar pagamento de um rateio estornado.");
        }
        if (this.status == StatusRateio.PAGO) {
            throw new RateioBusinessException("O pagamento deste rateio já foi confirmado.");
        }
        this.status = StatusRateio.PAGO;
        this.atualizadoEm = LocalDateTime.now();
    }

    /** Estorna o rateio de forma idempotente; retorna {@code false} se já estiver {@code ESTORNADO}. */
    public boolean estornar() {
        if (this.status == StatusRateio.ESTORNADO) {
            return false;
        }
        this.status = StatusRateio.ESTORNADO;
        this.atualizadoEm = LocalDateTime.now();
        return true;
    }

    public Long getId() {
        return id;
    }

    public Long getViagemId() {
        return viagemId;
    }

    public Long getReservaId() {
        return reservaId;
    }

    public Long getPassageiroId() {
        return passageiroId;
    }

    public BigDecimal getCustoTotalViagem() {
        return custoTotalViagem;
    }

    public Integer getTotalParticipantes() {
        return totalParticipantes;
    }

    public BigDecimal getValorCota() {
        return valorCota;
    }

    public StatusRateio getStatus() {
        return status;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public LocalDateTime getAtualizadoEm() {
        return atualizadoEm;
    }
}
