package tg.DocVers.SiteCliente.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tg.DocVers.SiteCliente.DTO.MeDTO;
import tg.DocVers.SiteCliente.Entity.*;
import tg.DocVers.SiteCliente.Exception.RegistroInexistenteException;
import tg.DocVers.SiteCliente.Exception.SolicitacaoNegadaException;
import tg.DocVers.SiteCliente.Repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static tg.DocVers.SiteCliente.Security.TokenUtil.gerarTokenSessao;
import static tg.DocVers.SiteCliente.Security.TokenUtil.sha256Hex;

@Service
public class AuthService {
    public static final String COOKIE = "docvers_session";

    // Ser utilizado quando o e-mail não existe, para o tempo de resposta
    private static final String HASH_FALSO = "$2b$10$q9SFWuLsc7HNHed.ptgGVu007cPrl.1LFNLZyRSL7sMJcJyWryXzC";

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private InstituicaoRepository instituicaoRepository;
    @Autowired
    private ContratoRepository contratoRepository;
    @Autowired
    private SessaoUsuarioRepository sessaoRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.session.horas:8}")
    private long horasSessao;

    public record SessaoCriada(String token, Long idUsuario, long segundos) {}

    @Transactional
    public SessaoCriada login(String emailInformado, String senha) {
        String email = emailInformado.trim().toLowerCase();
        Optional<Usuario> optional = usuarioRepository.findByEmail(email);

        boolean senhaConfere = passwordEncoder.matches(senha, optional.map(Usuario::getSenhaHash).orElse(HASH_FALSO));
        if (optional.isEmpty() || !senhaConfere) throw new SolicitacaoNegadaException("E-mail ou senha incorretos.");

        Usuario usuario = optional.get();
        if (usuario.getSituacao() != SituacaoUsuario.ATIVO) throw new SolicitacaoNegadaException("Usuário sem acesso ativo.");

        Instituicao instituicao = instituicaoRepository.findById(usuario.getIdInstituicao())
                .orElseThrow(() -> new SolicitacaoNegadaException("Instituição do usuário não encontrada."));
        if (instituicao.getSituacao() != SituacaoEmpresa.ATIVA) throw new SolicitacaoNegadaException("Instituição sem acesso ativo.");

        LocalDateTime agora = LocalDateTime.now();
        sessaoRepository.deleteByExpiraEmBefore(agora); // limpeza simples das sessões vencidas

        String token = gerarTokenSessao();
        sessaoRepository.save(new SessaoUsuario(sha256Hex(token), usuario.getId(), usuario.getIdInstituicao(), agora, agora.plusHours(horasSessao)));

        usuario.setUltimoLoginEm(agora);
        usuarioRepository.save(usuario);

        return new SessaoCriada(token, usuario.getId(), horasSessao * 3600);
    }

    @Transactional
    public void logout(String token) {
        if (token == null || token.isBlank()) return;
        sessaoRepository.deleteByTokenHash(sha256Hex(token));
    }

    // Sessão válida (existe e não expirou) ou vazio
    public Optional<SessaoUsuario> validar(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        return sessaoRepository.findByTokenHash(sha256Hex(token))
                .filter(sessao -> sessao.getExpiraEm().isAfter(LocalDateTime.now()));
    }

    public MeDTO me(Long idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RegistroInexistenteException("Usuário não encontrado."));
        Instituicao instituicao = instituicaoRepository.findById(usuario.getIdInstituicao())
                .orElseThrow(() -> new RegistroInexistenteException("Instituição não encontrada."));

        boolean matriz = instituicao.getIdMatriz() == null || instituicao.getIdMatriz() == 0L;
        Long idMatriz = matriz ? instituicao.getId() : instituicao.getIdMatriz();

        MeDTO.ContratoInfo contratoInfo = contratoRepository.findFirstByIdInstituicaoOrderByIdDesc(idMatriz)
                .map(contrato -> new MeDTO.ContratoInfo(contrato.getStatus(), contrato.getDataFim(), vigente(contrato)))
                .orElse(null);

        return new MeDTO(
                new MeDTO.UsuarioInfo(usuario.getId(), usuario.getNome(), usuario.getEmail()),
                new MeDTO.InstituicaoInfo(instituicao.getId(), matriz ? "MATRIZ" : "POLO",
                        instituicao.getNomeFantasia(), instituicao.getRazaoSocial(), instituicao.getCnpj()),
                contratoInfo);
    }

    // Mesma regra da API 1: ATIVO, ou CANCELADO até a data de fim
    private boolean vigente(Contrato contrato) {
        boolean statusComAcesso = contrato.getStatus() == StatusContrato.ATIVO || contrato.getStatus() == StatusContrato.CANCELADO;
        if (!statusComAcesso) return false;
        if (contrato.getDataFim() == null) return contrato.getStatus() == StatusContrato.ATIVO;
        return !contrato.getDataFim().isBefore(LocalDate.now());
    }
}