package br.ufrn.imd.acesso.controller.publico;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.converter.UsuarioADConverter;
import br.ufrn.imd.acesso.dto.UsuarioADDto;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.exceptions.RecursoNaoEncontradoException;
import br.ufrn.imd.acesso.model.Setor;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.repository.RecaptchaService;
import br.ufrn.imd.acesso.repository.SetorRepository;
import br.ufrn.imd.acesso.repository.TipoVinculoRepository;
import br.ufrn.imd.acesso.repository.UnidadeRepository;
import br.ufrn.imd.acesso.services.CursoService;
import br.ufrn.imd.acesso.services.SolicitacaoCadastroService;
import br.ufrn.imd.acesso.services.UsuarioADService;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.helper.UsuarioHelper;
import br.ufrn.imd.imdevframe.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.util.UriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller que gerencia o fluxo de cadastro do usuário do AD
 *
 * @author Augusto
 */
@Controller
@RequestMapping("/")
@PropertySource("classpath:global.properties")
public class CadastroUsuarioADController extends AbstractPublicController {

    @Autowired
    protected UsuarioHelper usuarioHelper;

    @Autowired
    protected SolicitacaoCadastroService solicitacaoService;

    @Autowired
    protected UsuarioService usuarioService;

    @Autowired
    protected CursoService cursoService;

    @Autowired
    protected SolicitacaoCadastroService solicitacaoCadastroService;

    @Autowired
    protected SetorRepository setorRepository;

    @Autowired
    protected UnidadeRepository unidadeRepository;

    @Autowired
    protected TipoVinculoRepository tipoVinculoRepository;

    @Autowired
    RecaptchaService recaptchaService;

    @Autowired
    UsuarioADConverter usuarioADConverter;
    
    @Autowired
    private UsuarioADService usuarioADService;
    
    @Autowired
    private SinfoAPIClient sinfoAPIClient;

    /**
     * Verifica se o usuário possui vínculos ativos a partir do cpf.
     */
    @GetMapping("/verificar-vinculo")
    public ModelAndView verificarVinculo() {
        ModelAndView modelAndView = new ModelAndView(getPath() + "/verificar-vinculo");
        modelAndView.addObject("tipoVinculoLista", tipoVinculoRepository.findAll());
        return modelAndView;
    }

    /**
     * Se tiver vínculos ativos, segue para a tela de autenticação.
     * Caso contrário, vai para tela de cadastro de usuário avulso.
     */
    @GetMapping("/processar-verificacao-vinculo")
    public ModelAndView processarVerificacaoVinculo(@Param(value = "cpf") String cpf, @Param(value = "tipoVinculo") Integer tipoVinculo) {
        ModelAndView modelAndView = null;
        TipoVinculo tipoVinculoObj = tipoVinculoRepository.findById(tipoVinculo).orElseThrow(RecursoNaoEncontradoException::new);

        if (tipoVinculoObj.isVinculoExterno()) {
            // Redireciona para o cadastro de usuário avulso. Se o usuário já existir no banco, recupera esse usuário para o processo de atualizar cadastro
            modelAndView = new ModelAndView(getPath() + "/form-solicitar-cadastro");
            UsuarioADDto usuarioDto = new UsuarioADDto();
            usuarioDto.setCpf(cpf);
            usuarioDto.setTipoVinculoId(tipoVinculo);
            usuarioDto.setTipoUsuario(tipoVinculoObj.getTipoUsuario());
            UsuarioAD usuarioBanco = usuarioADService.findByCPF(cpf);
            modelAndView.addObject("semVinculo", false);
            if (usuarioBanco != null) {
            	boolean semVinculo = sinfoAPIClient.verificarDiscenteSemVinculo(usuarioBanco) || sinfoAPIClient.verificarServidorSemVinculo(usuarioBanco);
            	modelAndView.addObject("semVinculo", semVinculo);
            	usuarioDto.setEmail(usuarioBanco.getEmail());
            	usuarioDto.setNome(usuarioBanco.getNome());
            }
            modelAndView.addObject("usuarioAD", usuarioDto);
            modelAndView.addObject("tipoVinculoNome", tipoVinculoObj.getNome());
        } else {
            // Redireciona para a tela de autenticação do Sigaa
            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(urlAutenticacao + "authz-server/oauth/authorize")
                    .queryParam("client_id", clientId)
                    .queryParam("response_type", "code")
                    .queryParam("redirect_uri", urlProcessarLogin + "/" + cpf + "/" + tipoVinculo);
            modelAndView = new ModelAndView(new RedirectView(builder.toUriString(), true));
        }

        return modelAndView;
    }

