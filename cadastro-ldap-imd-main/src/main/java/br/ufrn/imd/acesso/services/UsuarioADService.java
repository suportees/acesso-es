package br.ufrn.imd.acesso.services;

import java.util.Arrays;
import java.util.List;

import br.ufrn.imd.acesso.model.Curso;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufrn.imd.acesso.commom.CodigoMensagem;
import br.ufrn.imd.acesso.enums.EnumStatusSolicitacao;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.acesso.provider.LdapAPIClient;
import br.ufrn.imd.acesso.repository.UsuarioADRepository;
import br.ufrn.imd.imdevframe.exception.NegocioException;
import br.ufrn.imd.imdevframe.service.GenericService;
/**
 * Serviço da entidade usuarioAD
 * @author Augusto
 *
 */
@Service
public class UsuarioADService extends GenericService<UsuarioAD> {
	
	@Autowired
	private UsuarioADRepository usuarioADRepository;
	
	@Autowired
	private LdapAPIClient ldapApiClient;
	
	//@Autowired
	//private SolicitacaoCadastroService solicitacaoCadastroService;
	
	@Autowired
	private AcessoEmailService emailService;
	
	public void deleteFiscico(Integer id){
		usuarioADRepository.deleteFisico(id);
	}
	
	@Override
	public UsuarioAD salvar(UsuarioAD usuarioAD) {
		UsuarioAD uad = usuarioADRepository.findByCPF(usuarioAD.getCpf());
		if(uad != null) {//Verifica se já existe, se já existir, só atualiza os dados
			uad.setLogin(usuarioAD.getLogin());
			uad.setCurso(usuarioAD.getCurso());
			uad.setEmail(usuarioAD.getEmail());
			uad.setTipoVinculo(usuarioAD.getTipoVinculo());
			uad.setIdCurso(usuarioAD.getIdCurso());
			uad.setMatricula(usuarioAD.getMatricula());
			uad.setPossuiVinculoIMD(usuarioAD.isPossuiVinculoIMD());
			uad.setNivel(usuarioAD.getNivel());
			uad.setDataExpiraCadastro(usuarioAD.getDataExpiraCadastro());
			uad.setDn(usuarioAD.getDn());
			uad.setAtivo(usuarioAD.isAtivo());
			uad.setUrlFotoApi(usuarioAD.getUrlFotoApi());
			uad.setFinalizouCadastro(usuarioAD.isFinalizouCadastro());
			uad.setSetor(usuarioAD.getSetor());
			uad.setUnidade(usuarioAD.getUnidade());
			uad.setSala(usuarioAD.getSala());
			uad.setRamal(usuarioAD.getRamal());
			uad.setCargo(usuarioAD.getCargo());
			uad.setSetorNome(usuarioAD.getSetorNome());
			uad.setUnidade(usuarioAD.getUnidade());
			uad.setNomeEmpresa(usuarioAD.getNomeEmpresa());
			return super.salvar(uad);
		}
		return super.salvar(usuarioAD);
	}
	
	public Page<UsuarioAD> buscaPaginada(String query, boolean apenasEmpresas, Pageable pageable) {
		if(query == null) {
			return usuarioADRepository.findAllByIsEmpresaAndAtivoTrueAndFinalizouCadastroTrueOrderByDataCriacaoDesc(apenasEmpresas, pageable);
		}else {
			return usuarioADRepository.buscaPaginada(query, apenasEmpresas, pageable);
		}
	}
	
	public UsuarioAD findByLogin(String login) {
		return usuarioADRepository.findByLogin(login);
	}

	public UsuarioAD findByEmail(String email) {
		return usuarioADRepository.findByEmail(email);
	}
	
	public UsuarioAD findByIdAPI(Integer idApi) {
		return usuarioADRepository.findByIdApi(idApi);
	}
	
	public UsuarioAD findByCPF(String cpf) {
		return usuarioADRepository.findByCPF(cpf);
	}
	
	public boolean existsByCPF(String cpf) {
		return usuarioADRepository.existsByCpfAndFinalizouCadastroTrue(cpf);
	}
	
