package br.ufrn.imd.acesso.enums;

public enum EnumStatusSolicitacao {
	SOLICITADO("SOLICITADO"), AGUARDANDO("AGUARDANDO"), REJEITADO("REJEITADO"), FINALIZADO("FINALIZADO");

	private final String codigo;

	private EnumStatusSolicitacao(String codigo) {
		this.codigo = codigo;
	}

	public String getCodigo() {
		return codigo;
	}

	public static EnumStatusSolicitacao fromString(String from) {
		for (EnumStatusSolicitacao p : EnumStatusSolicitacao.values()) {
			if (p.toString().startsWith(from)) {
				return p;
			}
		}

		throw new IllegalArgumentException(from);
	}
}
