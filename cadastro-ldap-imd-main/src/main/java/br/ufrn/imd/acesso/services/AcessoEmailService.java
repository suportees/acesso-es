package br.ufrn.imd.acesso.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import br.ufrn.imd.acesso.model.DadosRedefinirSenha;
import br.ufrn.imd.acesso.model.Problema;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.SolicitacaoCadastroUsuario;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.utils.CustomContext;
import br.ufrn.imd.imdevframe.mail.client.MailBuilder;
import br.ufrn.imd.imdevframe.mail.client.MailClient;
import br.ufrn.imd.imdevframe.mail.dtos.MailDto;

/**
 * Service que define os métodos para envio de e-mails
 * @author Augusto
 *
 */
@Component
public class AcessoEmailService{
	
	@Autowired
	private TemplateEngine templateEngine;

	@Value("${emailEquipe}" )
	private String emailEquipe;
	
	@Value("${urlSistema}" )
	private String urlSistema;

	@Value("${app.logo}")
	String appLogo;
	
	@Autowired
	private MailClient client;
	
	private static final String NOME_SISTEMA = "Acesso IMD";

	public void enviarEmailSolicitacaoCadastro(SolicitacaoCadastro solicitacaoCadastro) {
		// E-mail para solicitante
		Context ctx = CustomContext.getContext();
		ctx.setVariable("usuarioAD", solicitacaoCadastro.getUsuarioAD());
		ctx.setVariable("nomeDestinatario", solicitacaoCadastro.getUsuarioAD().getNome());
		String conteudo = templateEngine.process("email/modelo/solicitacao-cadastro-usuario", ctx);
		
		MailDto mailDto = new MailBuilder(solicitacaoCadastro.getUsuarioAD().getEmail(), "Solicitação de cadastro", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);
		
		// E-mail para equipe
		ctx.removeVariable("nomeDestinatario");
		ctx.setVariable("observacao", solicitacaoCadastro.getObservacao());
		conteudo = templateEngine.process("email/modelo/solicitacao-cadastro", ctx);

		mailDto = new MailBuilder(emailEquipe, "Solicitação de cadastro de usuário", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);
	} 
	
	
	
	public void enviarEmailRedefinirSenha(DadosRedefinirSenha drs) {
		Context ctx = CustomContext.getContext();
		ctx.setVariable("dadosRedefinirSenha", drs);
		String conteudo = templateEngine.process("email/modelo/redefinir-senha", ctx);

		MailDto mailDto = new MailBuilder(drs.getEmail(), "Redefinir Senha", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).setUrgent(true).build();
		client.send(mailDto);
	}
	
	public void enviarEmailReportarProblema(Problema problema) {
		Context ctx = CustomContext.getContext();
		ctx.setVariable("problema", problema);
		String conteudo = templateEngine.process("email/modelo/problema-reportado", ctx);
		MailDto mailDto = new MailBuilder(emailEquipe, "Problema reportado", problema.getTitulo(), conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);
	}
	
	public void enviarEmailAceitarSolicitacaoCadastro(SolicitacaoCadastro sc) {
		Context ctx = CustomContext.getContext();
		ctx.setVariable("nomeDestinatario", sc.getUsuarioAD().getNome());
		ctx.setVariable("codigo", sc.getCodigo());
		String conteudo = templateEngine.process("email/modelo/solicitacao-aprovada", ctx);
		
		MailDto mailDto = new MailBuilder(sc.getUsuarioAD().getEmail(), "Solicitação aprovada", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).setUrgent(true).build();
		client.send(mailDto);
	}

