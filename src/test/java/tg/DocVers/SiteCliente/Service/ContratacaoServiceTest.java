package tg.DocVers.SiteCliente.Service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import tg.DocVers.SiteCliente.DTO.ContratacaoDTO;
import tg.DocVers.SiteCliente.DTO.ContratacaoRespostaDTO;
import tg.DocVers.SiteCliente.Entity.*;
import tg.DocVers.SiteCliente.Exception.*;
import tg.DocVers.SiteCliente.Repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContratacaoServiceTest {
    @Mock
    private PlanoRepository planoRepository;
    @Mock
    private EnderecoRepository enderecoRepository;
    @Mock
    private InstituicaoRepository instituicaoRepository;
    @Mock
    private ContratoRepository contratoRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private ContratacaoService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "contratacaoLiberada", true);
    }

    private Plano plano() {
        Plano p = new Plano();
        p.setId(7L);
        p.setCodigo("ESSENCIAL");
        p.setPrecoMensal(new BigDecimal("100.00"));
        p.setPrecoAnual(new BigDecimal("1000.00"));
        p.setPrecoPoloAdicional(new BigDecimal("50.00"));
        p.setPolosIncluidos(2);
        p.setArmazenamentoGb(10);
        p.setChamadasApiMes(1000);
        return p;
    }

    private ContratacaoDTO dto(String senha, CicloCobranca ciclo) {
        return new ContratacaoDTO("essencial", ciclo,
                new ContratacaoDTO.InstituicaoDados("12.345.678/0001-90", "Razao", "Fantasia", "a@b.com", "1199999"),
                new ContratacaoDTO.EnderecoDados("01001000", "Rua", "10", null, "Centro", "São Paulo", "sp"),
                new ContratacaoDTO.UsuarioDados("Maria", "  Maria@Ex.com ", null, senha));
    }

    private void prepararSucesso() {
        when(planoRepository.findByCodigoAndAtivoTrue("ESSENCIAL")).thenReturn(Optional.of(plano()));
        when(instituicaoRepository.existsByCnpj("12345678000190")).thenReturn(false);
        when(usuarioRepository.existsByEmail("maria@ex.com")).thenReturn(false);
        when(enderecoRepository.save(any(Endereco.class))).thenAnswer(i -> { Endereco e = i.getArgument(0); e.setId(3L); return e; });
        when(instituicaoRepository.save(any(Instituicao.class))).thenAnswer(i -> { Instituicao x = i.getArgument(0); x.setId(1L); return x; });
        when(contratoRepository.save(any(Contrato.class))).thenAnswer(i -> i.getArgument(0));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(i -> { Usuario u = i.getArgument(0); u.setId(9L); return u; });
        when(passwordEncoder.encode(any())).thenAnswer(i -> "hash(" + i.getArgument(0) + ")");
    }

    @Test
    void contratar_criaMatrizContratoAtivoEUsuario() {
        prepararSucesso();

        ContratacaoRespostaDTO r = service.contratar(dto("senha1234", CicloCobranca.TRIMESTRAL));

        assertEquals(1L, r.idInstituicao());
        assertEquals(9L, r.idUsuario());
        assertEquals(LocalDate.now().plusMonths(3), r.dataFim());
        assertEquals(15, r.clientId().length());
        assertEquals(35, r.clientSecret().length());

        ArgumentCaptor<Instituicao> inst = ArgumentCaptor.forClass(Instituicao.class);
        verify(instituicaoRepository).save(inst.capture());
        assertEquals(0L, inst.getValue().getIdMatriz());
        assertEquals(SituacaoEmpresa.ATIVA, inst.getValue().getSituacao());
        assertEquals("12345678000190", inst.getValue().getCnpj());
        assertEquals("hash(" + r.clientSecret() + ")", inst.getValue().getClientSecret()); // nunca em texto puro

        ArgumentCaptor<Contrato> contrato = ArgumentCaptor.forClass(Contrato.class);
        verify(contratoRepository).save(contrato.capture());
        assertEquals(StatusContrato.ATIVO, contrato.getValue().getStatus());
        assertEquals(1L, contrato.getValue().getIdInstituicao());
        assertEquals(new BigDecimal("300.00"), contrato.getValue().getValorBase());
        assertEquals(2, contrato.getValue().getLimitePolos());
        assertEquals(0, contrato.getValue().getPolosAdicionais());
        assertEquals(10, contrato.getValue().getLimiteArmazenamentoGb());
        assertEquals(LocalDate.now(), contrato.getValue().getDataInicio());
        assertEquals(LocalDate.now().plusMonths(3), contrato.getValue().getDataFim());
        assertNotNull(contrato.getValue().getCriadoEm());

        ArgumentCaptor<Usuario> usuario = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuario.capture());
        assertEquals("maria@ex.com", usuario.getValue().getEmail());
        assertEquals(SituacaoUsuario.ATIVO, usuario.getValue().getSituacao());
        assertEquals("hash(senha1234)", usuario.getValue().getSenhaHash());
    }

    @Test
    void contratar_cicloAnualUsaPrecoAnual() {
        prepararSucesso();

        service.contratar(dto("senha1234", CicloCobranca.ANUAL));

        ArgumentCaptor<Contrato> contrato = ArgumentCaptor.forClass(Contrato.class);
        verify(contratoRepository).save(contrato.capture());
        assertEquals(new BigDecimal("1000.00"), contrato.getValue().getValorBase());
        assertEquals(LocalDate.now().plusMonths(12), contrato.getValue().getDataFim());
    }

    @Test
    void contratar_recusaQuandoNaoLiberada() {
        ReflectionTestUtils.setField(service, "contratacaoLiberada", false);

        assertThrows(AcessoProibidoException.class, () -> service.contratar(dto("senha1234", CicloCobranca.MENSAL)));
        verifyNoInteractions(instituicaoRepository, usuarioRepository);
    }

    @Test
    void contratar_recusaSenhaFraca() {
        assertThrows(DadosInvalidosException.class, () -> service.contratar(dto("curta1", CicloCobranca.MENSAL)));
        assertThrows(DadosInvalidosException.class, () -> service.contratar(dto("somenteletras", CicloCobranca.MENSAL)));
        verify(instituicaoRepository, never()).save(any());
    }

    @Test
    void contratar_recusaCnpjInvalido() {
        ContratacaoDTO base = dto("senha1234", CicloCobranca.MENSAL);
        ContratacaoDTO ruim = new ContratacaoDTO(base.plano(), base.ciclo(),
                new ContratacaoDTO.InstituicaoDados("123", "R", "F", "a@b.com", null), base.endereco(), base.usuario());

        assertThrows(DadosInvalidosException.class, () -> service.contratar(ruim));
    }

    @Test
    void contratar_planoInexistente() {
        when(planoRepository.findByCodigoAndAtivoTrue("ESSENCIAL")).thenReturn(Optional.empty());

        assertThrows(RegistroInexistenteException.class, () -> service.contratar(dto("senha1234", CicloCobranca.MENSAL)));
    }

    @Test
    void contratar_cnpjDuplicado() {
        when(planoRepository.findByCodigoAndAtivoTrue("ESSENCIAL")).thenReturn(Optional.of(plano()));
        when(instituicaoRepository.existsByCnpj("12345678000190")).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.contratar(dto("senha1234", CicloCobranca.MENSAL)));
        verify(enderecoRepository, never()).save(any());
    }

    @Test
    void contratar_emailDuplicado() {
        when(planoRepository.findByCodigoAndAtivoTrue("ESSENCIAL")).thenReturn(Optional.of(plano()));
        when(instituicaoRepository.existsByCnpj(any())).thenReturn(false);
        when(usuarioRepository.existsByEmail("maria@ex.com")).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service.contratar(dto("senha1234", CicloCobranca.MENSAL)));
        verify(enderecoRepository, never()).save(any());
    }
}