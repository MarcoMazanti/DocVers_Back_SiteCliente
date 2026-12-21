package tg.DocVers.SiteCliente.External;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tg.DocVers.SiteCliente.Exception.DadosInvalidosException;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Set;

// Repassa as chamadas do site para a API de Documentações.
// A API só é acessada daqui, com as credenciais internas + id_instituicao (a instituição da SESSÃO).
@Service
public class DocsProxyService {
    private static final List<String> PREFIXOS = List.of("/api/docInfo", "/api/documentacao", "/api/tags");
    private static final Set<String> METODOS = Set.of("GET", "POST", "PUT", "PATCH", "DELETE");
    // Únicos headers do navegador que seguem para a API
    private static final List<String> HEADERS_REPASSADOS = List.of(
            HttpHeaders.CONTENT_TYPE, HttpHeaders.ACCEPT, "limit", "batch");
    // Únicos headers da API que voltam para o navegador
    private static final List<String> HEADERS_RESPOSTA = List.of(
            HttpHeaders.CONTENT_TYPE, HttpHeaders.CONTENT_DISPOSITION);

    @Autowired
    private RestClient docsRestClient;

    @Value("${internal.id}")
    private String internalId;
    @Value("${internal.secret}")
    private String internalSecret;

    public ResponseEntity<byte[]> encaminhar(String metodo, String caminho, String query,
                                             HttpHeaders headersOriginais, byte[] corpo, Long idInstituicao) {
        if (!METODOS.contains(metodo.toUpperCase(Locale.ROOT))) return ResponseEntity.status(405).build();
        if (!caminhoPermitido(caminho)) throw new DadosInvalidosException("Caminho inválido.");

        URI uri = URI.create(caminho + (query == null || query.isBlank() ? "" : "?" + query));

        RestClient.RequestBodySpec requisicao = docsRestClient
                .method(HttpMethod.valueOf(metodo.toUpperCase(Locale.ROOT)))
                .uri(uri)
                .headers(h -> {
                    for (String nome : HEADERS_REPASSADOS) {
                        String valor = headersOriginais.getFirst(nome);
                        if (valor != null) h.set(nome, valor);
                    }
                    h.set("client_id", internalId);
                    h.set("client_secret", internalSecret);
                    h.set("id_instituicao", String.valueOf(idInstituicao));
                });

        if (corpo != null && corpo.length > 0) requisicao.body(corpo);

        return requisicao.exchange((req, res) -> {
            HttpHeaders saida = new HttpHeaders();
            for (String nome : HEADERS_RESPOSTA) {
                String valor = res.getHeaders().getFirst(nome);
                if (valor != null) saida.set(nome, valor);
            }
            byte[] body = res.bodyTo(byte[].class);
            return ResponseEntity.status(res.getStatusCode()).headers(saida).body(body);
        });
    }

    // Só os 3 controllers de documentação; bloqueia "..", "//", "\", ";" e versões codificadas
    static boolean caminhoPermitido(String caminho) {
        if (caminho == null) return false;
        String minusculo = caminho.toLowerCase(Locale.ROOT);
        if (minusculo.contains("..") || minusculo.contains("//") || minusculo.contains("\\")
                || minusculo.contains(";") || minusculo.contains("%2e") || minusculo.contains("%2f")
                || minusculo.contains("%5c") || minusculo.contains("%00")) return false;

        return PREFIXOS.stream().anyMatch(prefixo ->
                caminho.equals(prefixo) || caminho.startsWith(prefixo + "/"));
    }
}