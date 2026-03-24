package br.ufrn.imd.acesso.model;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DadosRedefinirSenhaTest {
	@Test
	@DisplayName("Teste com data de hoje: espera-se que o resultado seja false")
	void expirouDataHojeTest() {
		DadosRedefinirSenha drs = new DadosRedefinirSenha();
		drs.setDataCriacao(new Date());
		Assertions.assertFalse(drs.expirou());
	}
	
	@Test
	@DisplayName("Teste com data de criação futura: espera-se que o resultado seja false")
	void expirouDataFuturaTest() {
		DadosRedefinirSenha drs = new DadosRedefinirSenha();
		LocalDate localDate = LocalDate.ofInstant(new Date().toInstant(), ZoneId.systemDefault());
		localDate = localDate.withYear(localDate.getYear() + 1);
		Date dataCriacao = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
		drs.setDataCriacao(dataCriacao);
		Assertions.assertFalse(drs.expirou());
	}
	
	@Test
	@DisplayName("Teste com data de criação passada(ano passado): espera-se que o resultado seja true")
	void expirouDataPassadaTest() {
		DadosRedefinirSenha drs = new DadosRedefinirSenha();
		LocalDate localDate = LocalDate.ofInstant(new Date().toInstant(), ZoneId.systemDefault());
		localDate = localDate.withYear(localDate.getYear() - 1);
		Date dataCriacao = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
		drs.setDataCriacao(dataCriacao);
		Assertions.assertTrue(drs.expirou());
	}
	
	@Test
	@DisplayName("Teste com data de criação passada(ontem): espera-se que o resultado seja true")
	void expirouDataOntemTest() {
		DadosRedefinirSenha drs = new DadosRedefinirSenha();
		LocalDate localDate = LocalDate.ofInstant(new Date().toInstant(), ZoneId.systemDefault());
		localDate = localDate.plusDays(-1);
		Date dataCriacao = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
		drs.setDataCriacao(dataCriacao);
		Assertions.assertTrue(drs.expirou());
	}
}
