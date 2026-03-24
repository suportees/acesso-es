package br.ufrn.imd.acesso.exceptions;

public class NaoPossuiPermissaoException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public NaoPossuiPermissaoException() {
		super();
	}
	
	public NaoPossuiPermissaoException(String msg) {
		super(msg);
	}
}
