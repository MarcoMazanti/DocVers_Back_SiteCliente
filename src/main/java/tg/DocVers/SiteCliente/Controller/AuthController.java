package tg.DocVers.SiteCliente.Controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tg.DocVers.SiteCliente.DTO.LoginDTO;
import tg.DocVers.SiteCliente.DTO.MeDTO;
import tg.DocVers.SiteCliente.Service.AuthService;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private AuthService authService;

    @Value("${app.cookie.secure:false}")
    private boolean cookieSecure;

    @PostMapping("/login")
    public ResponseEntity<MeDTO> login(@Valid @RequestBody LoginDTO dto) {
        AuthService.SessaoCriada sessao = authService.login(dto.email(), dto.senha());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(sessao.token(), Duration.ofSeconds(sessao.segundos())).toString())
                .body(authService.me(sessao.idUsuario()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue(name = AuthService.COOKIE, required = false) String token) {
        authService.logout(token);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO).toString())
                .build();
    }

    @GetMapping("/me")
    public ResponseEntity<MeDTO> me(@RequestAttribute("idUsuario") Long idUsuario) {
        return ResponseEntity.ok(authService.me(idUsuario));
    }

    // O JavaScript do site não lê o token. SameSite=Lax: não é enviado em POST vindo de outro site.
    private ResponseCookie cookie(String valor, Duration duracao) {
        return ResponseCookie.from(AuthService.COOKIE, valor)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(duracao)
                .build();
    }
}