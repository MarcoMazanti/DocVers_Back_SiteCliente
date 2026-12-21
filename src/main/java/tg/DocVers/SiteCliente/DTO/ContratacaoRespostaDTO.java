package tg.DocVers.SiteCliente.DTO;

import java.time.LocalDate;
import java.util.UUID;

// clientId/clientSecret aparecem SÓ aqui (o secret fica em hash no banco e não pode ser recuperado depois).
public record ContratacaoRespostaDTO(Long idInstituicao,
                                     Long idUsuario,
                                     UUID codigoContrato,
                                     String plano,
                                     LocalDate dataFim,
                                     String clientId,
                                     String clientSecret) {
}