    /**
     * Vai para a tela de escolher o vínculo a ser cadastrado no AD. Se tiver apenas um vínculo, vai redireciona direto para o form de preencher os dados de cadastro
     */
    @SuppressWarnings("unchecked")
    @GetMapping("/escolher-vinculo/{cpf}/{tipoVinculo}")
    public ModelAndView escolherVinculo(HttpServletRequest request, @RequestParam(value = "voltar", required = false) boolean voltar,
                                        @PathVariable(value = "cpf", required = true) String cpf,
                                        @PathVariable(value = "tipoVinculo", required = true) String tipoVinculo,
                                        @RequestParam(value = "code", required = false) String code, Model modelo, RedirectAttributes ra) {
        HttpSession session = request.getSession(true);
        if (!voltar) {
            session.removeAttribute(LISTA_USUARIO_AD);
        }
        ModelAndView modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
        List<UsuarioAD> listausuarioAD = null;
        try {
            if (session.getAttribute(LISTA_USUARIO_AD) == null) {
                listausuarioAD = apiClient.carregarVinculosUsuarioAD(code, cpf, Integer.valueOf(tipoVinculo));
                listausuarioAD = usuarioADService.atualizarListausuarioADsAPIComInformacoesDoBanco(listausuarioAD);
            } else {
                listausuarioAD = (List<UsuarioAD>) session.getAttribute(LISTA_USUARIO_AD);
            }
            if (listausuarioAD.isEmpty()) {
                addMensagemLogout(ra, CodigoMensagem.NAO_EH_ALUNO);
                modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
            } else {
                UsuarioAD usuario = listausuarioAD.get(0);
                session.setAttribute(USUARIO_LOGADO, usuario.toUsuario());
                session.setAttribute(LISTA_USUARIO_AD, listausuarioAD);
                if (listausuarioAD.size() == 1) {
                    modelAndView = new ModelAndView(new RedirectView("/processar-escolher-vinculo", true));
                } else {
                    modelAndView = new ModelAndView(getPath() + "/escolher-vinculo");
                }
            }
        } catch (NegocioException e) {
            addMensagemLogout(ra, e.getMessage());
            modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
        }
        modelo.addAttribute("code", code);
        return modelAndView;
    }


    /**
     * Processamento que ocorre após a escolha do vínculo desejado para o cadastro, redirecionando para a tela de preencher os dados do cadastro
     */
    @GetMapping("/processar-escolher-vinculo")
    public ModelAndView processarEscolherVinculo(HttpServletRequest request,
                                                 @RequestParam(value = "usuarioADRadio", required = false) Integer index, Model modelo, RedirectAttributes ra) {
        ModelAndView modelAndView;
        HttpSession session = request.getSession(true);
        @SuppressWarnings("unchecked")
        List<UsuarioAD> listausuarioAD = (List<UsuarioAD>) session.getAttribute(LISTA_USUARIO_AD);
        if (listausuarioAD == null) {
            addMensagemLogout(ra, CodigoMensagem.ERRO_SESSAO);
            modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
        } else {
            UsuarioAD usuarioAD = listausuarioAD.get(index != null ? index : 0);
            try {
                usuarioAD = ldapApiClient.sincronizarSituacaoUsuarioAD(usuarioAD);
                modelo.addAttribute(USUARIO_AD, usuarioAD);
                if (usuarioAD.isSituacaoMatriculaValida()) {
                    modelAndView = verificarTipoCadastro(ra, usuarioAD);
                } else {
                    addMensagemLogout(ra, CodigoMensagem.SITUACAO_INVALIDA);
                    modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
                }
            } catch (NegocioException e) {
                addMensagemLogout(ra, e.getMessage());
                modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
            }
        }
        return modelAndView;
    }

