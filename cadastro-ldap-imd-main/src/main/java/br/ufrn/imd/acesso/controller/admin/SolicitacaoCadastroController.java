package br.ufrn.imd.acesso.controller.admin;

import java.io.FileNotFoundException;
import java.io.IOException;

import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.services.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import br.ufrn.imd.acesso.utils.FileHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.enums.EnumPapel;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.exceptions.RecursoNaoEncontradoException;
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.imdevframe.controller.AbstractController;
import br.ufrn.imd.imdevframe.exception.NegocioException;

@Controller
@RequestMapping("/admin/solicitacoes")
@PropertySource("classpath:global.properties")
public class SolicitacaoCadastroController extends AbstractController<SolicitacaoCadastro>{
	
	private static final String COUNT_NOTIFICACOES = "countNotificacoes";
	
	private static final String URL_LISTAR_PADRAO = "/listar-solicitacoes";
	
	@Autowired
	protected DadosConfiguracaoService dadosConfiguracaoService;
	
	@Autowired 
	protected PermissaoService permissaoService;

	@Autowired
	protected UsuarioADService usuarioADService;
	
	@Autowired
	protected LdapAPIClient ldapApiClient;

	@Autowired
	private FileHelper fileHelper;
	
	public SolicitacaoCadastroController() {
		this.setModuloName("admin");
	}

	@Autowired
	CursoService cursoService;
	
