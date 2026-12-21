package tg.DocVers.SiteCliente.Configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private InterceptorSessao interceptorSessao;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptorSessao)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/planos",
                        "/api/contratacao",
                        "/api/auth/login",
                        "/api/auth/logout"
                );
    }
}