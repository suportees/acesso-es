package br.ufrn.imd.acesso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@PropertySource("classpath:global.properties")
@SpringBootApplication(scanBasePackages= "br.ufrn.imd")
@EntityScan({"br.ufrn.imd.imdevframe.model", "br.ufrn.imd.imdevframe.service", "br.ufrn.imd.acesso.model", "br.ufrn.imd.acesso.service"})
@EnableJpaRepositories({"br.ufrn.imd.imdevframe.repository", "br.ufrn.imd.acesso.repository"} ) 
public class AcessoApplication extends SpringBootServletInitializer{

	public static void main(String[] args) {
		SpringApplication.run(AcessoApplication.class, args);
	}

}

