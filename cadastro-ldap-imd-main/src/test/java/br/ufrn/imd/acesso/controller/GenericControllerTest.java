package br.ufrn.imd.acesso.controller;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.DadosConfiguracao;
import br.ufrn.imd.acesso.model.DadosRedefinirSenha;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.SolicitacaoCadastroUsuario;
import br.ufrn.imd.acesso.model.Setor;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.model.Unidade;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.imdevframe.helper.UsuarioHelper;
import br.ufrn.imd.imdevframe.model.Papel;
import br.ufrn.imd.imdevframe.model.Pessoa;
import br.ufrn.imd.imdevframe.model.Usuario;

public abstract class GenericControllerTest {
	
	@Autowired
	protected WebApplicationContext webApplicationContext;

	protected MockMvc mockMvc;

	@Autowired
	protected TestEntityManager testEntityManager;
	
	@Autowired
	protected UsuarioHelper usuarioHelper;  
	
	protected void initData() {
		Papel papel = new Papel();
		papel.setCodigo("ADMIN");
		papel.setDataCriacao(new Date());
		testEntityManager.persist(papel);
		
		Papel papelGestorParque = new Papel();
		papelGestorParque.setCodigo("GESTOR_PARQUE");
		papelGestorParque.setDataCriacao(new Date());
		testEntityManager.persist(papelGestorParque);
		
		setupTiposVinculo();
	}
	
