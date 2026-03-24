package br.ufrn.imd.acesso.enums;

import java.util.Arrays;
import java.util.List;

public enum EnumTipoUsuario {
	DISCENTE("Discente"), SERVIDOR("Servidor"), USUARIO_EXTERNO("Usuário Externo"), EMPRESA("Empresa");
	
	private final String codigo;
	
	private EnumTipoUsuario(String codigo) {
		this.codigo = codigo;
	}
	
	public String getCodigo() {
		return codigo;
	}
	
	public Character getChar() {
		return switch (this.codigo) {
			case "Discente" -> 'D';
			case "Servidor" -> 'S';
			case "Usuário Externo" -> 'E';
			case "Empresa" -> 'E';
			default -> 'D';
		};
	}
	
	public static EnumTipoUsuario fromChar(Character tipo) {
		return switch(tipo) {
			case 'D' -> EnumTipoUsuario.DISCENTE;
			case 'S' -> EnumTipoUsuario.SERVIDOR;
			case 'E' -> EnumTipoUsuario.USUARIO_EXTERNO;
			default -> EnumTipoUsuario.DISCENTE;
		};	
	}
	
	public static EnumTipoUsuario fromString(String from) {
		for (EnumTipoUsuario p : EnumTipoUsuario.values()) {
			if (p.toString().startsWith(from)) {
				return p;
			}
		}
		
		throw new IllegalArgumentException(from);
	}
	
    public static List<EnumTipoUsuario> getExternos() {
        return Arrays.asList(EnumTipoUsuario.USUARIO_EXTERNO, EnumTipoUsuario.EMPRESA);
    }
}
