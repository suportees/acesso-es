package br.ufrn.imd.acesso.config;

import br.ufrn.imd.acesso.commom.RequestInfo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.annotation.RequestScope;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * For security reasons and to promote a more explicit data flow, these objects are no longer available
 * directly in templates by default.
 *
 * The recommended solution, as stated in the error message and Thymeleaf documentation, is to manually add
 * the specific pieces of information you need from these objects to your model (context variables)
 * in your controller.
 *
 * Use a WebMvcConfigurer to expose it as a RequestContext variable, which is always available.
 */
@Configuration
public class ThymeleafRequestContextConfig implements WebMvcConfigurer {

    /**
     * To get the current uri before:   <p th:text="${#request.requestURI}"></p> now:  <p th:text="${@requestInfo.uri}"></p>
     *
     * @param request
     * @return
     */
    @Bean
    @RequestScope
    public RequestInfo requestInfo(HttpServletRequest request) {
        return new RequestInfo(request.getRequestURI());
    }

}
