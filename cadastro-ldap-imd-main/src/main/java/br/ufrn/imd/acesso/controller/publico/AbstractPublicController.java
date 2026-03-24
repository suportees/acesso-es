package br.ufrn.imd.acesso.controller.publico;

import br.ufrn.imd.acesso.services.SolicitacaoCadastroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufrn.imd.acesso.converter.UsuarioConverter;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.services.AcessoEmailService;
import br.ufrn.imd.acesso.services.UsuarioADService;
import br.ufrn.imd.imdevframe.helper.MensagemHelper;

@Component
public class AbstractPublicController {
	protected static final String USUARIO_AD = "usuarioAD";

	protected static final String SETOR_LISTA = "setorLista";

	protected static final String UNIDADE_LISTA = "unidadeLista";

	protected static final String URL_INDEX = "index";

	protected static final String LISTA_USUARIO_AD = "listaUsuarioAD";

	protected static final String USUARIO = "usuario";

	protected static final String USUARIO_LOGADO = "usuarioLogado";
	
	protected static final String PROCESSAR_LOGOUT = "/processar-logout";

	protected static final String FORM_DADOS_CADASTRO = "/form-dados-cadastro";
	
	@Autowired
	protected UsuarioConverter usuarioConverter;
	
	@Autowired
	protected MensagemHelper mensagemHelper;
	
	@Autowired
	protected LdapAPIClient ldapApiClient;

	@Autowired
	protected SinfoAPIClient apiClient;
	
	@Autowired
	protected AcessoEmailService emailService;

	@Autowired
	protected UsuarioADService usuarioADService;
	
	@Value("${urlAutenticacao}")
	protected String urlAutenticacao;

	@Value("${clientId}")
	protected String clientId;

	@Value("${urlProcessarLogin}")
	protected String urlProcessarLogin;
	
	@Value("${urlSistema}")
	protected String urlSistema;
	
	protected void addMensagemLogout(RedirectAttributes ra, String codigo) {
		addMensagemLogout(ra, codigo, "warning");
	}
	
	protected void addMensagemLogout(RedirectAttributes ra, String codigo, String tipo) {
		addMensagemLogout(ra, codigo, tipo, null);
	}
	
	protected void addMensagemLogout(RedirectAttributes ra, String codigo, String tipo, Object args) {
		ra.addFlashAttribute("codigoMensagem", codigo);
		ra.addFlashAttribute("tipoMensagem", tipo);
		if(args != null) {
			if (args.getClass().isArray()) {
				ra.addFlashAttribute("args",  ((Object[])args)[0]);
			}else {
				ra.addFlashAttribute("args", args);
			}
		}
	}
}
