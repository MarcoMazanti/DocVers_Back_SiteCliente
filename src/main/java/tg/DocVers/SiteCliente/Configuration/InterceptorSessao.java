package tg.DocVers.SiteCliente.Configuration;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import tg.DocVers.SiteCliente.Entity.SessaoUsuario;
import tg.DocVers.SiteCliente.Service.AuthService;

import java.util.Optional;

// Exige sessão válida e injeta idUsuario e idInstituicao no request
// O idInstituicao SEMPRE vem da sessão, nunca de header/parâmetro enviado pelo navegador
@Component
public class InterceptorSessao implements HandlerInterceptor {
    @Autowired
    private AuthService authService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        Optional<SessaoUsuario> sessao = authService.validar(lerCookie(request));
        if (sessao.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write("{\"status\":401,\"success\":false,\"message\":\"Sessão inválida ou expirada.\"}");
            return false;
        }

        request.setAttribute("idUsuario", sessao.get().getIdUsuario());
        request.setAttribute("idInstituicao", sessao.get().getIdInstituicao());
        return true;
    }

    private String lerCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if (AuthService.COOKIE.equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }
}