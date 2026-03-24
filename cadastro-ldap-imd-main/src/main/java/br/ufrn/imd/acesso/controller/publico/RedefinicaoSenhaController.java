package br.ufrn.imd.acesso.controller.publico;

import java.util.Date;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.model.DadosRedefinirSenha;
import br.ufrn.imd.acesso.repository.RecaptchaService;
import br.ufrn.imd.acesso.services.DadosConfiguracaoService;
import br.ufrn.imd.acesso.services.DadosRedefinirSenhaService;
import br.ufrn.imd.imdevframe.exception.NegocioException;

@Controller
@RequestMapping("/")
@PropertySource("classpath:global.properties")
public class RedefinicaoSenhaController extends AbstractPublicController{

	@Autowired
	protected DadosRedefinirSenhaService drsService;

	@Autowired
	protected DadosConfiguracaoService dadosConfiguracaoService;
	
	@Autowired
	protected RecaptchaService recaptchaService;
	
	@Autowired
	protected DadosRedefinirSenhaService dadosRedefinirSenhaService;
	
	/**
	 * Finaliza a primeira parte do processo de esquecer a senha, em que um e-mail
	 * com os dados de redefinição é enviado para o usuário
	 */       
	@PostMapping("/processar-form-esqueceu-senha")
	public ModelAndView processarFormEsqueceuSenha(HttpServletRequest request, @RequestParam(name ="g-recaptcha-response") String captchaResponse, @RequestParam String loginOuEmailOuCpf, Model modelo) {
		ModelAndView modelAndView = new ModelAndView(URL_INDEX);
		try {
			if(!recaptchaService.verifyCaptcha(captchaResponse)){
				throw new NegocioException(CodigoMensagem.CAPTCHA_INCORRETO);
			}
			DadosRedefinirSenha drs = dadosRedefinirSenhaService.criarDadosRedefinirSenha(loginOuEmailOuCpf);
			String emailMascara = drs.getEmail();
			if(!loginOuEmailOuCpf.equals(drs.getEmail())) {
				String[] emailSplit = drs.getEmail().split("@");
				emailMascara = emailSplit[0].substring(0, 3) + "*****@"+emailSplit[1];
			}
			mensagemHelper.informacao(modelo, CodigoMensagem.EMAIL_REDEFINIR_SENHA, emailMascara);
		} catch (NegocioException e) {
			mensagemHelper.cuidado(modelo, e.getMessage(), e.getArgs());
			return modelAndView;
		}
		return modelAndView;
	}
	
	/** Redireciona para o form de redefinir senha */
	@GetMapping(value = "/form-redefinir-senha")
	public ModelAndView formRedefinirSenha(@Param(value = "codigo") String codigo, RedirectAttributes ra) {
		ModelAndView modelAndView = new ModelAndView(getPath()+"/form-redefinir-senha");
		DadosRedefinirSenha drs;
		try {
			drs = drsService.findByCodigo(codigo);
			modelAndView.addObject("drs", drs);
			return modelAndView;
		} catch (NegocioException e) {
			mensagemHelper.cuidado(ra, e.getMessage());
			modelAndView = new ModelAndView(new RedirectView("/", true));
			return modelAndView;
		}

	}

	/** Finaliza o processo de redefinição de senha */
	@PostMapping("/processar-redefinir-senha")
	public ModelAndView redefinirSenha(@Param(value = "dn") String dn, @Param(value = "login") String login,
			@Param(value = "senha") String senha, Model model, RedirectAttributes ra) {
		ModelAndView ma = new ModelAndView(URL_INDEX);
		try {
			Date dataExpiracao = dadosConfiguracaoService.getDados().getDataExpiracao();
			usuarioADService.verificarFormatoSenha(login, senha);
			ldapApiClient.alterarSenhaUsuarioAD(dn, login, senha, dataExpiracao);
			drsService.finalizarRedefinicaoSenha(dn, dataExpiracao);
			mensagemHelper.sucesso(model, CodigoMensagem.REDEFINIU_SENHA, login);
		} catch (NegocioException e) {
			mensagemHelper.cuidado(model, e.getMessage());
			ma = new ModelAndView(getPath()+"/form-redefinir-senha");
			DadosRedefinirSenha drs = drsService.findByDn(dn);
			ma.addObject("drs", drs);
		}
		return ma;
	}
	
	protected String getPath() {
		return "public/senha";
	}
}
