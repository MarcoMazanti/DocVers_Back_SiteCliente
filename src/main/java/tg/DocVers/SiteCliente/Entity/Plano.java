package tg.DocVers.SiteCliente.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Immutable
@Entity
@Table(name = "plano")
public class Plano {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true) private String codigo; // "ESSENCIAL", "PROFISSIONAL", "REDE" (estável)
    private String nome;                            // o que aparece na tela
    private String descricao;
    private boolean ativo; // false = some do site, mas contratos antigos continuam válidos
    private int ordem; // ordem de exibição
    private BigDecimal precoMensal;
    private BigDecimal precoAnual;
    private BigDecimal precoPoloAdicional;
    private int polosIncluidos;
    private long armazenamentoGb;
    private long chamadasApiMes;

    // Apenas obteremos as informações do plano que está salvo no banco de dados, esta API NÃO DEVE ATUALIZAR ESTA ENTIDADE NO BANCO DE DADOS.
}