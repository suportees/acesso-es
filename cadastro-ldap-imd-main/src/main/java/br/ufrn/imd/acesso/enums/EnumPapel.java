package br.ufrn.imd.acesso.enums;

public enum EnumPapel {
	ADMIN("ADMIN") {
		@Override
		public Integer getId() {
			return 1;
		}
	},
	GESTOR_PARQUE("GESTOR_PARQUE") {
		@Override
		public Integer getId() {
			return 2;
		}
	};
		
	private String codigo;

	private EnumPapel(String codigo) {
		this.codigo = codigo;
	}

	public String getCodigo() {
		return codigo;
	}
	
	public abstract Integer getId();
}