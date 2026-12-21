package tg.DocVers.SiteCliente.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "sessao_usuario")
public class SessaoUsuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash; // SHA-256 do token que vai no cookie
    @Column(nullable = false)
    private Long idUsuario;
    @Column(nullable = false)
    private Long idInstituicao;
    @Column(nullable = false)
    private LocalDateTime criadaEm;
    @Column(nullable = false)
    private LocalDateTime expiraEm;

    public SessaoUsuario(String tokenHash, Long idUsuario, Long idInstituicao, LocalDateTime criadaEm, LocalDateTime expiraEm) {
        this.tokenHash = tokenHash;
        this.idUsuario = idUsuario;
        this.idInstituicao = idInstituicao;
        this.criadaEm = criadaEm;
        this.expiraEm = expiraEm;
    }
}