	public boolean existsByEmail(String email) {
		return usuarioADRepository.existsByEmailAndFinalizouCadastroTrue(email);
	}
	/**
	 * Verifica se o usuarioAD referido na lista está cadastrado no banco. Se tiver, atualiza toda a lista para já setar
	 * o ID, login e dn com as informações do banco e indicar que se trata de uma atualização de cadastro. 
	 * Se o usuarioAD ainda não tiver no banco, isso indica que se trata de um cadastro novo e nada da lista é alterado
	 * @param listausuarioAD lista de usuarioADs buscados na API da SINFO
	 * @return
	 * @throws NegocioException 
	 */
	public List<UsuarioAD> atualizarListausuarioADsAPIComInformacoesDoBanco(List<UsuarioAD> listausuarioAD) {
		if(listausuarioAD != null && !listausuarioAD.isEmpty()) {
			UsuarioAD usuarioAD = findByCPF(listausuarioAD.get(0).getCpf());
			if(usuarioAD != null && (!usuarioAD.isFinalizouCadastro() || usuarioAD.expirouCadastro())) {
				for(UsuarioAD d: listausuarioAD) {
					d.setId(usuarioAD.getId());
					d.setDn(usuarioAD.getDn());
					d.setLogin(usuarioAD.getLogin());
					d.setAtualizarCadastro(usuarioAD.expirouCadastro());
				}
			}
		}
		return listausuarioAD;
	}


	
	/**Verifica se o formato da senha tá de acordo com o padrão exigido pela universidade*/
	public void verificarFormatoSenha(String login, String senha) throws NegocioException {
		
		boolean senha0 = false;
		boolean senha1 = false;
		boolean senha2 = false;
		boolean senha3 = false;
		boolean senha4 = false;
		
		String[] caracteresMaiusculos = { "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O",
				"P", "Q", "R", "S", "T", "U", "V", "X", "W", "Y", "Z" };
		String[] caracteresMinusculos = { "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o",
				"p", "q", "r", "s", "t", "u", "v", "x", "w", "y", "z" };
		String[] caracteresEspeciais = { "!", "@", "#", "$", "%", "{", "}", "&", "*", "(", ")", "-", "_", "+", "=", "|",
				",", ".", ":", ";", "/", "?", "[", "]", "\\" };
		String[] numeros = { "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" };
		

		if (!senha.toLowerCase().contains(login.toLowerCase())) {
			senha0 = true;
		}

		for (int i = 0; i < caracteresMaiusculos.length; i++) {
			if (senha.contains(caracteresMaiusculos[i])) {
				senha1 = true;
				break;
			}
		}
		for (int i = 0; i < caracteresMinusculos.length; i++) {
			if (senha.contains(caracteresMinusculos[i])) {
				senha2 = true;
				break;
			}
		}
		for (int i = 0; i < caracteresEspeciais.length; i++) {
			if (senha.contains(caracteresEspeciais[i])) {
				senha3 = true;
				break;
			}
		}
		for (int i = 0; i < numeros.length; i++) {
			if (senha.contains(numeros[i])) {
				senha4 = true;
				break;
			}
		}
		if (!senha0 || !senha1 || !senha2 || !senha3 || !senha4 ) {
			throw new NegocioException(CodigoMensagem.FORMATO_SENHA_INVALIDA);
		}
	}
	
	public String gerarLogin(UsuarioAD usuarioAD) {
		
		List<String> nomesExcluidos = Arrays.asList("do", "da", "dos", "das", "a", "o", "e"); 
		String[] nomes = usuarioAD.getNome().split(" ");
		StringBuilder login = new StringBuilder();
		int qtdAppendsLogin = 0;
		for(int i = 0; i < nomes.length; i++) {
			String nome = nomes[i];
			if(nomesExcluidos.stream().noneMatch(s -> s.equalsIgnoreCase(nome))){
				login
				.append(StringUtils.stripAccents(nome.replaceAll("[^A-Za-zÀ-ÖØ-öø-ÿ]", "").toLowerCase()))
				.append(".");
				qtdAppendsLogin++;
			}
			if(qtdAppendsLogin == 2) {
				break;
			}
		}
		if(usuarioAD.getCpf() != null && usuarioAD.getCpf().length() >= 3)
			login.append(usuarioAD.getCpf().substring(0, 3));
		else
			login.deleteCharAt(login.length() - 1);
		return login.toString();
    }

	public UsuarioAD criarUsuarioAD(UsuarioAD usuarioAD, Curso byIdSinfo) throws NegocioException {
		return ldapApiClient.criarUsuarioAD(usuarioAD, byIdSinfo );
	}

	public void atualizarCadastro(UsuarioAD usuarioAD, Curso byIdSinfo) throws NegocioException {
		ldapApiClient.atualizarCadastro(usuarioAD, byIdSinfo );
	}
}
