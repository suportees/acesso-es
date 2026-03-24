package br.ufrn.imd.acesso.provider;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.repository.TipoVinculoRepository;
import br.ufrn.imd.acesso.services.DadosConfiguracaoService;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import javax.naming.Context;
import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.*;
import java.io.UnsupportedEncodingException;
import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;



@Component
public class LdapAPIClient {
	
	private static final String DC_IMD_DC_LOCAL = "dc=imd,dc=local";

	private static final String D_REGEX = "[^\\d]";

	private static final String UTF_16LE = "UTF-16LE";

	private static final String BASE_DN_IMD_LOCAL = "OU=IMD,DC=imd,DC=local";

	private static final String MEMBER = "member";

	private static final String COMPANY = "company";

	private static final String TITLE = "title";

	private static final String DEPARTMENT = "department";

	private static final String UNICODE_PWD = "unicodePwd";

	private static final String INSTANCE_TYPE = "instanceType";

	private static final String UID = "uid";

	private static final String SN = "sn";

	private static final String GIVEN_NAME = "givenName";

	private static final String TELEPHONE_NUMBER = "telephoneNumber";

	private static final String OBJECT_CATEGORY = "objectCategory";

	private static final String ACCOUNT_EXPIRES = "accountExpires";

	private static final String USER_ACCOUNT_CONTROL = "userAccountControl";

	private static final String S_AM_ACCOUNT_NAME = "sAMAccountName";

	private static final String DISTINGUISHED_NAME = "distinguishedName";

	private static final String INITIALS = "initials";

	private static final String CN = "cn";

	private static final String USER_PRINCIPAL_NAME = "userPrincipalName";

	private static final String PHYSICAL_DELIVERY_OFFICE_NAME = "physicalDeliveryOfficeName";

	private static final String DESCRIPTION = "description";

	private static final String MAIL = "mail";
	
	Logger logger = Logger.getLogger(LdapAPIClient.class.getName());

	
	@Autowired
	private DadosConfiguracaoService dadosConfiguracaoService;
	
	@Value("${servidorAD}") 
	private String servidorAD = "";
	
	private DirContext authContext  = null;
	
	@Value("${ldapUserAdmin}")
	private String ldapUserAdmin = "";
	
	@Value("${ldapPasswordAdmin}")
	private String ldapPasswordAdmin = "";
	
	@Autowired
	private TipoVinculoRepository tipoVinculoRepository;
	
	@Autowired
	private MessageSource messageSource;
	
	private static final int UF_PASSWD_NOTREQD = 0x0020;
	private static final int UF_INSTANCE_TYPE = 0x4;
	private static final int UF_NORMAL_ACCOUNT = 0x0200;


    /**Retorna o dn do usuarioAD*/
	private String getCaminhoDN(UsuarioAD usuarioAD, Curso cursoAD) {
		String dn = "";
		String caminho = null;
		caminho = obterCaminho(usuarioAD, cursoAD);
		String[] caminhoSplit = caminho.split("/");
		String ou = "";
		for(int i = 0; i < caminhoSplit.length; i++) {
			if(!caminhoSplit[i].isEmpty())
				ou="ou="+caminhoSplit[i]+"," + ou;
		}
		dn = "cn="+usuarioAD.getNome()+","+ou+DC_IMD_DC_LOCAL;
		return dn;
	}

	public String obterCaminho(UsuarioAD usuarioAD, Curso cursoAD) {
		String caminho = "";	
		if(usuarioAD.isServidor()) { 
			if(usuarioAD.getSetor() != null) {
				caminho = usuarioAD.getSetor().getCaminho();
			}else {
				caminho = usuarioAD.getUnidade().getCaminho();
			}
		}else if(usuarioAD.isDiscente()) {
			if(cursoAD != null) {
				caminho = cursoAD.getCaminho();
			}else {
				DadosConfiguracao dadosConfiguracao = dadosConfiguracaoService.getDados();
				caminho = dadosConfiguracao != null ? dadosConfiguracao.getCaminho() : "";
			}
		}else if(usuarioAD.hasNotVinculoSigaa()) {
			caminho = usuarioAD.getTipoVinculo().getCaminho();
		}else {
			caminho = "";
		}
	
		return caminho;
	}
	
	private String getOfficeName(UsuarioAD usuarioAD) {
	    if (usuarioAD.isDiscente()) {
	        return usuarioAD.getCurso();
	    } else if (usuarioAD.isServidor()) {
	        return usuarioAD.getSala();
	    } else {
	        return usuarioAD.getTipoVinculo().getNome();
	    }
	}

