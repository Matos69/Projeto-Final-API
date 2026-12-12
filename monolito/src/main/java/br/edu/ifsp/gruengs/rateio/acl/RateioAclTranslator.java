package br.edu.ifsp.gruengs.rateio.acl;

import br.edu.ifsp.gruengs.rateio.dto.CalcularRateioRequestDTO;
import br.edu.ifsp.gruengs.rateio.dto.EstornoViagemResponseDTO;
import br.edu.ifsp.gruengs.rateio.dto.RateioResponseDTO;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Tradutor da Camada Anticorrupção (ACL) entre o contrato HTTP externo do {@code rateio-service}
 * e os DTOs de domínio internos do monólito.
 */
@Component
public class RateioAclTranslator {

    public ExternalCalcularRateioRequest toExternalRequest(CalcularRateioRequestDTO request) {
        return new ExternalCalcularRateioRequest(
                request.viagemId(),
                request.reservaId(),
                request.passageiroId(),
                request.custoTotalViagem(),
                request.totalParticipantes()
        );
    }

    public RateioResponseDTO toDomainRateio(ExternalRateioResponse external) {
        if (external == null) {
            throw new RateioIntegracaoException("Resposta vazia recebida do serviço externo de rateio.");
        }
        return new RateioResponseDTO(
                external.id(),
                external.viagemId(),
                external.reservaId(),
                external.passageiroId(),
                external.custoTotalViagem(),
                external.totalParticipantes(),
                external.valorCota(),
                external.status(),
                external.criadoEm(),
                external.atualizadoEm()
        );
    }

    public EstornoViagemResponseDTO toDomainEstorno(ExternalEstornoViagemResponse external) {
        if (external == null) {
            throw new RateioIntegracaoException("Resposta de estorno vazia recebida do serviço externo de rateio.");
        }
        List<RateioResponseDTO> rateios = external.rateios() == null
                ? List.of()
                : external.rateios().stream().map(this::toDomainRateio).toList();

        return new EstornoViagemResponseDTO(
                external.viagemId(),
                external.quantidadeEstornada(),
                external.valorTotalEstornado(),
                external.status(),
                rateios
        );
    }
}
