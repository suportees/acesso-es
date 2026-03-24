/*
 * Universidade Federal do Rio Grande do Norte
 * Instituto Metrópole Digital
 * Diretoria de Tecnologia da Informação
 *
 * acesso
 * TemplateResolverConfig
 * @since 04/10/2022
 */
package br.ufrn.imd.acesso.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

/**
 * This scenario is all too common, especially when dealing with Thymeleaf templates [1, 2]. Thymeleaf configures path
 * suffixes and prefixes and appends and prepends them to the template name provided by the developer (in an effort to
 * increase readability and reduce boilerplate code). The prefix is usually templates/ whereas the suffix is usually .html.
 * Should the developer forget to not start their template name with a slash and instead return a template name of /index,
 * then the final template name after the prefix and suffix are applied would be: templates//index.html. Notice the double
 * slashes in the path.
 * This URI is requesting index.html file under the templates folder, which itself is under the resources folder in a typical
 * Spring MVC application. When the code is execute from an IDE, normally the IDE does not package the project as a Jar file
 * before running it and so the error goes unnoticed as the results come back expected. Meanwhile the jar packaged
 * application executing elsewhere fails on the same piece of code.
 *
 * @author Jadson Santos - jadson.santos@ufrn.br
 */
@Configuration
public class TemplateResolverConfig {

    @Bean
    public ClassLoaderTemplateResolver templateResolver() {
        ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
        templateResolver.setSuffix(".html");
        templateResolver.setPrefix("templates");
        templateResolver.setCheckExistence(true);
        return templateResolver;
    }
}