	/** Formatos para description no AD
	 * Discente -> Número da matrícula
	 * Servidor -> S + Número do SIAPE
	 * Usuário Externo -> CPF
	 */
	private String getDescripionAD(UsuarioAD usuarioAD) {
	    if (usuarioAD.isDiscente()) {
	        return usuarioAD.getMatricula();
	    } else if (usuarioAD.isServidor()) {
	        return "S" + usuarioAD.getMatricula();
	    } else {
	        return usuarioAD.getCpf();
	    }
	}
	
	private String getDataExpiracao(DadosConfiguracao dadosConfiguracao) throws NegocioException {
		if(dadosConfiguracao != null) {
			return getDataExpiracao(dadosConfiguracao.getDataExpiracao());
		}else {
			logger.log(Level.WARNING, "Dados configuração vindo como null");
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
	}
	
	private String getDataExpiracao(Date dataExpiracao)  {
		long fileTime = (dataExpiracao.getTime() + 11644473600000L) * 10000L;
		return Long.toString(fileTime);
	}
	
	public byte[] getUnicodePassword(String senha) {
		String newQuotedPassword = "\""+senha+"\"";
		byte[] newUnicodePassword = null;
		try {
			newUnicodePassword = newQuotedPassword.getBytes(UTF_16LE);
		} catch (UnsupportedEncodingException e) {
			logger.log(Level.WARNING, "getUnicodePassword | {0}", new String[]{e.getMessage()});
		}
		return newUnicodePassword;
	}
	
	/**Cadastra um usuarioAD no AD e também no banco*/
	private UsuarioAD cadastrarUsuarioAD(UsuarioAD usuarioAD, Curso cursoAD) throws NegocioException {
		validarUsuario(usuarioAD);
		String[] nomeSplit = usuarioAD.getNome().split(" ", 2);
		String gnSplit = nomeSplit[0];
		String snSplit = nomeSplit[1];
		String iniciais = nomeSplit[0].charAt(0) + ""+ nomeSplit[nomeSplit.length - 1].charAt(0) + ".";	
		String entryDN = getCaminhoDN(usuarioAD, cursoAD);
		String officeName = getOfficeName(usuarioAD);
		String description = getDescripionAD(usuarioAD);

		try {
	        DadosConfiguracao dadosConfiguracao = dadosConfiguracaoService.getDados();
	        Attributes entry = new BasicAttributes();
	        
			colocarAtributo(entry, GIVEN_NAME, gnSplit);
			colocarAtributo(entry, SN, snSplit);
			colocarAtributo(entry, MAIL, usuarioAD.getEmail());
			colocarAtributo(entry, DESCRIPTION, description);
			colocarAtributo(entry, PHYSICAL_DELIVERY_OFFICE_NAME, officeName);
			colocarAtributo(entry, USER_PRINCIPAL_NAME, usuarioAD.getLogin() + "@imd.local");
			colocarAtributo(entry, CN, usuarioAD.getNome());
			colocarAtributo(entry, INITIALS, iniciais);
			colocarAtributo(entry, DISTINGUISHED_NAME, entryDN);
			colocarAtributo(entry, S_AM_ACCOUNT_NAME, usuarioAD.getLogin());
			colocarAtributo(entry, USER_ACCOUNT_CONTROL,Integer.toString(UF_NORMAL_ACCOUNT + UF_PASSWD_NOTREQD));
			colocarAtributo(entry, OBJECT_CATEGORY, "CN=Person,CN=Schema,CN=Configuration,DC=imd,DC=local");
			colocarAtributo(entry, UID, usuarioAD.getLogin());
			colocarAtributo(entry, INSTANCE_TYPE, Integer.toString(UF_INSTANCE_TYPE));
			colocarAtributo(entry, UNICODE_PWD, getUnicodePassword(usuarioAD.getSenha()));
			colocarAtributoObjectClass(entry);
			colocarAtributo(entry, ACCOUNT_EXPIRES, getDataExpiracao(dadosConfiguracao));
			
			if(usuarioAD.isServidor()) {
				colocarAtributoIfNotEmpty(entry, TELEPHONE_NUMBER, usuarioAD.getRamal());
				colocarAtributoIfNotEmpty(entry, DEPARTMENT, usuarioAD.getSetorNome());
				colocarAtributoIfNotEmpty(entry, TITLE, usuarioAD.getCargo());
				if(usuarioAD.getUnidade() != null) {
					colocarAtributo(entry, COMPANY, usuarioAD.getUnidade().getNome());
				}
			}
			if(usuarioAD.hasNotVinculoSigaa() && usuarioAD.getNomeEmpresa() != null && !usuarioAD.getNomeEmpresa().isBlank()) {
				colocarAtributo(entry, COMPANY, usuarioAD.getNomeEmpresa());
			}
			
			authContext.createSubcontext(entryDN, entry);
			usuarioAD.setDn(entryDN);
			usuarioAD.setAtivo(true);
			usuarioAD.setDataExpiraCadastro(dadosConfiguracao.getDataExpiracao());
		}catch (NamingException e) {
			logger.log(Level.WARNING, "cadastrarusuarioAD | {0}", new String[]{e.getMessage()});
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
		
		setGrupo(usuarioAD, entryDN);
		
		return usuarioAD;
	}

	private void setGrupo(UsuarioAD usuarioAD, String entryDN) {
		if(usuarioAD.getTipoVinculo() != null && usuarioAD.getTipoVinculo().getGrupo() != null) {
			ModificationItem[] mod = new ModificationItem[1];
    		mod[0] = new ModificationItem(DirContext.ADD_ATTRIBUTE, new BasicAttribute(MEMBER, entryDN));
    		try {
				authContext.modifyAttributes("CN="+usuarioAD.getTipoVinculo().getGrupo()+","+BASE_DN_IMD_LOCAL, mod);
			} catch (NamingException e) {
				logger.log(Level.WARNING, "setGrupo | {0}", new String[]{e.getMessage()});
			}
		}
	}

	private void colocarAtributo(Attributes entry, String campo, Object valor) {
		Attribute accountExpires = new BasicAttribute(campo, valor);
		entry.put(accountExpires);
	}
	
	private void colocarAtributoIfNotEmpty(Attributes entry, String campo, String valor) {
	    if (valor != null && !valor.isBlank()) {
	        colocarAtributo(entry, campo, valor);
	    }
	}
	
	private void colocarAtributoObjectClass(Attributes entry) {
		Attribute objClasses = new BasicAttribute("objectClass");
		objClasses.add("top");
        objClasses.add("person");
        objClasses.add("organizationalPerson");
        objClasses.add("user");
        entry.put(objClasses);
	}
	
	ModificationItem criarAtributoModificacao(String campo, Object valor) {
		return new ModificationItem(DirContext.REPLACE_ATTRIBUTE, new BasicAttribute(campo, valor));
	}
	
	/**Cadastra um usuarioAD no AD e também no banco
	 * @throws NegocioException 
	 * @throws NamingException */
	public UsuarioAD atualizarCadastro(UsuarioAD usuarioAD, Curso cursoAD) throws NegocioException {
		autenticacaoAdmin();
		ModificationItem[] mods = new ModificationItem[5];
		
		DadosConfiguracao dadosConfiguracao = dadosConfiguracaoService.getDados();
		String officeName = getOfficeName(usuarioAD);
		String description = getDescripionAD(usuarioAD);
		
		mods[0] = criarAtributoModificacao(DESCRIPTION, description);
		mods[1] = criarAtributoModificacao(PHYSICAL_DELIVERY_OFFICE_NAME, officeName);
		mods[2] = criarAtributoModificacao(ACCOUNT_EXPIRES, getDataExpiracao(dadosConfiguracao));
		mods[3] = criarAtributoModificacao(UNICODE_PWD, getUnicodePassword(usuarioAD.getSenha()));
		mods[4] = criarAtributoModificacao(MAIL, usuarioAD.getEmail());
		try {
			//Aplica as modificações de atributos e altera o diretório do usuário no AD
			String novoDn = getCaminhoDN(usuarioAD, cursoAD);
			removeGrupoDn(usuarioAD);
			//Move o usuário para outra DN/Pasta correspondente ao do novo vínculo
			authContext.rename(usuarioAD.getDn(), novoDn);
			
			authContext.modifyAttributes(novoDn, mods);
			
			ModificationItem[] modServidor= new ModificationItem[4];
			modServidor[0] = criarAtributoModificacao(TELEPHONE_NUMBER, usuarioAD.isServidor() ? usuarioAD.getRamal() : null);
			modServidor[1] = criarAtributoModificacao(DEPARTMENT, usuarioAD.isServidor() ? usuarioAD.getSetorNome() : null );
			modServidor[2] = criarAtributoModificacao(TITLE, usuarioAD.isServidor() ? usuarioAD.getCargo() : null );
			modServidor[3] = criarAtributoModificacao(COMPANY, usuarioAD.isServidor() ? usuarioAD.getUnidade().getNome() : null );
			
			authContext.modifyAttributes(novoDn, modServidor);
			setGrupo(usuarioAD, novoDn);
			usuarioAD.setDn(novoDn);
		} catch (NamingException e) {
			logger.log(Level.WARNING, e.getMessage());
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
		usuarioAD.setDataExpiraCadastro(dadosConfiguracao.getDataExpiracao());	
		return usuarioAD;
	}

	private void removeGrupoDn(UsuarioAD usuarioAD) {
		String dnAntigo = usuarioAD.getDn();
		
		//Remove o usuário de todos os grupos que se encontrava no cadastro anterior
		ModificationItem[] mod = new ModificationItem[1];
		
		mod[0] = new ModificationItem(DirContext.REMOVE_ATTRIBUTE, new BasicAttribute(MEMBER, dnAntigo));
		
		tipoVinculoRepository.findAll().stream().map(TipoVinculo::getGrupo).distinct().forEach( grupo -> {
			try {
				authContext.modifyAttributes("CN="+grupo+","+BASE_DN_IMD_LOCAL, mod);
			} catch (NamingException e) {
				Logger.getLogger(LdapAPIClient.class.getName()).log(Level.WARNING, e.getMessage());
			}
		});
	}
	
	/**Faz a pré-autenticação e cria o usuário no AD
	 * @throws NegocioException */
	public UsuarioAD criarUsuarioAD(UsuarioAD usuarioAD, Curso cursoAD) throws NegocioException {
		autenticacaoAdmin();
		return this.cadastrarUsuarioAD(usuarioAD, cursoAD);
	}

	/**Processa com a alteração de senha do usuário no AD
	 * @param dataExpiracao 
	 * @throws NegocioException */
	public void alterarSenhaUsuarioAD(String dn, String login, String senha, Date dataExpiracao) throws NegocioException {
		autenticacaoAdmin();
		ModificationItem[] mods;
		DadosConfiguracao dadosConfiguracao = dadosConfiguracaoService.getDados();
		mods = dadosConfiguracao != null ? new ModificationItem[2] : new ModificationItem[1];
		verificarSenhaRepetida(login, senha);
		
		mods[0] = criarAtributoModificacao(UNICODE_PWD, getUnicodePassword(senha));
		mods[1] = criarAtributoModificacao(ACCOUNT_EXPIRES, getDataExpiracao(dataExpiracao));

	     try {
	    	authContext.modifyAttributes(dn, mods);
		    authContext.close();
		} catch (NamingException e) {
			throw new NegocioException(CodigoMensagem.MATRICULA_OU_EMAIL_INCORRETO);
		}
	}
	
	/**Faz a autenticação admin, que serve para habilitar o sistema' para fazer operações no AD
	 * @throws NegocioException */
	public void autenticacaoAdmin() throws NegocioException {
		String userName = "cn="+ldapUserAdmin+",ou=AppUsers,dc=imd,dc=local";
		String newPassword = ldapPasswordAdmin;
        Hashtable<String, String> authEnv = new Hashtable<>(11);
        authEnv.put(Context.INITIAL_CONTEXT_FACTORY,"com.sun.jndi.ldap.LdapCtxFactory");

        authEnv.put(Context.PROVIDER_URL, servidorAD);
        authEnv.put("java.naming.security.protocol", "ssl");
        
        authEnv.put(Context.SECURITY_AUTHENTICATION, "simple");
        authEnv.put(Context.SECURITY_PRINCIPAL, userName);
        authEnv.put(Context.SECURITY_CREDENTIALS, newPassword);
        
        try {
			authContext = new InitialDirContext(authEnv);
		} catch (Exception e) {
			logger.log(Level.WARNING, "autenticacaoAdmin | {0} ", e.getMessage());
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
	}
	

	void verificarSenhaRepetida(String login, String senha) throws NegocioException {
        Hashtable<String, String> authEnv = new Hashtable<>(11);
        authEnv.put(Context.INITIAL_CONTEXT_FACTORY,"com.sun.jndi.ldap.LdapCtxFactory");
        authEnv.put(Context.PROVIDER_URL, servidorAD);
        authEnv.put(Context.SECURITY_AUTHENTICATION, "simple");
        authEnv.put(Context.SECURITY_PRINCIPAL, login+"@imd.local");
        authEnv.put(Context.SECURITY_CREDENTIALS, senha);
        authEnv.put(Context.SECURITY_PROTOCOL,"ssl");
        try {
			authContext = new InitialDirContext(authEnv); 
		} catch (NamingException e) {
			return;
		}
		throw new NegocioException(CodigoMensagem.SENHA_REPETIDA);
	}
	
	/**Valida um usuário do AD prestes a ser cadastrado para ver se não existe um registro repetido no AD
	 * @throws NegocioException */
	public void validarUsuario(UsuarioAD usuarioAD) throws NegocioException{
        try {
			SearchControls constraints = new SearchControls();
			String baseDN = BASE_DN_IMD_LOCAL;
			String filterMatricula = usuarioAD.hasVinculoSigaa() ? "(description=*"+sanitizeEntry(usuarioAD.getMatricula())+")": "";
			String filter = "(&(objectClass=user)(|"+filterMatricula+"(sAMAccountName="+sanitizeEntry(usuarioAD.getLogin())+")(mail="+sanitizeEntry(usuarioAD.getEmail())+")))";
			constraints.setSearchScope(SearchControls.SUBTREE_SCOPE);
	        NamingEnumeration<SearchResult> results = authContext.search(baseDN, filter,constraints);
	        if(results.hasMore()) {
	        	SearchResult sr = results.next();
	        	Attributes attr = sr.getAttributes();
	        	if(usuarioAD.hasVinculoSigaa()) {
		        	String matriculaAD = (attr.get(DESCRIPTION) == null || ((String) attr.get(DESCRIPTION).get()).length() > usuarioAD.getMatricula().length() + 2) ? "" : ((String) attr.get(DESCRIPTION).get()).replaceAll(D_REGEX, "");
		        	if(usuarioAD.getMatricula().equals(matriculaAD)) {
		        		throw new NegocioException(CodigoMensagem.USUARIO_DADOS_JA_EXISTE, "número de matrícula");
		        	}
	        	}
	        	if(usuarioAD.getLogin().equals(attr.get(S_AM_ACCOUNT_NAME).get())) {
	        		throw new NegocioException(CodigoMensagem.USUARIO_DADOS_JA_EXISTE, "login");
	        	}
	        	if(usuarioAD.getEmail().equals(attr.get(MAIL).get())) {
	        		throw new NegocioException(CodigoMensagem.USUARIO_DADOS_JA_EXISTE, "e-mail");
	        	}
	        }
		} catch (NamingException e) {
			logger.log(Level.WARNING, "validarUsuario | {0}", e.getMessage());
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
	}

	/** Esse método tenta encontrar um usuário já existente no AD com as informações passadas no objeto usuarioAD
	 * Se não existir, o método não faz absolutamente nada
	 * Se existir, as seguintes situações são verificadas:
	 * --- Caso seja encontrado um usuário com o mesmo login, signfica que o usuário já está cadastrado e o método não deve fazer nada, 
	 * a não ser que seja constatado que a data de expiração foi superada, nesse caso a flag atualizarCadastro é colocada para true para indicar que o cadastro do mesmo deve ser atualizado
	 * 
	 * @throws NegocioException */
	public UsuarioAD sincronizarSituacaoUsuarioAD(UsuarioAD usuarioAD) throws NegocioException{
        try {
        	autenticacaoAdmin();
			SearchControls constraints = new SearchControls();
			String baseDN = BASE_DN_IMD_LOCAL;
			String filter = "(&(objectClass=user)(|(sAMAccountName="+sanitizeEntry(usuarioAD.getLogin())+")(mail="+sanitizeEntry(usuarioAD.getEmail())+")))";
			constraints.setSearchScope(SearchControls.SUBTREE_SCOPE);
	        NamingEnumeration<SearchResult> results = authContext.search(baseDN, filter,constraints);
	        if(results.hasMore()) {
	        	SearchResult sr = results.next();
	        	Attributes attr = sr.getAttributes();
	        	
	        	String dataExpiraStr = (String) attr.get(ACCOUNT_EXPIRES).get();
	        	long fileTime = (Long.parseLong(dataExpiraStr) / 10000L) - + 11644473600000L;
	        	Date dataExpira = new Date(fileTime);
	        	usuarioAD.setDataExpiraCadastro(dataExpira);
	        	usuarioAD.setDn((String)attr.get(DISTINGUISHED_NAME).get());
	        	String nome = (String) attr.get(CN).get();
	        	String matriculaAD = attr.get(DESCRIPTION) == null ? "" : ((String) attr.get(DESCRIPTION).get()).replaceAll(D_REGEX, "");
	        	if(attr.get(S_AM_ACCOUNT_NAME).get().equals(usuarioAD.getLogin())) {
	        		//Login igual e matrícula diferente: tem que atualizar vínculo
	        		if(!matriculaAD.equals(usuarioAD.getMatricula())) {
		        		if(dataExpira.compareTo(new Date()) < 0 || usuarioAD.isPossuiVinculoIMD()) { //Verifica se o usuarioAD em questão está com o cadastro expirado no AD e precisa atualizar
		        			usuarioAD.setAtualizarCadastro(true);
			        	}else {
			        		throw new NegocioException(CodigoMensagem.USUARIO_DADOS_JA_EXISTE);
			        	}
	        		}else {
	        			throw new NegocioException(CodigoMensagem.USUARIO_DADOS_JA_EXISTE);
	        		}
	        	}else if(attr.get(MAIL).get().equals(usuarioAD.getEmail()) && (toLowerAndRemoveAccents(nome).equals(toLowerAndRemoveAccents(usuarioAD.getNome())))) {
	        		throw new NegocioException(CodigoMensagem.USUARIO_JA_EXISTE_REFAZER_CADASTRO);
	        	}
	        }
		} catch (NamingException e) {
			logger.log(Level.WARNING, "sincronizarSituacaoUsuarioAD | {0}", e.getMessage());
			throw new NegocioException(CodigoMensagem.ERRO_OPERACAO);
		}
        return usuarioAD;
	}

	/**Recupera o dn e o login do usuarioAD que está solicitando a redefinição de senha
	 * @throws NegocioException  */
	public UsuarioAD verificarDadosRedefinicaoSenha(String loginOuEmailOuCpf) throws NegocioException{
		String dn = null;
		String login = null;
		String name = null;
		String email = null;
		UsuarioAD usuarioAD = new UsuarioAD();
        try {
        	autenticacaoAdmin();
			SearchControls constraints = new SearchControls();
			String baseDN = BASE_DN_IMD_LOCAL;
			String entradaSanitizada = sanitizeEntry(loginOuEmailOuCpf);
			String filter = "(&(objectClass=user)(|(mail="+entradaSanitizada+")(sAMAccountName="+entradaSanitizada+")))";
			constraints.setSearchScope(SearchControls.SUBTREE_SCOPE);
	        NamingEnumeration<SearchResult> results = authContext.search(baseDN, filter,constraints);
	        
	        if(results.hasMore()) {
	        	SearchResult sr = results.next();
	        	Attributes attr = sr.getAttributes();
	        	dn = (String) attr.get(DISTINGUISHED_NAME).get();
	        	login = (String) attr.get(S_AM_ACCOUNT_NAME).get();
	        	name = (String) attr.get("name").get();
	        	String matriculaAD = attr.get(DESCRIPTION) == null ? "" : ((String) attr.get(DESCRIPTION).get()).replaceAll(D_REGEX, "");
	        	email = attr.get(MAIL) == null ? null : ((String) attr.get(MAIL).get());
	        	if(email == null) {
	        		throw new NegocioException(CodigoMensagem.EMAIL_NAO_CADASTRADO);
	        	}
	        	usuarioAD.setDn(dn);
	        	usuarioAD.setLogin(login);
	        	usuarioAD.setNome(name);
	        	usuarioAD.setMatricula(matriculaAD);
	        	usuarioAD.setEmail(email);
	        }else {
	        	throw new NegocioException(CodigoMensagem.USUARIO_NAO_ENCONTRADO);
	        }
		} catch (Exception e) {
			logger.log(Level.WARNING, "verificarDadosRedefinicaoSenha | {0} ", e.getMessage());
			throw new NegocioException(CodigoMensagem.USUARIO_NAO_ENCONTRADO);
		}
        return usuarioAD;
	}
	
	/**
	 * Verifica o status de existência de um caminho na OU e retorna o caminho no formato separado por ou=
	 * @return baseDN
	 * @param caminho
	 * @throws NegocioException
	 */
	public String validarCaminho(String caminho) throws NegocioException {
		String[] caminhoSplit = caminho.split("/");
		String ou = "";
		String name = caminho;
		for(int i = 0; i < caminhoSplit.length; i++) {
			if(i == caminhoSplit.length - 1)
				name = caminhoSplit[i];
			else
				ou="ou="+caminhoSplit[i]+"," + ou;
		}
		autenticacaoAdmin();
		SearchControls constraints = new SearchControls();
		String baseDN = ou+DC_IMD_DC_LOCAL;
		String filter = "(name="+name+")";
		constraints.setSearchScope(SearchControls.ONELEVEL_SCOPE);
		try {
			NamingEnumeration<SearchResult> results = authContext.search(baseDN, filter, constraints);
			if(results == null || !results.hasMore()) {
				throw new NegocioException(CodigoMensagem.OU_INEXISTENTE_BASE_EXISTENTE);
			}
		} catch (NamingException e) {
			throw new NegocioException(CodigoMensagem.OU_INEXISTENTE);
		}
		return baseDN;
	}
	
	public Map<String, String> statusValidarCaminhoOU(String caminho) {
		String status = "success";
		HashMap<String, String> map = new HashMap<>();
		try{
			validarCaminho(caminho);
		}catch(NegocioException e) {
			map.put("mensagem", messageSource.getMessage(e.getMessage(), null, Locale.getDefault()));
			if(CodigoMensagem.OU_INEXISTENTE_BASE_EXISTENTE.equals(e.getMessage())) {
				status = "warning";
			}else {
				status = "error";
			}
		}
		map.put("status", status);
		return map;
	}
	
	public void criarUO(String caminho) throws NegocioException {
		String[] caminhoSplit = caminho.split("/");
		String ou = "";
		for(int i = 0; i < caminhoSplit.length; i++) {
			ou="ou="+caminhoSplit[i]+"," + ou;
		}
        autenticacaoAdmin();  
		String caminhos = ou + DC_IMD_DC_LOCAL;
        try {
        	if (existeUO(caminhos)) {
                return;
            }
            Attributes attrs = new BasicAttributes(true); // case-ignore
            BasicAttribute objclass = new BasicAttribute("objectclass");
            objclass.add("top");
            objclass.add("organizationalUnit");
            attrs.put(objclass);
            authContext.createSubcontext(caminhos, attrs);
        } catch (NamingException e) {
        	throw new NegocioException(CodigoMensagem.CAMINHO_INCONSISTENTE);
        }
    }
	
	boolean existeUO(String uo) {
	    try {
	        authContext.lookup(uo);
	        return true;
	    } catch (NamingException  e) {
	        return false;
	    }
	}
	
    private static String toLowerAndRemoveAccents(String text) {
        String textoNormalizado = Normalizer.normalize(text, Form.NFD);
        return textoNormalizado.toLowerCase();
    }

	/**Processa com a alteração de email do usuário no AD
	 * @throws NegocioException */
	public void alterarEmailUsuarioAD(String dn, String email) throws NegocioException {
		autenticacaoAdmin();
		ModificationItem[] mods = new ModificationItem[1];
		mods[0] = criarAtributoModificacao(MAIL, email);

		verificarEmailRepetido(email);

		try {
			authContext.modifyAttributes(dn, mods);
			authContext.close();
		} catch (NamingException e) {
			throw new NegocioException(CodigoMensagem.MATRICULA_OU_EMAIL_INCORRETO);
		}
	}

	void verificarEmailRepetido(String email) throws NegocioException {
		autenticacaoAdmin();

		try {
			SearchControls constraints = new SearchControls();
			String filter = "(&(objectClass=user)(|(mail="+sanitizeEntry(email)+")))";
			constraints.setSearchScope(SearchControls.SUBTREE_SCOPE);
			NamingEnumeration<SearchResult> results;
			results = authContext.search(BASE_DN_IMD_LOCAL, filter,constraints);

			if(results.hasMore()) {
				throw new NegocioException(CodigoMensagem.EMAIL_REPETIDO);
			}
		} catch (NamingException e) {
			throw new NegocioException(CodigoMensagem.EMAIL_REPETIDO);

		}

	}
	
	private String sanitizeEntry(String value) {
		return value.replaceAll("[\\\\()*=]","");
	}
}
