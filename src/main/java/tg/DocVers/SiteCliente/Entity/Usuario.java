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
@Table(name = "usuario")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long idInstituicao;
    private String nome;
    @Column(nullable = false, unique = true)
    private String email;
    private String telefone;
    @Column(nullable = false)
    private String senhaHash;
    @Enumerated(EnumType.STRING)
    private SituacaoUsuario situacao; // CONVIDADO, ATIVO, INATIVO
    private boolean emailVerificado;
    private LocalDateTime criadoEm;
    private LocalDateTime ultimoLoginEm;

    public Usuario(Long idInstituicao, String nome, String email, String senhaHash) {
        this.idInstituicao = idInstituicao;
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        situacao = SituacaoUsuario.CONVIDADO;
        emailVerificado = false;
        criadoEm = LocalDateTime.now();
        ultimoLoginEm = null;
    }
}