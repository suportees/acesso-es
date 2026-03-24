package br.ufrn.imd.acesso.services;

import br.ufrn.imd.imdevframe.model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.ufrn.imd.acesso.enums.EnumPapel;
import br.ufrn.imd.acesso.exceptions.NaoPossuiPermissaoException;
import br.ufrn.imd.acesso.model.SolicitacaoCadastro;
import br.ufrn.imd.acesso.model.UsuarioAD;
import br.ufrn.imd.imdevframe.helper.UsuarioHelper;

@Service
public class PermissaoService {
	
	@Autowired
	private UsuarioHelper usuarioHelper;

	@Autowired
	private UsuarioADService usuarioADService;
	
	@Autowired
	private SolicitacaoCadastroService solicitacaoContratacaoService;
	
	public boolean temPermissao(String... role) {
		return usuarioHelper.hasRole(role);
	}
	
	public void verificarPermissaoAcessarUsuarioAD(Integer idUsuarioAD) {
		UsuarioAD usuarioAD = usuarioADService.findById(idUsuarioAD).orElseThrow(NaoPossuiPermissaoException::new);
		if(!temPermissao(EnumPapel.ADMIN.getCodigo()) && !usuarioAD.isEmpresa()) {
			throw new NaoPossuiPermissaoException();
		}
	}
	
	public void verificarPermissaoAcessarUsuarioAD(UsuarioAD usuarioAD) {
		if(!temPermissao(EnumPapel.ADMIN.getCodigo()) && !usuarioAD.isEmpresa()) {
			throw new NaoPossuiPermissaoException();
		}
	}

	public void verificarPermissaoRejeitarSolicitacaoAdmin(Usuario usuarioLogado) throws NaoPossuiPermissaoException {
		if (!usuarioLogado.hasPapel(EnumPapel.ADMIN.getCodigo()))
			throw new NaoPossuiPermissaoException();
	}

	public void verificarPermissaoGestorParque(Usuario usuarioLogado, String papel) throws NaoPossuiPermissaoException{
		if (usuarioLogado.hasPapel(EnumPapel.GESTOR_PARQUE.getCodigo()) && EnumPapel.ADMIN.getCodigo().equals(papel))
			throw new NaoPossuiPermissaoException();
	}

	public void verificarPermissaoGestorParque(Usuario usuarioLogado, Usuario usuarioAlvo) throws NaoPossuiPermissaoException{
		if (usuarioLogado.hasPapel(EnumPapel.GESTOR_PARQUE.getCodigo()) && usuarioAlvo.hasPapel(EnumPapel.ADMIN.getCodigo()))
			throw new NaoPossuiPermissaoException();
	}
	
	public void verificarPermissaoTratarSolicitacaoCadastro(Integer idSolicitacao) {
		SolicitacaoCadastro sc = solicitacaoContratacaoService.findById(idSolicitacao).orElse(null);
		if(sc != null)
			verificarPermissaoAcessarUsuarioAD(sc.getUsuarioAD());
	}
	
	public void verificarPermissaoTratarSolicitacaoCadastro(SolicitacaoCadastro sc) {
		verificarPermissaoAcessarUsuarioAD(sc.getUsuarioAD());
	}
}
