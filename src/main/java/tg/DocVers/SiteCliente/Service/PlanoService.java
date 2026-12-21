package tg.DocVers.SiteCliente.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tg.DocVers.SiteCliente.DTO.PlanoDTO;
import tg.DocVers.SiteCliente.Repository.PlanoRepository;

import java.util.List;

@Service
public class PlanoService {
    @Autowired
    private PlanoRepository planoRepository;

    public List<PlanoDTO> listarAtivos() {
        return planoRepository.findByAtivoTrueOrderByOrdemAsc().stream().map(PlanoDTO::new).toList();
    }
}