    //O sistema verifica se o vínculo escolhido para cadastro permite o cadastro direto ou se redireciona para uma solicitação de cadastro, e redireciona para a página correta.
    private ModelAndView verificarTipoCadastro(RedirectAttributes ra, UsuarioAD usuarioAD) {
        ModelAndView modelAndView;
        if (usuarioAD.isPossuiVinculoIMD()) {// Se o usuarioAD possui um curso IMD, já direciona para a tela de
            modelAndView = new ModelAndView(getPath() + FORM_DADOS_CADASTRO);
            modelAndView.addObject(UNIDADE_LISTA, unidadeRepository.findAllByAtivoTrueOrderByNomeAsc());
            modelAndView.addObject(SETOR_LISTA, setorRepository.findAllByAtivoTrueOrderByNomeAsc());
        } else { // Se o usuarioAD não possui um curso IMD, é necessário que o usuarioAD adicione alguns dados comprobatórios como atestado de matrícula
            SolicitacaoCadastro sc = solicitacaoCadastroService.findSolicitacaoAtualByUsuarioADLogin(usuarioAD.getLogin());
            // Não é possível criar uma solicitação de matrícula se já existe uma
            if (sc != null && (sc.getStatus() == EnumStatusSolicitacao.AGUARDANDO || sc.getStatus() == EnumStatusSolicitacao.SOLICITADO)) {
                addMensagemLogout(ra, CodigoMensagem.SOLICITACAO_JA_EXISTE);
                modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
            } else { // Redireciona para o form de cadastrar o atestado de matrícula
                modelAndView = new ModelAndView(getPath() + "/form-solicitar-cadastro");
            }
        }
        return modelAndView;
    }


    /**
     * Finaliza o cadastro de um usuarioAD pelo cenário normal, em que o usuarioAD é
     * de um dos cursos elegíveis do IMD
     */
    @PostMapping("/processar-cadastro")
    public ModelAndView processarCadastro(@Valid UsuarioADDto usuarioAD, BindingResult br, @RequestParam(value = "setorNome", required = false) String setorNome,
                                          RedirectAttributes ra, Model model) {
        ModelAndView modelAndView;
        if (br.hasErrors()) {
            mensagemHelper.cuidado(model, CodigoMensagem.CAMPO_INVALIDO, br.getFieldErrors().get(0).getField());
            modelAndView = resultadoValidacaoProcessarcadastro(usuarioAD);
        } else {
            UsuarioAD usuarioADObj = usuarioADConverter.fromDto(usuarioAD);
            usuarioADObj.setTipoVinculo(tipoVinculoRepository.findById(usuarioAD.getTipoVinculoId()).orElse(null));
            try {
                usuarioADObj.setUnidade(unidadeRepository.findById(usuarioAD.getUnidadeId()).orElse(null));
                if (setorNome == null) {
                    if (usuarioAD.getSetorId() != null) {
                        Setor setor = setorRepository.findById(usuarioAD.getSetorId()).orElse(null);
                        usuarioADObj.setSetor(setor);
                        usuarioADObj.setSetorNome(setor != null ? setor.getNome() : "");
                    }
                } else {
                    usuarioADObj.setSetorNome(setorNome);
                }
                solicitacaoService.processarCadastro(usuarioADObj);
                modelAndView = new ModelAndView(getPath() + "/cadastro-finalizado");
                modelAndView.addObject(USUARIO_AD, usuarioADObj);
                mensagemHelper.sucesso(model, CodigoMensagem.USUARIO_CADASTRADO_SUCESSO);
            } catch (NegocioException e) {
                mensagemHelper.cuidado(model, e.getMessage(), e.getArgs());
                modelAndView = resultadoValidacaoProcessarcadastro(usuarioAD);
            }
        }
        return modelAndView;
    }

    private ModelAndView resultadoValidacaoProcessarcadastro(UsuarioADDto usuarioADDto) {
        ModelAndView modelAndView;
        modelAndView = new ModelAndView(getPath() + FORM_DADOS_CADASTRO);
        UsuarioAD usuarioAD = usuarioADConverter.fromDto(usuarioADDto);
        usuarioAD.setTipoVinculo(tipoVinculoRepository.findById(usuarioADDto.getTipoVinculoId()).orElse(null));
        modelAndView.addObject(USUARIO_AD, usuarioAD);
        modelAndView.addObject(UNIDADE_LISTA, unidadeRepository.findAllByAtivoTrueOrderByNomeAsc());
        modelAndView.addObject(SETOR_LISTA, setorRepository.findAllByAtivoTrueOrderByNomeAsc());
        return modelAndView;
    }

