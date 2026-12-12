package br.edu.ifsp.gruengs.rateio.repository;

import br.edu.ifsp.gruengs.rateio.model.Rateio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RateioRepository extends JpaRepository<Rateio, Long> {

    List<Rateio> findByViagemId(Long viagemId);
}
