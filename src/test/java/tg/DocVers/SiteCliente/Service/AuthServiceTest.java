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
import tg.DocVers.SiteCliente.DTO.MeDTO;
import tg.DocVers.SiteCliente.Entity.*;
import tg.DocVers.SiteCliente.Exception.SolicitacaoNegadaException;
import tg.DocVers.SiteCliente.Repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static tg.DocVers.SiteCliente.Security.TokenUtil.sha256Hex;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private InstituicaoRepository instituicaoRepository;
    @Mock private ContratoRepository contratoRepository;
    @Mock private SessaoUsuarioRepository sessaoRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private AuthService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "horasSessao", 8L);
    }

    private Usuario usuario(SituacaoUsuario situacao) {
        Usuario u = new Usuario(1L, "Maria", "maria@ex.com", "hash");
        u.setId(5L);
        u.setSituacao(situacao);
        return u;
    }

    private Instituicao instituicao(Long idMatriz, SituacaoEmpresa situacao) {
        Instituicao i = new Instituicao();
        i.setId(1L);
        i.setIdMatriz(idMatriz);
        i.setSituacao(situacao);
        i.setNomeFantasia("Fantasia");
        return i;
    }

    @Test
    void login_ok_salvaSomenteOHashDoToken() {
        when(usuarioRepository.findByEmail("maria@ex.com")).thenReturn(Optional.of(usuario(SituacaoUsuario.ATIVO)));
        when(passwordEncoder.matches("senha1234", "hash")).thenReturn(true);
        when(instituicaoRepository.findById(1L)).thenReturn(Optional.of(instituicao(0L, SituacaoEmpresa.ATIVA)));

        AuthService.SessaoCriada sessao = service.login("  Maria@Ex.com ", "senha1234");

        assertEquals(5L, sessao.idUsuario());
        assertEquals(8 * 3600, sessao.segundos());

        ArgumentCaptor<SessaoUsuario> salva = ArgumentCaptor.forClass(SessaoUsuario.class);
        verify(sessaoRepository).save(salva.capture());
        assertEquals(sha256Hex(sessao.token()), salva.getValue().getTokenHash());
        assertNotEquals(sessao.token(), salva.getValue().getTokenHash());
        assertEquals(1L, salva.getValue().getIdInstituicao());
        verify(sessaoRepository).deleteByExpiraEmBefore(any(LocalDateTime.class));
    }

    @Test
    void login_senhaErrada() {
        when(usuarioRepository.findByEmail("maria@ex.com")).thenReturn(Optional.of(usuario(SituacaoUsuario.ATIVO)));
        when(passwordEncoder.matches("errada123", "hash")).thenReturn(false);

        assertThrows(SolicitacaoNegadaException.class, () -> service.login("maria@ex.com", "errada123"));
        verify(sessaoRepository, never()).save(any());
    }

    @Test
    void login_emailInexistente_aindaCompara_eNegaComAMesmaMensagem() {
        when(usuarioRepository.findByEmail("x@ex.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        SolicitacaoNegadaException e = assertThrows(SolicitacaoNegadaException.class, () -> service.login("x@ex.com", "senha1234"));
        assertEquals("E-mail ou senha incorretos.", e.getMessage());
        verify(passwordEncoder).matches(anyString(), anyString());
    }

    @Test
    void login_usuarioInativo() {
        when(usuarioRepository.findByEmail("maria@ex.com")).thenReturn(Optional.of(usuario(SituacaoUsuario.INATIVO)));
        when(passwordEncoder.matches("senha1234", "hash")).thenReturn(true);

        assertThrows(SolicitacaoNegadaException.class, () -> service.login("maria@ex.com", "senha1234"));
    }

    @Test
    void login_instituicaoBloqueada() {
        when(usuarioRepository.findByEmail("maria@ex.com")).thenReturn(Optional.of(usuario(SituacaoUsuario.ATIVO)));
        when(passwordEncoder.matches("senha1234", "hash")).thenReturn(true);
        when(instituicaoRepository.findById(1L)).thenReturn(Optional.of(instituicao(0L, SituacaoEmpresa.BLOQUEADA)));

        assertThrows(SolicitacaoNegadaException.class, () -> service.login("maria@ex.com", "senha1234"));
    }

    @Test
    void validar_aceitaSessaoVigenteERecusaExpirada() {
        SessaoUsuario vigente = new SessaoUsuario("h1", 5L, 1L, LocalDateTime.now(), LocalDateTime.now().plusHours(1));
        SessaoUsuario expirada = new SessaoUsuario("h2", 5L, 1L, LocalDateTime.now().minusHours(9), LocalDateTime.now().minusHours(1));
        when(sessaoRepository.findByTokenHash(sha256Hex("tok-ok"))).thenReturn(Optional.of(vigente));
        when(sessaoRepository.findByTokenHash(sha256Hex("tok-velho"))).thenReturn(Optional.of(expirada));

        assertTrue(service.validar("tok-ok").isPresent());
        assertTrue(service.validar("tok-velho").isEmpty());
        assertTrue(service.validar(null).isEmpty());
        assertTrue(service.validar(" ").isEmpty());
    }

    @Test
    void logout_removePeloHash_eIgnoraTokenVazio() {
        service.logout("tok");
        service.logout(null);

        verify(sessaoRepository).deleteByTokenHash(sha256Hex("tok"));
        verifyNoMoreInteractions(sessaoRepository);
    }

    @Test
    void me_matrizComContratoVigente() {
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(usuario(SituacaoUsuario.ATIVO)));
        when(instituicaoRepository.findById(1L)).thenReturn(Optional.of(instituicao(0L, SituacaoEmpresa.ATIVA)));
        Contrato contrato = new Contrato();
        contrato.setStatus(StatusContrato.ATIVO);
        contrato.setDataFim(LocalDate.now().plusDays(10));
        when(contratoRepository.findFirstByIdInstituicaoOrderByIdDesc(1L)).thenReturn(Optional.of(contrato));

        MeDTO me = service.me(5L);

        assertEquals("MATRIZ", me.instituicao().tipo());
        assertTrue(me.contrato().vigente());
    }

    @Test
    void me_poloBuscaContratoDaMatriz_eContratoVencidoNaoEhVigente() {
        Usuario u = usuario(SituacaoUsuario.ATIVO);
        u.setIdInstituicao(2L);
        Instituicao polo = instituicao(1L, SituacaoEmpresa.ATIVA);
        polo.setId(2L);
        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(u));
        when(instituicaoRepository.findById(2L)).thenReturn(Optional.of(polo));
        Contrato contrato = new Contrato();
        contrato.setStatus(StatusContrato.ATIVO);
        contrato.setDataFim(LocalDate.now().minusDays(1));
        when(contratoRepository.findFirstByIdInstituicaoOrderByIdDesc(1L)).thenReturn(Optional.of(contrato));

        MeDTO me = service.me(5L);

        assertEquals("POLO", me.instituicao().tipo());
        assertFalse(me.contrato().vigente());
    }
}