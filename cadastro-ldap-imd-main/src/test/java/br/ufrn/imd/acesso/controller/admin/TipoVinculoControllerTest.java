package br.ufrn.imd.acesso.controller.admin;

import br.ufrn.imd.acesso.controller.AuthenticationTestConfig;
import br.ufrn.imd.acesso.controller.GenericControllerTest;
import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.TipoVinculo;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.imdevframe.model.Mensagem;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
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
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import jakarta.transaction.Transactional;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = {AuthenticationTestConfig.class})
@AutoConfigureMockMvc
@AutoConfigureTestEntityManager
@Transactional
@TestPropertySource(properties = {"classpath:application.properties", "classpath:global.properties"})
class TipoVinculoControllerTest extends GenericControllerTest{

    @MockBean
    private LdapAPIClient ldapApiClient;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(SecurityMockMvcConfigurers.springSecurity()).build();
        initData();
    }
    
    //=========================================================================
    //Testes em form (/admin/tipoVinculoExterno/form)
    //=========================================================================

    @Test
    @DisplayName("Retorna um form para criar ou editar um tipo de vínculo externo")
    void formTipoVinculoExternoTest() throws Exception {

        mockMvc.perform(MockMvcRequestBuilders.get("/admin/tipoVinculo/form")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
                .andExpect(MockMvcResultMatchers.view().name("admin/tipoVinculo/form"))
                .andExpect(model().attributeExists("tipoVinculo"))
                .andDo(MockMvcResultHandlers.print());
    }


    //=========================================================================
    //Testes em salvar (/admin/tipoVinculo)
    //=========================================================================

    @Test
    @DisplayName("Salva um novo tipo de vínculo externo que não é uma empresa e retorna a listagem de vínculos externos")
    void salvartipoVinculoTest() throws Exception {
        TipoVinculo ve = getTipoVinculoUsuarioExterno();
        Integer id = ve.getId();
        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders.post("/admin/tipoVinculo/salvar")
                        .param("nome", "New Tipo Vinculo Externo")
                        .param("caminho", ve.getCaminho())
                        .param("grupo", ve.getGrupo())
                        .param("tipoUsuario", "USUARIO_EXTERNO")
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
                .andExpect(MockMvcResultMatchers.redirectedUrl("/admin/tipoVinculo/listar"))
                .andReturn();


        Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
        Assertions.assertEquals("success", msg.getTipo());

        TipoVinculo tve = (TipoVinculo) testEntityManager.getEntityManager().createQuery("from TipoVinculo where nome = 'New Tipo Vinculo Externo'").getSingleResult();
        Assertions.assertEquals(EnumTipoUsuario.USUARIO_EXTERNO, tve.getTipoUsuario());
        Assertions.assertEquals("IMD/UNIDADES/EXTERNO", tve.getCaminho());
        //Vê se o ID é diferente para garantir que salvou um novo
        Assertions.assertNotEquals(id, tve.getId());
    }

    @Test
    @DisplayName("Salva um novo tipo de vínculo externo que é uma empresa e retorna a listagem de vínculos externos")
    void salvartipoVinculoEmpresaTest() throws Exception {

        TipoVinculo ve = getTipoVinculoEmpresa();
        MvcResult mvcResult =   mockMvc.perform(MockMvcRequestBuilders.post("/admin/tipoVinculo/salvar")
                        .param("nome", "Empresa Nova")
                        .param("caminho", ve.getCaminho())
                        .param("grupo", ve.getGrupo())
                        .param("tipoUsuario", ve.getTipoUsuario().name())
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
                .andExpect(MockMvcResultMatchers.redirectedUrl("/admin/tipoVinculo/listar"))
                .andReturn();


        Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
        Assertions.assertEquals("success", msg.getTipo());
        TipoVinculo tve = (TipoVinculo) testEntityManager.getEntityManager().createQuery("from TipoVinculo where nome = 'Empresa Nova'").getSingleResult();

        Assertions.assertEquals("IMD/UNIDADES/EMPRESA", tve.getCaminho());
        Mockito.verify(ldapApiClient, Mockito.times(1)).criarUO("IMD/UNIDADES/EMPRESA");
    }

    @Test
    @DisplayName("Ao editar um tipo de vínculo para o nome = vinculo-test e grupo = GRP_TEST, espera-se que essas informações sejam editadas")
    void salvarEdicaotipoVinculoTest() throws Exception {
        TipoVinculo ve = getTipoVinculoUsuarioExterno();
        testEntityManager.persist(ve);

        MvcResult mvcResult =   mockMvc.perform(MockMvcRequestBuilders.post("/admin/tipoVinculo/salvar")
                        .param("id", ve.getId()+"")
                        .param("nome", "vinculo-test")
                        .param("grupo", "GRP_TEST")
                        .param("tipoUsuario", ve.getTipoUsuario().name())
                        .param("caminho", "IMD/CAMINHO")

                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
                .andExpect(MockMvcResultMatchers.redirectedUrl("/admin/tipoVinculo/listar"))
                .andReturn();

        Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
        Assertions.assertEquals("success", msg.getTipo());

        TipoVinculo tve = testEntityManager.find(TipoVinculo.class, ve.getId());
        Assertions.assertEquals("vinculo-test", tve.getNome());
        Assertions.assertEquals("GRP_TEST", tve.getGrupo());
        Assertions.assertEquals("IMD/CAMINHO", tve.getCaminho());
        Mockito.verify(ldapApiClient, Mockito.times(1)).criarUO("IMD/CAMINHO");
    }

    @Test
    @DisplayName("Ao editar um tipo de vínculo para o nome = vinculo-test, dado que o tipo de vínculo seja de servidor ou discente, espera-se que eles sejam editados mas que não se tente criar a OU")
    void salvarEdicaotipoVinculoDiscenteServidorTest() throws Exception {
        TipoVinculo ve = getTipoVinculoDiscente();
        testEntityManager.persist(ve);

        MvcResult mvcResult =   mockMvc.perform(MockMvcRequestBuilders.post("/admin/tipoVinculo/salvar")
                        .param("id", ve.getId()+"")
                        .param("nome", "vinculo-test")
                        .param("grupo", "GRP_TEST")
                        .param("tipoUsuario", ve.getTipoUsuario().name())
                        .with(SecurityMockMvcRequestPostProcessors.csrf())
                        .with(SecurityMockMvcRequestPostProcessors.user(AuthenticationTestConfig.getAdminUser())))
                .andExpect(MockMvcResultMatchers.redirectedUrl("/admin/tipoVinculo/listar"))
                .andReturn();

        Mensagem msg = (Mensagem) mvcResult.getFlashMap().get("layoutMensagem");
        Assertions.assertEquals("success", msg.getTipo());

        TipoVinculo tve = testEntityManager.find(TipoVinculo.class, ve.getId());
        Assertions.assertEquals("vinculo-test", tve.getNome());
        Assertions.assertNull(tve.getCaminho());
        Assertions.assertEquals("GRP_TEST", tve.getGrupo());
        Mockito.verify(ldapApiClient, Mockito.never()).criarUO(Mockito.any());
    }
}

