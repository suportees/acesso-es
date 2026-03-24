package br.ufrn.imd.acesso.controller.publico;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.model.Problema;
import br.ufrn.imd.acesso.repository.RecaptchaService;

@Controller
@RequestMapping("/")
public class ReportarProblemaController extends AbstractPublicController{
	
	private static final String FORM_REPORTAR_PROBLEMA = "/form-reportar-problema";
	@Autowired
	private RecaptchaService recaptchaService;
	
	@GetMapping(FORM_REPORTAR_PROBLEMA)
	public ModelAndView formReportar() {
		ModelAndView modelAndView = new ModelAndView(getPath()+FORM_REPORTAR_PROBLEMA);
		modelAndView.addObject(new Problema());
		return modelAndView;
	}

	/**
	 * Submete o formulário de reportar um problema e dispara o e-mail do problema
	 * para a equipe do suporte
	 */
	@PostMapping(FORM_REPORTAR_PROBLEMA)
	public ModelAndView submeterReportarProblema(Model model, @RequestParam(name ="g-recaptcha-response") String captchaResponse, @Valid Problema problema, BindingResult br, RedirectAttributes ra) {
		ModelAndView modelAndView;
		if(br.hasErrors()) {
			modelAndView = new ModelAndView(getPath() + FORM_REPORTAR_PROBLEMA);
			modelAndView.addObject(br.getModel());
		}
		else if(!recaptchaService.verifyCaptcha(captchaResponse)){
			modelAndView = new ModelAndView(getPath() + FORM_REPORTAR_PROBLEMA);
			mensagemHelper.erro(model, CodigoMensagem.CAPTCHA_INCORRETO);
		}
		else {
			modelAndView = new ModelAndView(new RedirectView("/", true));
			emailService.enviarEmailReportarProblema(problema);
			mensagemHelper.sucesso(ra, CodigoMensagem.PROBLEMA_REPORTADO);
		}
		return modelAndView;
	}
	
	protected String getPath() {
		return "public/problema";
	}
}
