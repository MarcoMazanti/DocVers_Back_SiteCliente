package tg.DocVers.SiteCliente.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tg.DocVers.SiteCliente.DTO.ContratacaoDTO;
import tg.DocVers.SiteCliente.DTO.ContratacaoRespostaDTO;
import tg.DocVers.SiteCliente.Entity.*;
import tg.DocVers.SiteCliente.Exception.AcessoProibidoException;
import tg.DocVers.SiteCliente.Exception.ConflitoException;
import tg.DocVers.SiteCliente.Exception.DadosInvalidosException;
import tg.DocVers.SiteCliente.Exception.RegistroInexistenteException;
import tg.DocVers.SiteCliente.Repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static tg.DocVers.SiteCliente.Security.TokenUtil.gerarCredencial;

@Service
public class ContratacaoService {
    @Autowired
    private PlanoRepository planoRepository;
    @Autowired
    private EnderecoRepository enderecoRepository;
    @Autowired
    private InstituicaoRepository instituicaoRepository;
    @Autowired
    private ContratoRepository contratoRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    // Primeira versão: SEM pagamento. Só com a flag ligada o contrato já nasce ATIVO.
    @Value("${app.contratacao.liberada:false}")
    private boolean contratacaoLiberada;

    // Cria, em uma única transação: endereço, instituição MATRIZ, contrato ATIVO e o primeiro usuário.
    @Transactional
    public ContratacaoRespostaDTO contratar(ContratacaoDTO dto) {
        if (!contratacaoLiberada) throw new AcessoProibidoException("A contratação online ainda não está liberada.");

        String cnpj = dto.instituicao().cnpj().replaceAll("[^0-9]", "");
        if (cnpj.length() != 14) throw new DadosInvalidosException("O CNPJ deve ter 14 dígitos.");

        String email = dto.usuario().email().trim().toLowerCase();
        validarSenha(dto.usuario().senha());

        Plano plano = planoRepository.findByCodigoAndAtivoTrue(dto.plano().trim().toUpperCase())
                .orElseThrow(() -> new RegistroInexistenteException("Plano não encontrado."));

        if (instituicaoRepository.existsByCnpj(cnpj)) throw new ConflitoException("Já existe uma instituição com este CNPJ.");
        if (usuarioRepository.existsByEmail(email)) throw new ConflitoException("Já existe um usuário com este e-mail.");

        var e = dto.endereco();
        Endereco endereco = enderecoRepository.save(new Endereco(
                e.cep().trim(), e.logradouro().trim(), e.numero().trim(), e.complemento(),
                e.bairro().trim(), e.cidade().trim(), e.uf().trim().toUpperCase()));

        String clientId = gerarCredencial(15);
        String clientSecret = gerarCredencial(35);

        var i = dto.instituicao();
        Instituicao instituicao = new Instituicao();
        instituicao.setIdMatriz(0L); // matriz sempre 0
        instituicao.setIdEndereco(endereco.getId());
        instituicao.setCnpj(cnpj);
        instituicao.setEmailInstitucional(i.emailInstitucional().trim());
        instituicao.setTelefone(i.telefone());
        instituicao.setNomeFantasia(i.nomeFantasia().trim());
        instituicao.setRazaoSocial(i.razaoSocial().trim());
        instituicao.setClientId(clientId);
        instituicao.setClientSecret(passwordEncoder.encode(clientSecret));
        instituicao.setSituacao(SituacaoEmpresa.ATIVA);
        instituicao = instituicaoRepository.save(instituicao);

        int meses = meses(dto.ciclo());
        LocalDate hoje = LocalDate.now();
        Contrato contrato = new Contrato(
                UUID.randomUUID(),
                instituicao.getId(),
                plano.getId(),
                dto.ciclo(),
                valorBase(plano, dto.ciclo(), meses),
                plano.getPrecoPoloAdicional(),
                plano.getPolosIncluidos(), // limitePolos
                plano.getArmazenamentoGb(),
                plano.getChamadasApiMes());
        contrato.ativar(hoje, hoje.plusMonths(meses)); // status ATIVO + dataInicio + dataFim
        contrato = contratoRepository.save(contrato);

        var u = dto.usuario();
        Usuario usuario = new Usuario(instituicao.getId(), u.nome().trim(), email, passwordEncoder.encode(u.senha()));
        usuario.setTelefone(u.telefone());
        usuario.setSituacao(SituacaoUsuario.ATIVO); // ainda sem confirmação de e-mail
        usuario = usuarioRepository.save(usuario);

        return new ContratacaoRespostaDTO(instituicao.getId(), usuario.getId(), contrato.getCodigoPublico(),
                plano.getCodigo(), contrato.getDataFim(), clientId, clientSecret);
    }

    private void validarSenha(String senha) {
        if (senha.length() < 8) throw new DadosInvalidosException("A senha deve ter ao menos 8 caracteres.");
        if (senha.length() > 72) throw new DadosInvalidosException("A senha deve ter no máximo 72 caracteres."); // limite do BCrypt
        boolean letra = senha.chars().anyMatch(Character::isLetter);
        boolean numero = senha.chars().anyMatch(Character::isDigit);
        if (!letra || !numero) throw new DadosInvalidosException("A senha deve ter letras e números.");
    }

    static int meses(CicloCobranca ciclo) {
        return switch (ciclo) {
            case MENSAL -> 1;
            case BIMESTRAL -> 2;
            case TRIMESTRAL -> 3;
            case SEMESTRAL -> 6;
            case ANUAL -> 12;
        };
    }

    // Anual usa o preço anual; os demais, preço mensal x meses do ciclo
    static BigDecimal valorBase(Plano plano, CicloCobranca ciclo, int meses) {
        if (ciclo == CicloCobranca.ANUAL) return plano.getPrecoAnual();
        return plano.getPrecoMensal().multiply(BigDecimal.valueOf(meses));
    }
}