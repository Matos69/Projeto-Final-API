package br.edu.ifsp.gruengs;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Teste automatizado de governança arquitetural: garante as fronteiras do Monólito Modular
 * (ausência de imports internos de rateio em caronas, ausência de associações JPA cruzadas e remoção pós-extração).
 */
class FronteiraModularTest {

    @Test
    void caronasNaoDeveImportarAclOuInternosDeRateioEMonolitoNaoDeveTerInternosExtraidos() throws IOException {
        Path caronasRoot = Path.of("src/main/java/br/edu/ifsp/gruengs/caronas");
        Path rateioRoot = Path.of("src/main/java/br/edu/ifsp/gruengs/rateio");
        Path mainRoot = Path.of("src/main/java/br/edu/ifsp/gruengs");

        List<Path> arquivosCaronas;
        try (Stream<Path> walk = Files.walk(caronasRoot)) {
            arquivosCaronas = walk.filter(p -> p.toString().endsWith(".java")).toList();
        }
        assertThat(arquivosCaronas).isNotEmpty();

        boolean usaRateioPort = false;
        for (Path arquivo : arquivosCaronas) {
            String conteudo = Files.readString(arquivo);
            assertThat(conteudo)
                    .as("Arquivo %s não pode importar ACL ou internos de rateio", arquivo)
                    .doesNotContain("br.edu.ifsp.gruengs.rateio.acl")
                    .doesNotContain("br.edu.ifsp.gruengs.rateio.model")
                    .doesNotContain("br.edu.ifsp.gruengs.rateio.repository")
                    .doesNotContain("br.edu.ifsp.gruengs.rateio.service")
                    .doesNotContain("br.edu.ifsp.gruengs.rateio.controller")
                    .doesNotContain("br.edu.ifsp.gruengs.rateio.exception");

            if (conteudo.contains("br.edu.ifsp.gruengs.rateio.api.RateioPort")) {
                usaRateioPort = true;
            }
        }
        assertThat(usaRateioPort)
                .as("O módulo caronas deve se comunicar com rateio exclusivamente via RateioPort")
                .isTrue();

        assertThat(Files.exists(rateioRoot.resolve("model"))).isFalse();
        assertThat(Files.exists(rateioRoot.resolve("repository"))).isFalse();
        assertThat(Files.exists(rateioRoot.resolve("service"))).isFalse();
        assertThat(Files.exists(rateioRoot.resolve("controller"))).isFalse();
        assertThat(Files.exists(rateioRoot.resolve("acl"))).isTrue();

        List<Path> todosArquivosMain;
        try (Stream<Path> walk = Files.walk(mainRoot)) {
            todosArquivosMain = walk.filter(p -> p.toString().endsWith(".java")).toList();
        }
        for (Path arquivo : todosArquivosMain) {
            String conteudo = Files.readString(arquivo);
            assertThat(conteudo)
                    .as("Nenhum módulo deve usar @ManyToOne entre contextos (%s)", arquivo)
                    .doesNotContain("@ManyToOne");
        }
    }
}
