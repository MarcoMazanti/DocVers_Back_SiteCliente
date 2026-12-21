package tg.DocVers.SiteCliente.Controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tg.DocVers.SiteCliente.DTO.ContratacaoDTO;
import tg.DocVers.SiteCliente.DTO.ContratacaoRespostaDTO;
import tg.DocVers.SiteCliente.Service.ContratacaoService;

@RestController
@RequestMapping("/api/contratacao")
public class ContratacaoController {
    @Autowired
    private ContratacaoService contratacaoService;

    @PostMapping
    public ResponseEntity<ContratacaoRespostaDTO> contratar(@Valid @RequestBody ContratacaoDTO dto) {
        return ResponseEntity.status(HttpStatus.OK).body(contratacaoService.contratar(dto));
    }
}