	@AfterEach
	private final void tearDown() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_usuario_ad RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_usuario RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_pessoa RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_setor RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_unidade RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_papel RESTART WITH 1").executeUpdate();
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_tipo_vinculo RESTART WITH 1").executeUpdate();
		resetData();
		testEntityManager.clear();
	}
	
	protected void resetData() {
		
	}
	
	protected DadosRedefinirSenha criarDrs() {
		DadosRedefinirSenha drs = new DadosRedefinirSenha();
		drs.setCodigo("a0s9g9r7b8d76sdf9");
		drs.setRedefiniuSenha(false);
		drs.setLogin("pessoa.teste");
		drs.setDn("dn");
		drs.setEmail("mail@si.ufrn.br");
		return drs;
	}
	
	protected Usuario criarUsuario() throws ParseException {	
		// precisa inserir o usuário logado do banco para o classe usuario helper recuperar
		Usuario usuario = new Usuario();
		usuario.setLogin("usuario");
		usuario.setSenha("123456");
		//usuario.setAvatar(null);
		usuario.setPessoa(new Pessoa());
		usuario.getPessoa().setNome("Pessoa Teste");
		usuario.getPessoa().setDataNascimento(new SimpleDateFormat("yyyy-MM-dd").parse("1991-01-01"));
		usuario.getPessoa().setCpf("46721197006");
		return usuario;
	}
	
	protected SolicitacaoCadastroUsuario criarSolicitacaoCadastroUsuario(Integer id, EnumStatusSolicitacao status, Usuario usuario) {
		SolicitacaoCadastroUsuario scu = new SolicitacaoCadastroUsuario();
		scu.setId(id);
		scu.setCodigo("code");
		scu.setCaminho("caminho");
		scu.setStatus(status != null ? status : EnumStatusSolicitacao.SOLICITADO);
		scu.setUsuario(usuario);
		return scu;
	}
	
	protected DadosConfiguracao criarDadosConfiguracao() {
		DadosConfiguracao dc = new DadosConfiguracao();
		dc.setCaminho("dn/dados");
		dc.setDataExpiracao(new Date());
		return dc;
	}
	
	protected UsuarioAD criarUsuarioADProcessarCadastro() {
		UsuarioAD usuarioAD = criarDiscenteAtivoCursoIMD();
		usuarioAD.setCurso("BTI");
		usuarioAD.setNivel("G");
		usuarioAD.setIdCurso(1);
		usuarioAD.setCpf("31867897024");
		usuarioAD.setIdApi(1);
		usuarioAD.setEmail("mail@si.ufrn.br");
		usuarioAD.setSenha("123456qW!@");
		usuarioAD.setLogin("pessoa.teste");
		usuarioAD.setTipoVinculo(getTipoVinculoDiscente());
		return usuarioAD;
	}
	
	protected UsuarioAD criarDiscenteAtivoCursoIMD(){
		UsuarioAD usuario = new UsuarioAD();
		usuario.setCaminho("teste/imd");
		usuario.setNome("Pessoa Teste");
		usuario.setIdCurso(1);
		usuario.setLogin("pessoa.teste");
		usuario.setPossuiVinculoIMD(true);
		usuario.setTipoVinculo(getTipoVinculoDiscente());
		usuario.setMatricula("2011111111");
		usuario.setSetor(null);
		usuario.setUnidade(testEntityManager.find(Unidade.class, 1));
		return usuario;
	}

	protected UsuarioAD criarServidor() {
		UsuarioAD servidor = new UsuarioAD();
		servidor.setCpf("000.000.000-01");
		servidor.setLogin("login-servidor");
		servidor.setNome("Servidor Teste");
		servidor.setMatricula("20001003");
		servidor.setEmail("mail@mail.com");
		servidor.setTipoVinculo(getTipoVinculoServidor());
		servidor.setCargo("Técnico de TI");

		Unidade unidade = criarUnidade();
		testEntityManager.persist(unidade);

		Setor setor = new Setor();
		setor.setNome("DTI");
		setor.setCaminho("IMD/CIVT/DTI");
		servidor.setSetor(setor);
		servidor.setUnidade(unidade);
		testEntityManager.persist(setor);
		return servidor;
	}
	
	protected UsuarioAD criarDiscenteAtivoCursoIMD(String cpf) {
		UsuarioAD uad = criarDiscenteAtivoCursoIMD();
		uad.setCpf(cpf);
		return uad;
	}
	
	protected Unidade criarUnidade() {
		Unidade unidade = new Unidade();
		unidade.setCaminho("caminho/imd");
		unidade.setNome("IMD");
		return unidade;
	}
	
	protected UsuarioAD transformarEmUsuarioExterno(UsuarioAD usuarioAD) {
		usuarioAD.setTipoVinculo(getTipoVinculoUsuarioExterno());
		usuarioAD.setLogin(null);
		usuarioAD.setCurso(null);
		usuarioAD.setIdCurso(null);
		usuarioAD.setNivel(null);
		usuarioAD.setIdApi(null);
		return usuarioAD;
	}
	
	protected SolicitacaoCadastro criarSolicitacaoCadastro(UsuarioAD usuario) {
		SolicitacaoCadastro sc = new SolicitacaoCadastro();
		sc.setUsuarioAD(usuario);
		sc.setStatus(EnumStatusSolicitacao.SOLICITADO);
		return sc;
	}
	
	protected SolicitacaoCadastroUsuario criarSolicitacaoCadastroUsuario(Usuario usuario) {
		SolicitacaoCadastroUsuario sc = new SolicitacaoCadastroUsuario();
		sc.setUsuario(usuario);
		sc.setStatus(EnumStatusSolicitacao.SOLICITADO);
		return sc;
	}
	
	protected void setupTiposVinculo() {
		TipoVinculo tipoVinculo = new TipoVinculo();
		tipoVinculo.setNome("Empresa");
		tipoVinculo.setCaminho("IMD/UNIDADES/EMPRESA");
		tipoVinculo.setGrupo("GRP_EMPRESAS");
		tipoVinculo.setTipoUsuario(EnumTipoUsuario.EMPRESA);
		testEntityManager.persist(tipoVinculo);
		
		tipoVinculo = new TipoVinculo();
		tipoVinculo.setNome("Usuário Externo");
		tipoVinculo.setCaminho("IMD/UNIDADES/EXTERNO");
		tipoVinculo.setGrupo("GRP_EXTERNOS");
		tipoVinculo.setTipoUsuario(EnumTipoUsuario.USUARIO_EXTERNO);
		testEntityManager.persist(tipoVinculo);
		
		tipoVinculo = new TipoVinculo();
		tipoVinculo.setNome("Discente");
		tipoVinculo.setGrupo("GRP_DISCENTES");
		tipoVinculo.setTipoUsuario(EnumTipoUsuario.DISCENTE);
		testEntityManager.persist(tipoVinculo);
		
		tipoVinculo = new TipoVinculo();
		tipoVinculo.setNome("Servidor");
		tipoVinculo.setGrupo("GRP_SERVIDORES");
		tipoVinculo.setTipoUsuario(EnumTipoUsuario.SERVIDOR);
		testEntityManager.persist(tipoVinculo);
		
	}
	
	protected TipoVinculo getTipoVinculoEmpresa(){
		return (TipoVinculo) testEntityManager.getEntityManager().createQuery("from TipoVinculo where nome = 'Empresa'").getSingleResult();
	}
	
	protected TipoVinculo getTipoVinculoDiscente(){
		return (TipoVinculo) testEntityManager.getEntityManager().createQuery("from TipoVinculo where nome = 'Discente'").getSingleResult();
	}
	
	protected TipoVinculo getTipoVinculoServidor(){
		return (TipoVinculo) testEntityManager.getEntityManager().createQuery("from TipoVinculo where nome = 'Servidor'").getSingleResult();
	}
	
	protected TipoVinculo getTipoVinculoUsuarioExterno(){
		return (TipoVinculo) testEntityManager.getEntityManager().createQuery("from TipoVinculo where nome = 'Usuário Externo'").getSingleResult();
	}
}
