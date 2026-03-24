package br.ufrn.imd.acesso.commom;

/**
 * Strings dos códigos das mensagens emitidas na interface do sistema
 * @author Augusto
 *
 */ 
public class CodigoMensagem {
	private CodigoMensagem() {
		
	}
	public static final String CAMPO_INVALIDO = "campo_invalido";
	public static final String USUARIO_CADASTRADO_SUCESSO = "usuario_cadastrado_sucesso";
	public static final String MATRICULA_OU_EMAIL_INCORRETO = "matricula_ou_email_incorreto";
	public static final String CPF_DIFERENTE = "cpf_diferente";
	public static final String LOGIN_INCORRETO = "login_incorreto";
	public static final String USUARIO_NAO_ENCONTRADO = "usuario_nao_encontrado";
	public static final String USUARIO_JA_EXISTE = "usuario_ja_existe";
	public static final String USUARIO_JA_EXISTE_REFAZER_CADASTRO = "usuario_ja_existe_refazer_cadastro";
	public static final String USUARIO_DADOS_JA_EXISTE = "usuario_dados_ja_existe";
	public static final String ERRO_CADASTRO_USUARIO = "erro_cadastro_usuario";
	public static final String ERRO_VALIDACAO_EMAIL = "erro_validacao_email";
	public static final String SITUACAO_INVALIDA = "situacao_invalida";
	public static final String NAO_EH_ALUNO = "nao_eh_aluno";
	public static final String FORMATO_SENHA_INVALIDA = "formato_senha_invalida";
	public static final String NAO_POSSUI_VINCULO = "nao_possui_vinculo";
	public static final String NAO_POSSUI_MESMO_VINCULO = "nao_possui_mesmo_vinculo";
	public static final String NAO_POSSUI_VINCULO_SERVIDOR = "nao_possui_vinculo_servidor";
	
	public static final String SENHA_REPETIDA = "senha_repetida";
	public static final String SENHA_EXPIRADA = "senha_expirada";
	public static final String REDEFINIU_SENHA = "redefiniu_senha";
	public static final String EMAIL_REDEFINIR_SENHA = "email_redefinir_senha";
	public static final String EMAIL_NAO_CADASTRADO = "email_nao_cadastrado";
	public static final String EMAIL_ALTERADO = "email_alterado";
	public static final String EMAIL_REPETIDO = "email_repetido";
	public static final String CODIGO_EXPIRADO = "codigo_expirado";
	public static final String CODIGO_JA_UTILIZADO = "codigo_ja_utilizado";
	public static final String CODIGO_JA_ENVIADO= "codigo_ja_enviado";
	
	public static final String SOLICITACAO_ENVIADA = "solicitacao_enviada";
	public static final String ACEITOU_SOLICITACAO = "aceitou_solicitacao";	
	public static final String REJEITOU_SOLICITACAO = "rejeitou_solicitacao";
	public static final String SOLICITACAO_NAO_EXISTE = "solicitacao_nao_existe";
	public static final String SOLICITACAO_JA_EXISTE = "solicitacao_ja_existe";
	
	public static final String PROBLEMA_REPORTADO = "problema_reportado";
	public static final String CAPTCHA_INCORRETO = "captcha_incorreto";
	public static final String DADOS_CONFIGURACAO_ATUALIZADOS = "dados_configuracao_atualizados";	
	public static final String CAMPO_NAO_ENCONTRADO = "campo_nao_encontrado";
	public static final String CURSO_LIBERADO_SUCESSO = "curso_liberado_sucesso";
	public static final String CURSO_BLOQUEADO_SUCESSO = "curso_bloqueado_sucesso";
	public static final String CURSO_CAMINHO_ALTERADO = "curso_caminho_alterado";
	public static final String DATA_EXPIRACAO_INVALIDA = "data_expiracao_invalida";
	public static final String CAMINHO_INCONSISTENTE = "caminho_inconsistente";
	
	public static final String OU_INEXISTENTE = "ou_inexistente";
	public static final String OU_INEXISTENTE_BASE_EXISTENTE = "ou_inexistente_base_existente";
	
	public static final String ERRO_SESSAO = "erro_sessao";
	public static final String ERRO_OPERACAO = "erro_operacao";
	public static final String ERRO_ARQUIVO = "erro_arquivo";
	public static final String ERRO_ARQUIVO_TAMANHO_MAXIMO = "erro_arquivo_tamanho_maximo";
	public static final String ERRO_ARQUIVO_EXTENSAO_INVALIDA = "erro_arquivo_extensao_invalida";
	public static final String NAO_POSSUI_CURSO_IMD = "nao_possui_curso_imd";

	public static final String SOLICITACAO_USUARIO_CADASTRADO_SUCESSO ="solicitacao_usuario_admin_cadastrado_sucesso";
	public static final String SOLICITACAO_ADMIN_ENVIADA = "solicitacao_admin_enviada";
	public static final String ACEITOU_SOLICITACAO_ADMIN = "aceitou_solicitacao_admin";
	public static final String REJEITOU_SOLICITACAO_ADMIN = "rejeitou_solicitacao_admin";
	public static final String USUARIO_REMOVIDO = "usuario_removido";
	public static final String AVISO_ALTERAR_DATA = "aviso_alterar_data";
}