	@GetMapping("/obter-caminho-usuario")
	public ResponseEntity<String> obterCaminhoUsuario(@RequestParam Integer id, RedirectAttributes ra) throws NegocioException {
		SolicitacaoCadastro sc = ((SolicitacaoCadastroService)service).findById(id).orElseThrow(() ->new NegocioException(CodigoMensagem.SOLICITACAO_NAO_EXISTE));
		UsuarioAD usuarioAD = usuarioADService.findById(sc.getUsuarioAD().getId()).orElse(null);

		if(usuarioAD != null) {
			String caminho;
			if(usuarioAD.isDiscente()) {
				caminho = dadosConfiguracaoService.getDados().getCaminho();
				return new ResponseEntity<>(caminho, HttpStatus.OK);
			}
			caminho = ldapApiClient.obterCaminho(usuarioAD, cursoService.findByIdSinfo(usuarioAD.getIdCurso()) );
			if(caminho != null && !caminho.equals("")) {
				return new ResponseEntity<>(caminho, HttpStatus.OK);
			}else {
				return new ResponseEntity<>("A ser definido dependendo da unidade/setor ou do tipo de vínculo", HttpStatus.OK);
			}
		}
		return new ResponseEntity<>("", HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	@GetMapping(URL_LISTAR_PADRAO)
	public ModelAndView buscaPaginadaSolicitacaoCadastro(@RequestParam(name="status", required=false) EnumStatusSolicitacao status, @RequestParam(name="q", required=false) String query, @PageableDefault(value = 10) Pageable pageable) {
		boolean apenasEmpresas = !permissaoService.temPermissao(EnumPapel.ADMIN.getCodigo());
		Page<SolicitacaoCadastro> solicitacaoCadastroPage = ((SolicitacaoCadastroService)service).buscaPaginada(query, status, apenasEmpresas, PageRequest.of(pageable.getPageNumber(), pageable.getPageSize()));
		DadosConfiguracao dc = dadosConfiguracaoService.getDados();
		ModelAndView modelAndView = new ModelAndView(getURLListarPadrao());
		modelAndView.addObject("solicitacaoCadastroPage", solicitacaoCadastroPage);
		modelAndView.addObject("caminho", dc == null ? "" : dc.getCaminho());
		if(status != null) {
			modelAndView.addObject("status", status);
		}
		return modelAndView;
	}

	/**Baixa documento de identificação de uma solicitação de cadastro de usuarioAD
	 * @throws NegocioException */
	@GetMapping("/download/{id}/identidade")
	public void downloadIdentidade(@PathVariable Integer id, HttpServletResponse response) throws NegocioException {
		SolicitacaoCadastro sc = ((SolicitacaoCadastroService)service).findById(id).orElseThrow(RecursoNaoEncontradoException::new);
		permissaoService.verificarPermissaoTratarSolicitacaoCadastro(sc);

		try {
			fileHelper.downloadFile(sc.getUuidArquivoIdentidade(), response);
		} catch (FileNotFoundException e) {
			throw new NegocioException(CodigoMensagem.ERRO_ARQUIVO);
		} catch (IOException e) {
			throw new NegocioException(CodigoMensagem.ERRO_ARQUIVO);
		}
	}

	/**Baixa comprovante de necessidade de acesso de uma solicitação de cadastro de usuarioAD
	* @throws NegocioException */
	@GetMapping("/download/{id}/comprovante")
	public void downloadComprovante(@PathVariable Integer id, HttpServletResponse response) throws NegocioException {
		SolicitacaoCadastro sc = ((SolicitacaoCadastroService)service).findById(id).orElseThrow(RecursoNaoEncontradoException::new);
		permissaoService.verificarPermissaoTratarSolicitacaoCadastro(sc);

		try {
			fileHelper.downloadFile(sc.getUuidArquivoComprovante(), response);
		} catch (FileNotFoundException e) {
			throw new NegocioException(CodigoMensagem.ERRO_ARQUIVO);
		} catch (IOException e) {
			throw new NegocioException(CodigoMensagem.ERRO_ARQUIVO);
        }

    }

	/**Aceita uma solicitação de cadastro de usuarioAD*/
	@PostMapping("/aceitar")
	public ModelAndView aceitarSolicitacao(HttpServletRequest http, @RequestParam(name = "id") Integer id, RedirectAttributes ra) {
		try {
			permissaoService.verificarPermissaoTratarSolicitacaoCadastro(id);
			((SolicitacaoCadastroService)service).aceitarSolicitacao(id);
			Integer countNotificacoes = (Integer) http.getSession().getAttribute(COUNT_NOTIFICACOES);
			if(countNotificacoes != null && countNotificacoes > 0)
				http.getSession().setAttribute(COUNT_NOTIFICACOES, countNotificacoes - 1);
			mensagemHelper.sucesso(ra, CodigoMensagem.ACEITOU_SOLICITACAO);
		} catch (NegocioException e) {
			mensagemHelper.erro(ra, e.getMessage());
		}
		return new ModelAndView(new RedirectView("/"+getURLListarPadrao(), true));
	}

	/**Rejeita uma solicitação de cadastro de usuarioAD*/
	@PostMapping("/rejeitar")
	public ModelAndView rejeitarSolicitacao(HttpServletRequest http, @RequestParam(name = "id-solicitacao") Integer id, @RequestParam String justificativa, RedirectAttributes ra) {
        try {
        	permissaoService.verificarPermissaoTratarSolicitacaoCadastro(id);
        	((SolicitacaoCadastroService)service).rejeitarSolicitacao(id, justificativa);
	        mensagemHelper.sucesso(ra, CodigoMensagem.REJEITOU_SOLICITACAO);
	        Integer countNotificacoes = (Integer) http.getSession().getAttribute(COUNT_NOTIFICACOES);
			if(countNotificacoes != null && countNotificacoes > 0)
				http.getSession().setAttribute(COUNT_NOTIFICACOES, countNotificacoes - 1);
		} catch (NegocioException e) {
			 mensagemHelper.erro(ra, e.getMessage());
		}
        return new ModelAndView(new RedirectView("/"+getURLListarPadrao(), true));
	}

	@Override
	public String getURLListarPadrao() {
		return this.MODULO + getPath() + URL_LISTAR_PADRAO;
	}

	@Override
	protected String getPath() {
		return "solicitacoes";
	}

}
