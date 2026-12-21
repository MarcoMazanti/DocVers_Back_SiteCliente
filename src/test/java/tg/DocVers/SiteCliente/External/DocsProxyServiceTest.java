package tg.DocVers.SiteCliente.External;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocsProxyServiceTest {
    @ParameterizedTest
    @ValueSource(strings = {
            "/api/docInfo", "/api/docInfo/all", "/api/docInfo/10/versao2",
            "/api/documentacao/doc/3f2b8c1e-0000-0000-0000-000000000000",
            "/api/tags", "/api/tags/byDocInfo/5"})
    void permiteSomenteOsControllersDeDocumentacao(String caminho) {
        assertTrue(DocsProxyService.caminhoPermitido(caminho));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/instituicao/create/matriz", "/api/instituicao/reset/secret",
            "/api/docInfoX", "/api/tagsfoo", "/api/docInfo/../instituicao/create/matriz",
            "/api/docInfo/%2e%2e/instituicao", "/api/docInfo/%2E%2E/instituicao",
            "/api/docInfo//all", "/api/docInfo/a\\b", "/api/docInfo;x=1/all", "/swagger-ui/index.html"})
    void bloqueiaTudoQueFogeDoPrefixo(String caminho) {
        assertFalse(DocsProxyService.caminhoPermitido(caminho));
    }

    @Test
    void nuloNaoEhPermitido() {
        assertFalse(DocsProxyService.caminhoPermitido(null));
    }
}