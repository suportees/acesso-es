package br.ufrn.imd.acesso.utils;

import br.ufrn.imd.acesso.enums.EnumTipoUsuario;
import br.ufrn.imd.acesso.model.TipoVinculo;

import java.util.HashMap;
import java.util.Map;

public class UsuarioADUtils {

    private UsuarioADUtils(){

    }

    public static String getCaminhoDn(String dn) {
        if(dn == null)
            return "";
        String[] split = dn.split(",");
        StringBuilder caminhoDn = new StringBuilder();
        if(split.length >= 3) {
            for(int i = split.length - 3; i >= 0; i--) {
                if(split[i].toUpperCase().startsWith("OU")) {
                    caminhoDn.append(split[i].substring(3));
                    if(i > 1)
                        caminhoDn.append("/");
                }
            }
        }
        return caminhoDn.toString();
    }

    public static String getNivelDescricao(String nivel) {
        Map<String, String> mapa = new HashMap<>();
        mapa.put("I", "Infantil");
        mapa.put("M", "Médio");
        mapa.put("T", "Técnico");
        mapa.put("B", "Básico");
        mapa.put("S", "Stricto Sensu");
        mapa.put("D", "Doutourado");
        mapa.put("E", "Mestrado");
        mapa.put("R", "Residência");
        mapa.put("U", "Fundamental");
        mapa.put("N", "Técnico Integrado");
        mapa.put("G", "Graduação");
        mapa.put("L", "Lato Sensu");
        mapa.put("F", "Formação Complementar");
        return mapa.get(nivel);
    }

    public static boolean isEmpresa(TipoVinculo tipoVinculo) {
        return tipoVinculo != null && EnumTipoUsuario.EMPRESA.equals(tipoVinculo.getTipoUsuario());
    }

    public static boolean isDiscente(TipoVinculo tipoVinculo) {
        return tipoVinculo != null && tipoVinculo.getTipoUsuario().equals(EnumTipoUsuario.DISCENTE);
    }

    public static boolean isServidor(TipoVinculo tipoVinculo) {
        return tipoVinculo != null && tipoVinculo.getTipoUsuario().equals(EnumTipoUsuario.SERVIDOR);
    }

    public static boolean hasVinculoSigaa(TipoVinculo tipoVinculo) {
        return tipoVinculo != null && (tipoVinculo.getTipoUsuario().equals(EnumTipoUsuario.DISCENTE) || tipoVinculo.getTipoUsuario().equals(EnumTipoUsuario.SERVIDOR));
    }

    public static boolean hasNotVinculoSigaa(TipoVinculo tipoVinculo) {
        return tipoVinculo != null && (tipoVinculo.getTipoUsuario().equals(EnumTipoUsuario.EMPRESA) || tipoVinculo.getTipoUsuario().equals(EnumTipoUsuario.USUARIO_EXTERNO));
    }
    
    public static boolean isMatriculaDiscente(String matricula) {
		return matricula != null && matricula.startsWith("20") && matricula.length() >= 10 && matricula.length() <= 11;
	}
    
    //Verifica se a matrícula tem 7 digitos numéricos ou se está com o formato salvo no AD, que é S concatenado com os 7 dígitos
    public static boolean isMatriculaSiape(String matricula) {
		return matricula != null && 
			((matricula.length() == 7 && matricula.matches("[0-9]+")) || 
			 (matricula.length() == 8 && matricula.startsWith("S")));
	}
}
