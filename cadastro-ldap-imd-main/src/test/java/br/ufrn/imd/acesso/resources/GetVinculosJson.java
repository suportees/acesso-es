package br.ufrn.imd.acesso.resources;

public class GetVinculosJson {
	public static final String VINCULO_DISCENTE = 
		"{\"ativo\": true,"
		+ "\"id-institucional\": 1,"
		+ "\"id-lotacao\": 6069,"
		+ "\"lotacao\": \"INSTITUTO METROPOLE DIGITAL\","
		+ "\"situacao\": \"ATIVO\","
		+ "\"tipo-vinculo\": \"DISCENTE\""
		+ "}";
	public static final String VINCULO_DISCENTE_INATIVO = 
		"{\"ativo\": true,"
		+ "\"id-institucional\": 1,"
		+ "\"id-lotacao\": 6069,"
		+ "\"lotacao\": \"INSTITUTO METROPOLE DIGITAL\","
		+ "\"situacao\": \"CANCELADO\","
		+ "\"tipo-vinculo\": \"DISCENTE\""
		+ "}";
	
	public static final String VINCULO_SERVIDOR= 
		"{\"ativo\": true,"
		+ "\"id-institucional\": 2022,"
		+ "\"id-lotacao\": 6069,"
		+ "\"lotacao\": \"INSTITUTO METROPOLE DIGITAL\","
		+ "\"situacao\": \"Ativo Permanente\","
		+ "\"tipo-vinculo\": \"SERVIDOR\""
		+ "}";
	public static final String VINCULO_SERVIDOR_OUTRA_UNIDADE= 
		"{\"ativo\": true,"
		+ "\"id-institucional\": 2022,"
		+ "\"id-lotacao\": 111,"
		+ "\"lotacao\": \"INSTITUTO DO CÉREBRO\","
		+ "\"situacao\": \"Ativo Permanente\","
		+ "\"tipo-vinculo\": \"SERVIDOR\""
		+ "}";
	public static final String VINCULO_SERVIDOR_INATIVO = 
		"{\"ativo\": false,"
		+ "\"id-institucional\": 2022,"
		+ "\"id-lotacao\": 6069,"
		+ "\"lotacao\": \"INSTITUTO METROPOLE DIGITAL\","
		+ "\"situacao\": \"Ativo Permanente\","
		+ "\"tipo-vinculo\": \"SERVIDOR\""
		+ "}";
}
