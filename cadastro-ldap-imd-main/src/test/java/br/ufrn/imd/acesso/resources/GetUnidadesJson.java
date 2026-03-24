package br.ufrn.imd.acesso.resources;

public class GetUnidadesJson {
	public static final String HIERARQUIA_UNIDADE_IMD = 
		"{\"ativo\": true,"
		+ "\"hierarquia-organizacional\": \".605.6069.\","
		+ "}";
	
	public static final String HIERARQUIA_UNIDADE_APENAS_IMD = 
			"{\"ativo\": true,"
			+ "\"hierarquia-organizacional\": \".6069.\","
			+ "}";
	
	public static final String HIERARQUIA_UNIDADE_CCET = 
		"{\"ativo\": true,"
		+ "\"hierarquia-organizacional\": \".605.123.439.2.\","
		+ "}";
	public static final String HIERARQUIA_UNIDADE_DIMAP= 
		"{\"ativo\": true,"
		+ "\"hierarquia-organizacional\": \".125.1.\","
		+ "}";
	public static final String HIERARQUIA_SEM_VINCULO= 
		"{\"ativo\": true,"
		+ "\"hierarquia-organizacional\": \".1.2.3.4.\","
		+ "}";
}
