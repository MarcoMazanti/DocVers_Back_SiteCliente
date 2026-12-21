package tg.DocVers.SiteCliente.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tg.DocVers.SiteCliente.DTO.PlanoDTO;
import tg.DocVers.SiteCliente.Service.PlanoService;

import java.util.List;

@RestController
@RequestMapping("/api/planos")
public class PlanoController {
    @Autowired
    private PlanoService planoService;

    @GetMapping
    public ResponseEntity<List<PlanoDTO>> listar() {
        return ResponseEntity.ok(planoService.listarAtivos());
    }
}