	public void enviarEmailRejeitarSolicitacaoCadastro(SolicitacaoCadastro sc) {
		String motivo = !sc.getMotivoRejeicao().isEmpty() ? "<br><p><strong>Motivo da rejeição</strong>: " + sc.getMotivoRejeicao().replace("\\n", "<br>") + "</p>" : "";
		String corpo = "" + 
						"<p>Sua solicitação de cadastro para utilização dos serviços de TI do IMD foi <strong>rejeitada</strong>.</p>" +
						motivo +
						"<br>" +
						"<p>Caso necessite de maiores informações, entre em contato com nosso suporte técnico.</p>";
		Context ctx = CustomContext.getContext();
		ctx.setVariable("nomeDestinatario", sc.getUsuarioAD().getNome());
		ctx.setVariable("msg", corpo);
		String conteudo = templateEngine.process("email/modelo/default", ctx);
		
		MailDto mailDto = new MailBuilder(sc.getUsuarioAD().getEmail(), "Solicitação rejeitada", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);
	}
	
	
	public void enviarEmailFinalizarCadastro(UsuarioAD usuarioAD) {
		Context ctx = CustomContext.getContext();
		ctx.setVariable("usuarioAD", usuarioAD);
		ctx.setVariable("nomeDestinatario", usuarioAD.getNome());
		String conteudo = templateEngine.process("email/modelo/finalizar-cadastro", ctx);

		MailDto mailDto = new MailBuilder(usuarioAD.getEmail(), "Seu cadastro foi realizado", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);
	}
	
	
	
	/* Emails para solicitações Usuario Admin*/
	public void enviarEmailSolicitacaoCadastroUsuario(SolicitacaoCadastroUsuario solicitacaoCadastroUsuario) {
		// E-mail para solicitante
		Context ctx = CustomContext.getContext();
		ctx.setVariable("usuario", solicitacaoCadastroUsuario.getUsuario());
		ctx.setVariable("nomeDestinatario", solicitacaoCadastroUsuario.getUsuario().getPessoa().getNome());
		String conteudo = templateEngine.process("email/modelo/solicitacao-cadastro-admin-usuario", ctx);

		MailDto mailDto = new MailBuilder(solicitacaoCadastroUsuario.getUsuario().getPessoa().getEmail(), "Solicitação de cadastro para administrador", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);

		// E-mail para equipe
		ctx.removeVariable("nomeDestinatario");
		conteudo = templateEngine.process("email/modelo/solicitacao-cadastro-admin", ctx);

		mailDto = new MailBuilder(emailEquipe, "Solicitação de cadastro para administrador", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);
	}
	
	public void enviarEmailAceitarSolicitacaoCadastroUsuario(SolicitacaoCadastroUsuario sc) {
		Context ctx = CustomContext.getContext();
		ctx.setVariable("nomeDestinatario", sc.getUsuario().getPessoa().getNome());
		ctx.setVariable("codigo", sc.getCodigo());
		String conteudo = templateEngine.process("email/modelo/cadastro-admin-aprovado", ctx);

		MailDto mailDto = new MailBuilder(sc.getUsuario().getPessoa().getEmail(), "Solicitação aprovada", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).setUrgent(true).build();
		client.send(mailDto);
	}
	
	
	public void enviarEmailRejeitarSolicitacaoCadastroUsuario(SolicitacaoCadastroUsuario sc) {
		Context ctx = CustomContext.getContext();
		String corpo = "<p>Sua solicitação de cadastro para administrador foi <strong>rejeitada</strong>. Caso necessite de maiores informações, por favor entre em contato com nosso suporte técnico.</p>";
		ctx.setVariable("nomeDestinatario", sc.getUsuario().getPessoa().getNome());
		ctx.setVariable("msg", corpo);
		String conteudo = templateEngine.process("email/modelo/default", ctx);
		MailDto mailDto = new MailBuilder(sc.getUsuario().getPessoa().getEmail(), "Solicitação para administrador rejeitada", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);
	}
	
	public void enviarEmailFinalizarCadastroUsuario(SolicitacaoCadastroUsuario sc) {			
		Context ctx = CustomContext.getContext();
		ctx.setVariable("nomeDestinatario", sc.getUsuario().getPessoa().getNome());
		ctx.setVariable("login", sc.getUsuario().getLogin());
		String conteudo = templateEngine.process("email/modelo/cadastro-admin-realizado", ctx);

		MailDto mailDto = new MailBuilder(sc.getUsuario().getPessoa().getEmail(), "Cadastro de administrador realizado", conteudo, NOME_SISTEMA).setApplicationIcon(appLogo).build();
		client.send(mailDto);
	}
	
	
}
