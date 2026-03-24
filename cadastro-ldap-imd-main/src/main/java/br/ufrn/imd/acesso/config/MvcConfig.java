package br.ufrn.imd.acesso.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;

/**
 * 
 * @author Augusto
 *
 */
@Configuration
public class MvcConfig implements WebMvcConfigurer{

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("index");
        registry.addViewController("/cadastro-finalizado").setViewName("public/cadastro/cadastro-finalizado");        
        registry.addViewController("/admin/index").setViewName("/admin/index");
        registry.addViewController("/form-esqueceu-senha").setViewName("public/senha/form-esqueceu-senha");
        registry.addViewController("/form-reportar-problema").setViewName("public/problema/form-reportar-problema");
    }   
}
