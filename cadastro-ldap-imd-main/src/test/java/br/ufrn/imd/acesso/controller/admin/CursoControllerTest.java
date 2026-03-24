package br.ufrn.imd.acesso.controller.admin;

import java.util.ArrayList;
import java.util.List;

import jakarta.transaction.Transactional;

import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.services.AcessoEmailService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureTestEntityManager;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.TestPropertySource;

import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.model.Mensagem;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = { AuthenticationTestConfig.class })
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
@TestPropertySource(properties = { "classpath:application.properties", "classpath:global.properties" })
class CursoControllerTest extends GenericControllerTest {

	@InjectMocks
	private SetorController setorController;

	@MockBean
	private LdapAPIClient ldapApiClient;

	@MockBean
	private SinfoAPIClient apiClient;

	@MockBean
	private AcessoEmailService emailService;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
				.apply(SecurityMockMvcConfigurers.springSecurity()).build();
		initData();
	}

	@AfterEach
	void tearDown() {
		testEntityManager.getEntityManager().createNativeQuery("ALTER SEQUENCE public.id_seq_curso RESTART WITH 1").executeUpdate();
	}

	// =========================================================================
	// Testes em ativarCurso (//curso/ativar)
	// =========================================================================

	@Test
	@DisplayName("Ao ativar um curso, espera-se que o mesmo seja salvo. Se tiver solicitação de cadastro pendente do curso em questão, espera-se que a mesma seja rejeitada pra que o usuário faça uma nova, mas as outras fiquem intactas")
	void ativarCursoTest() throws Exception {
		String id = "1";
		String nome = "BTI";
		String nivel = "G";
		String caminho = "dn";

		//Solicitação pendente do curso(deve ser rejeitada, assim o usuário receberá um email indicando que poderá fazer um novo cadastro pelo fluxo dos cursos aprovados)
		SolicitacaoCadastro sc = new SolicitacaoCadastro();
		UsuarioAD usuario = criarDiscenteAtivoCursoIMD();
		usuario.setIdCurso(1);
		usuario.setCurso("BTI");
		usuario = testEntityManager.persistAndFlush(usuario);
		sc.setUsuarioAD(usuario);
		sc.setStatus(EnumStatusSolicitacao.SOLICITADO);
		testEntityManager.persistAndFlush(sc);

		//Solicitação já aprovada de usuário do curso(não deve ser impactada)
		SolicitacaoCadastro sc2 = new SolicitacaoCadastro();
		UsuarioAD usuario2 = criarDiscenteAtivoCursoIMD();
		usuario2.setIdCurso(1);
		usuario2.setCurso("BTI");
		usuario2 = testEntityManager.persistAndFlush(usuario2);
		sc2.setUsuarioAD(usuario2);
		sc2.setStatus(EnumStatusSolicitacao.FINALIZADO);
		testEntityManager.persistAndFlush(sc2);

		//Solicitação pendente de outro curso(não deve ser impactada)
		SolicitacaoCadastro sc3 = new SolicitacaoCadastro();
		UsuarioAD usuario3= criarDiscenteAtivoCursoIMD();
		usuario3.setIdCurso(2);
		usuario3.setCurso("Curso Técnico");
		usuario3 = testEntityManager.persistAndFlush(usuario3);
		sc3.setUsuarioAD(usuario3);
		sc3.setStatus(EnumStatusSolicitacao.SOLICITADO);
		testEntityManager.persistAndFlush(sc3);

		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.post("/admin/curso/ativar").param("id", id).param("nome", nome)
						.param("nivel", nivel).param("caminho", caminho)
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/curso/listar")).andReturn();

		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");

		Curso curso = testEntityManager.find(Curso.class, 1);
		Assertions.assertEquals(1, curso.getIdSinfo());
		Assertions.assertEquals("BTI", curso.getNome());
		Assertions.assertEquals("G", curso.getNivel());
		Assertions.assertEquals("dn", curso.getCaminho());
		Assertions.assertEquals("success", msg.getTipo());

		sc = testEntityManager.find(SolicitacaoCadastro.class, 1);
		Assertions.assertEquals(EnumStatusSolicitacao.REJEITADO, sc.getStatus());
		sc2 = testEntityManager.find(SolicitacaoCadastro.class, 2);
		Assertions.assertEquals(EnumStatusSolicitacao.FINALIZADO, sc2.getStatus());
		sc3 = testEntityManager.find(SolicitacaoCadastro.class, 3);
		Assertions.assertEquals(EnumStatusSolicitacao.SOLICITADO, sc3.getStatus());
	}

	@Test
	@DisplayName("quando o validarCaminho dá erro, espera-se que uma negocioexception seja lançada e que vá para a tela de erro")
	void ativarCursoNETest() throws Exception {
		String id = "1";
		String nome = "BTI";
		String nivel = "G";
		String caminho = "dn";
		Mockito.doThrow(new NegocioException(CodigoMensagem.ERRO_OPERACAO)).when(ldapApiClient).criarUO(caminho);
		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.post("/admin/curso/ativar").param("id", id).param("nome", nome)
						.param("nivel", nivel).param("caminho", caminho)
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/curso/listar")).andReturn();

		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Curso curso = testEntityManager.find(Curso.class, 1);
		Assertions.assertNull(curso);
		Assertions.assertEquals("danger", msg.getTipo());
	}
	
	@Test
	@DisplayName("Ao editar um curso, espera-se que o mesmo seja editado e o caminho dele seja alterado")
	void editarCursoTest() throws Exception {
		String id = "1";
		String caminho = "novodn";
		testEntityManager.persist(criarCurso());
		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.post("/admin/curso/ativar")
						.param("id", id).param("nome", "BTI")
						.param("nivel", "G")
						.param("caminho", caminho)
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/curso/listar")).andReturn();

		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");

		Curso curso = testEntityManager.find(Curso.class, 1);
		Assertions.assertEquals(1, curso.getIdSinfo());
		Assertions.assertEquals("BTI", curso.getNome());
		Assertions.assertEquals("G", curso.getNivel());
		Assertions.assertEquals("novodn", curso.getCaminho());
		Assertions.assertEquals("success", msg.getTipo());
	}

	Curso criarCurso() {
		Curso curso = new Curso();
		curso.setNivel("G");
		curso.setCaminho("dn");
		curso.setNome("BTI");
		curso.setIdSinfo(1);
		return curso;
	}

	Curso criarCurso(String nome, String nivel, Integer idSinfo) {
		Curso curso = new Curso();
		curso.setNivel(nivel);
		curso.setNome(nome);
		curso.setIdSinfo(idSinfo);
		return curso;
	}

	// =========================================================================
	// Testes em listar (/curso/listar)
	// =========================================================================

	@Test
	@DisplayName("Ao listar os cursos, espera-se que seja buscado os cursos da base de dados da SINFO")
	void cursoListarTest() throws Exception {
		List<Curso> cursosSinfo = new ArrayList<>();
		cursosSinfo.add(criarCurso("BTI", "G", 1));
		cursosSinfo.add(criarCurso("Curso Técnico", "T", 2));
		cursosSinfo.add(criarCurso("Engenharia de Software", "G", 3));

		Mockito.when(apiClient.listarSincronizado()).thenReturn(cursosSinfo);
		@SuppressWarnings("unchecked")
		List<Curso> response = (List<Curso>) mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/curso/listar")
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("/admin/curso/listar")).andReturn().getModelAndView()
				.getModelMap().get("cursoLista");

		Assertions.assertEquals(1, response.get(0).getIdSinfo());
		Assertions.assertEquals("G", response.get(0).getNivel());
		Assertions.assertEquals("BTI", response.get(0).getNome());
		Assertions.assertEquals("Curso Técnico", response.get(1).getNome());
		Assertions.assertEquals("Engenharia de Software", response.get(2).getNome());
		Assertions.assertFalse(response.get(0).isSelecionado());
		Assertions.assertFalse(response.get(1).isSelecionado());
		Assertions.assertFalse(response.get(2).isSelecionado());
	}

	@Test
	@DisplayName("Ao listar os cursos, espera-se que seja buscado os cursos da base de dados da SINFO e que os cursos que já tenham no banco sejam exibidos como tal")
	void cursoListarSincronizarTest() throws Exception {
		List<Curso> cursosSinfo = new ArrayList<>();
		cursosSinfo.add(criarCurso("BTI", "G", 1));
		cursosSinfo.add(criarCurso("Curso Técnico", "T", 2));
		cursosSinfo.add(criarCurso("Engenharia de Software", "G", 3));

		cursosSinfo.get(0).setCaminho("dn/bti");
		cursosSinfo.get(1).setCaminho("dn/tecnico");
		cursosSinfo.get(2).setCaminho("dn/engsoft");

		Curso engSoft = criarCurso("Engenharia de Software", "G", 3);
		engSoft.setCaminho("dn/engsoft");
		testEntityManager.persist(engSoft);
		Curso tecnico = criarCurso("Curso Técnico", "T", 2);
		tecnico.setCaminho("dn/tecnico");
		testEntityManager.persist(tecnico);

		Mockito.when(apiClient.listarSincronizado()).thenReturn(cursosSinfo);
		@SuppressWarnings("unchecked")
		List<Curso> response = (List<Curso>) mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/curso/listar")
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.view().name("/admin/curso/listar")).andReturn().getModelAndView()
				.getModelMap().get("cursoLista");

		Assertions.assertEquals(1, response.get(0).getIdSinfo());
		Assertions.assertEquals("G", response.get(0).getNivel());
		Assertions.assertEquals("BTI", response.get(0).getNome());
		Assertions.assertEquals("Curso Técnico", response.get(1).getNome());
		Assertions.assertEquals("dn/tecnico", response.get(1).getCaminho());
		Assertions.assertEquals("Engenharia de Software", response.get(2).getNome());
		Assertions.assertEquals("dn/engsoft", response.get(2).getCaminho());

	}

	// =========================================================================
	// Testes em desativarCurso (/curso/desativar)
	// =========================================================================

	@Test
	@DisplayName("Ao desativar um curso, espera-se que o mesmo seja removido do banco")
	void desativarCursoTest() throws Exception {
		testEntityManager.persist(criarCurso());
		testEntityManager.getEntityManager().createQuery("from Curso").getResultList();
		MvcResult mvcResult = mockMvc
				.perform(MockMvcRequestBuilders.get("/admin/curso/desativar").param("id", "1")
						.with(SecurityMockMvcRequestPostProcessors.csrf())
						.with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
				.andExpect(MockMvcResultMatchers.redirectedUrl("/admin/curso/listar")).andReturn();
		Assertions.assertEquals(0,
				testEntityManager.getEntityManager().createQuery("from Curso").getResultList().size());
		Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
		Assertions.assertEquals("success", msg.getTipo());
	}

}
