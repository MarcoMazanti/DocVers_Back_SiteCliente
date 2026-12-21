package tg.DocVers.SiteCliente.DTO;

import tg.DocVers.SiteCliente.Entity.Plano;

import java.math.BigDecimal;

public record PlanoDTO(Long id,
                       String codigo,
                       String nome,
                       String descricao,
                       BigDecimal precoMensal,
                       BigDecimal precoAnual,
                       BigDecimal precoPoloAdicional,
                       int polosIncluidos,
                       long armazenamentoGb,
                       long chamadasApiMes) {
    public PlanoDTO(Plano plano) {
        this(plano.getId(), plano.getCodigo(), plano.getNome(), plano.getDescricao(),
                plano.getPrecoMensal(), plano.getPrecoAnual(), plano.getPrecoPoloAdicional(),
                plano.getPolosIncluidos(), plano.getArmazenamentoGb(), plano.getChamadasApiMes());
    }
}