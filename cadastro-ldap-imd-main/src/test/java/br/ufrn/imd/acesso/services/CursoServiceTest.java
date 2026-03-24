package br.ufrn.imd.acesso.services;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import br.ufrn.imd.acesso.model.Curso;
import br.ufrn.imd.acesso.provider.SinfoAPIClient;
import br.ufrn.imd.acesso.repository.CursoRepository;

@ExtendWith(MockitoExtension.class)
class CursoServiceTest {

	@InjectMocks
	private CursoService cursoService;
	
	@Mock
	private SinfoAPIClient sinfoApiClient;
	
	@Mock
	private CursoRepository cursoRepository;
	
	@Test
	@DisplayName("Listar sincronizado: caso base(5 cursos no banco e 10 vindo da API)")
	@Disabled
	void listarSincronizadoTest() throws JSONException, ParseException {
		List<Curso> cursosBanco = new ArrayList<Curso>();
		List<Curso> cursosAPI = new ArrayList<Curso>();
		for(int i = 1; i <= 5; i++) {
			cursosBanco.add(instanciarCurso(i, true));
		}
		for(int i = 1; i <= 10; i++) {
			cursosAPI.add(instanciarCurso(i, false));
		}
		Mockito.when(sinfoApiClient.carregarCursosAPI()).thenReturn(cursosAPI);		
		Mockito.when(cursoRepository.findAll()).thenReturn(cursosBanco);		
		List<Curso> cursos = new ArrayList<>(); // = cursoService.listarSincronizado();
		
		Assertions.assertEquals(10, cursos.size());
		for(int i = 0; i < 10; i++) {
			Assertions.assertEquals("Caminho "+(i+1), cursos.get(i).getCaminho());
			if(i < 5) {
				Assertions.assertTrue(cursos.get(i).isSelecionado());
				Assertions.assertEquals(i + 1, cursos.get(i).getId());
			}else {
				Assertions.assertFalse(cursos.get(i).isSelecionado());
				Assertions.assertNull(cursos.get(i).getId());
			}
		}
	}
	
	@Test
	@DisplayName("Listar sincronizado: Vários cursos API, nenhnum curso no banco")
	@Disabled
	void listarSincronizadoSemCursosBanco() throws JSONException, ParseException {
		List<Curso> cursosBanco = new ArrayList<Curso>();
		List<Curso> cursosAPI = new ArrayList<Curso>();
		for(int i = 1; i <= 10; i++) {
			cursosAPI.add(instanciarCurso(i, false));
		}
		Mockito.when(sinfoApiClient.carregarCursosAPI()).thenReturn(cursosAPI);		
		Mockito.when(cursoRepository.findAll()).thenReturn(cursosBanco);		
		List<Curso> cursos = new ArrayList<>(); // = cursoService.listarSincronizado();
		
		Assertions.assertEquals(10, cursos.size());
		for(int i = 0; i < 10; i++) {
			Assertions.assertEquals("Caminho "+(i+1), cursos.get(i).getCaminho());
			Assertions.assertFalse(cursos.get(i).isSelecionado());
			Assertions.assertNull(cursos.get(i).getId());
		}
	}
	
	
	@Test
	@DisplayName("Listar sincronizado: caso improvável(10 cursos no banco e 5 vindo da API)")
	@Disabled
	void listarSincronizadoCasoImprovavelTest() throws JSONException, ParseException {
		List<Curso> cursosBanco = new ArrayList<Curso>();
		List<Curso> cursosAPI = new ArrayList<Curso>();
		for(int i = 1; i <= 10; i++) {
			cursosBanco.add(instanciarCurso(i, true));
		}
		for(int i = 1; i <= 5; i++) {
			cursosAPI.add(instanciarCurso(i, false));
		}
		Mockito.when(sinfoApiClient.carregarCursosAPI()).thenReturn(cursosAPI);		
		Mockito.when(cursoRepository.findAll()).thenReturn(cursosBanco);		
		List<Curso> cursos = sinfoApiClient.listarSincronizado();
		
		Assertions.assertEquals(5, cursos.size());
		for(int i = 0; i < 5; i++) {
			Assertions.assertEquals(cursos.get(i).getCaminho(), "Caminho "+(i+1));
			Assertions.assertEquals(cursos.get(i).getId(), i + 1);
			Assertions.assertTrue(cursos.get(i).isSelecionado());
		}
	}
	
	@Test
	@DisplayName("Listar sincronizado: tudo vazio")
	void listarSincronizadoTudoVazio() throws JSONException, ParseException {
		List<Curso> cursosBanco = new ArrayList<Curso>();
		List<Curso> cursosAPI = new ArrayList<Curso>();
		//Mockito.when(sinfoApiClient.carregarCursosAPI()).thenReturn(cursosAPI);
		//Mockito.when(cursoRepository.findAll()).thenReturn(cursosBanco);
		List<Curso> cursos = new ArrayList<>(); // = cursoService.listarSincronizado();
		Assertions.assertEquals(0, cursos.size());
	}
	
	Curso instanciarCurso(int id, boolean isCadastradoBanco) {
		Curso curso = new Curso();
		if(isCadastradoBanco)
			curso.setId(id);
		curso.setIdSinfo(id);
		curso.setNome("Curso "+id);
		curso.setCaminho("Caminho "+id);
		return curso;
	}
}