    /**
     * Envia uma solicitação de cadastro para o pessoal do suporte, que deverá
     * analisar o documento enviado e decidir pela aceitação ou não do cadastro
     */
    @PostMapping("/enviar-solicitacao-cadastro")
    public ModelAndView enviarSolicitacaoCadastro(HttpServletRequest request,
                                                  @RequestParam("documento-identidade") MultipartFile fileIdentidade, @RequestParam("documento-comprovante") MultipartFile fileComprovante,
                                                  @RequestParam(value = "observacao", required = false) String observacao, @Valid UsuarioADDto usuarioAD,
                                                  BindingResult br, RedirectAttributes ra, Model model, @RequestParam(name = "g-recaptcha-response", required = false) String captchaResponse) {
        ModelAndView modelAndView;
        if (br.hasErrors()) {
            modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
            addMensagemLogout(ra, CodigoMensagem.CAMPO_INVALIDO, "warning", br.getFieldErrors().get(0).getField());
        } else {
            try {
                UsuarioAD usuarioADObj = usuarioADConverter.fromDto(usuarioAD);
                usuarioADObj.setTipoVinculo(tipoVinculoRepository.findById(usuarioAD.getTipoVinculoId()).orElse(null));
                if (usuarioADObj.hasNotVinculoSigaa() && !recaptchaService.verifyCaptcha(captchaResponse)) {
                    throw new NegocioException(CodigoMensagem.CAPTCHA_INCORRETO);
                }
                solicitacaoCadastroService.criarSolicitacao(usuarioADObj, observacao, fileIdentidade, fileComprovante);
                modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
                addMensagemLogout(ra, CodigoMensagem.SOLICITACAO_ENVIADA, "info");
            } catch (NegocioException e) {
                addMensagemLogout(ra, e.getMessage(), "warning", e.getArgs());
                modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
            } catch (IOException e) {
                addMensagemLogout(ra, e.getMessage(), "warning", e.getMessage());
                modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
            }
        }
        return modelAndView;
    }

    /**
     * Avança o cadastro para a tela de preencher a senha, após autorização prévia
     * da DTI e recebimento do e-mail com o link de finalização
     */
    @GetMapping("/avancar-cadastro")
    public ModelAndView avancarCadastro(HttpServletRequest request, @RequestParam(value = "codigo", required = false) String codigo,
                                        RedirectAttributes ra, Model modelo) {
        request.getSession().setAttribute(LISTA_USUARIO_AD, new ArrayList<>());
        SolicitacaoCadastro solicitacaoCadastro = solicitacaoCadastroService.findByCodigo(codigo);
        ModelAndView modelAndView = null;
        if (solicitacaoCadastro == null) {
            addMensagemLogout(ra, CodigoMensagem.SOLICITACAO_NAO_EXISTE);
            modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
        } else {
            if (solicitacaoCadastro.getStatus() == EnumStatusSolicitacao.AGUARDANDO) {
                modelAndView = new ModelAndView(getPath() + FORM_DADOS_CADASTRO);
                modelAndView.addObject(UNIDADE_LISTA, unidadeRepository.findAllByAtivoTrueOrderByNomeAsc());
                modelAndView.addObject(SETOR_LISTA, setorRepository.findAllByAtivoTrueOrderByNomeAsc());
                try {
                    UsuarioAD usuarioAD = ldapApiClient.sincronizarSituacaoUsuarioAD(solicitacaoCadastro.getUsuarioAD());
                    if (usuarioAD.hasNotVinculoSigaa() && (usuarioAD.getLogin() == null || usuarioAD.getLogin().isBlank())) {
                        usuarioAD.setLogin(usuarioADService.gerarLogin(usuarioAD));
                    }

                    modelAndView.addObject(USUARIO_AD, usuarioAD);
                } catch (NegocioException e) {
                    addMensagemLogout(ra, e.getMessage());
                    modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
                }
            } else {
                modelAndView = new ModelAndView(new RedirectView(PROCESSAR_LOGOUT, true));
                addMensagemLogout(ra, CodigoMensagem.CODIGO_JA_UTILIZADO);
            }
        }
        return modelAndView;
    }

    public String getPath() {
        return "public/cadastro";
    }
}