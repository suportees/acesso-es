package br.ufrn.imd.acesso.resources;

public class GetPessoaJson {
	public static final String PESSOA = 
			 "{\"id-institucional\":2022,"
			+ "\"id-servidor\":5756780,"
			+ "\"siape\":1001,"
			+ "\"cargo\":\"TECNICO DE TI\","
			+ "\"id-unidade\":6069,"
			+ "\"login\":\"login1\","
			+ "\"nome\":\"Servidor Teste\","
			+ "\"cpf-cnpj\":1,"
			+ "\"cpf\":1,"
			+ "\"data-nascimento\":805345200000,"
			+ "\"ativo\":true,"
			+ "\"email\":\"desenv@si.ufrn.br\"}";
		
	public static final String PESSOA_DATANASC_INVALIDA = 
			 "{\"id-institucional\":2022,"
			+ "\"id-servidor\":5756780,"
			+ "\"siape\":1001,"
			+ "\"cargo\":\"TECNICO DE TI\","
			+ "\"id-unidade\":6069,"
			+ "\"login\":\"login1\","
			+ "\"nome\":\"Servidor Teste\","
			+ "\"cpf-cnpj\":1,"
			+ "\"cpf\":1,"
			+ "\"data-nascimento\":-631144800000,"
			+ "\"ativo\":true,"
			+ "\"email\":\"desenv@si.ufrn.br\"}";
	
	public static final String PESSOA_DATANASC_NULL= 
			 "{\"id-institucional\":2022,"
			+ "\"id-servidor\":5756780,"
			+ "\"siape\":1001,"
			+ "\"cargo\":\"TECNICO DE TI\","
			+ "\"id-unidade\":6069,"
			+ "\"login\":\"login1\","
			+ "\"nome\":\"Servidor Teste\","
			+ "\"cpf-cnpj\":1,"
			+ "\"cpf\":1,"
			+ "\"data-nascimento\":null,"
			+ "\"ativo\":true,"
			+ "\"email\":\"desenv@si.ufrn.br\"}";
}
