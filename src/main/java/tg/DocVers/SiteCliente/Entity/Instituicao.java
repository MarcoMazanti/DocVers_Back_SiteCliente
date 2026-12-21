package tg.DocVers.SiteCliente.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "instituicao")
public class Instituicao {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private Long idMatriz; // toda matriz possuirá este campo igual a 0, não podendo ser nulo
    private Long idEndereco;
    @Column(nullable = false, unique = true, length = 14)
    private String cnpj; // só dígitos
    @Column(nullable = false)
    private String emailInstitucional;
    private String telefone;
    private String nomeFantasia;
    private String razaoSocial;
    @Column(unique = true)
    private String clientId; // token gerado de forma aleatória, serve para identificar o usuário no banco no momento de autentica na API, o token deve ter 15 caracteres
    private String clientSecret; // token gerado de forma aleatória e armazenado em hash, o token puro deve ter 35 caracteres
    @Enumerated(EnumType.STRING)
    private SituacaoEmpresa situacao;

    public Instituicao(Long idMatriz, Long idEndereco, String cnpj, String emailInstitucional, String telefone,
                       String nomeFantasia, String razaoSocial, String clientId, String clientSecret) {
        this.idMatriz = idMatriz;
        this.idEndereco = idEndereco;
        setCnpj(cnpj);
        this.emailInstitucional = emailInstitucional;
        this.telefone = telefone;
        this.nomeFantasia = nomeFantasia;
        this.razaoSocial = razaoSocial;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        situacao = SituacaoEmpresa.ATIVA;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj == null ? null : cnpj.replaceAll("[^0-9]", "");
    }
}
