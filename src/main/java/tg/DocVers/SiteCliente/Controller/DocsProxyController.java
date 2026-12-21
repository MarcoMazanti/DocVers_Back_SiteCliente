package tg.DocVers.SiteCliente.Controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tg.DocVers.SiteCliente.External.DocsProxyService;

import java.io.IOException;
import java.util.Collections;

// Mesmo caminho da API de Documentação: o site chama /api/docInfo/..., /api/documentacao/... e /api/tags/...
@RestController
public class DocsProxyController {
    private static final long LIMITE_CORPO = 26L * 1024 * 1024; // um pouco acima do limite de upload da API 1

    @Autowired
    private DocsProxyService docsProxyService;

    @RequestMapping({"/api/docInfo", "/api/docInfo/**",
            "/api/documentacao", "/api/documentacao/**",
            "/api/tags", "/api/tags/**"})
    public ResponseEntity<byte[]> encaminhar(HttpServletRequest request,
                                             @RequestAttribute("idInstituicao") Long idInstituicao) throws IOException {
        if (request.getContentLengthLong() > LIMITE_CORPO) return ResponseEntity.status(413).build();

        HttpHeaders headers = new HttpHeaders();
        Collections.list(request.getHeaderNames()).forEach(nome -> headers.set(nome, request.getHeader(nome)));

        byte[] corpo = request.getInputStream().readAllBytes();

        return docsProxyService.encaminhar(request.getMethod(), request.getRequestURI(), request.getQueryString(),
                headers, corpo, idInstituicao);
    }
}