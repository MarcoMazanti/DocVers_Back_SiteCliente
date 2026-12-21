package tg.DocVers.SiteCliente.Controller.Adice;

import jakarta.annotation.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import tg.DocVers.SiteCliente.DTO.External.ErrorResponse;
import tg.DocVers.SiteCliente.DTO.External.ReturnModel;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.List;

@ControllerAdvice
public class ModelResponseAdivice implements ResponseBodyAdvice<Object> {
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public @Nullable Object beforeBodyWrite(@Nullable Object body,
                                            MethodParameter returnType,
                                            MediaType selectedContentType,
                                            Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                            ServerHttpRequest request, ServerHttpResponse response) {
        if (body == null) return null;
        if (body instanceof ReturnModel) return body;
        // Proxy da API 1 (já vem com o envelope dela) e downloads: passam crus
        if (body instanceof byte[] || body instanceof Resource) return body;

        ReturnModel returnModel;
        if (body instanceof ErrorResponse errorResponse) {
            returnModel = new ReturnModel(errorResponse.status(), request.getURI().getPath(), false, null, null, errorResponse);
        } else if (body instanceof List<?> lista) {
            returnModel = new ReturnModel(200, request.getURI().getPath(), true, lista.size(), lista, null);
        } else {
            returnModel = new ReturnModel(200, request.getURI().getPath(), true, 1, Collections.singletonList(body), null);
        }

        if (StringHttpMessageConverter.class.isAssignableFrom(selectedConverterType)) {
            try {
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                return mapper.writeValueAsString(returnModel);
            } catch (Exception e) {
                throw new RuntimeException("Erro ao serializar ReturnModel para JSON", e);
            }
        }
        return returnModel;
    }
}