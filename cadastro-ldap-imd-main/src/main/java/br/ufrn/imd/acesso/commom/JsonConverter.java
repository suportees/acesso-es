package br.ufrn.imd.acesso.commom;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import br.ufrn.imd.imdevframe.model.Papel;
import br.ufrn.imd.imdevframe.model.Usuario;

public class JsonConverter {
	
	private JsonConverter() {
		throw new IllegalStateException("Utility class");
	}
	
    public static String usuarioToJson(Usuario usuario) {
    	ObjectMapper mapper = new ObjectMapper(); 
    	ObjectNode node = mapper.createObjectNode();
    	node.put("id", usuario.getId());
    	node.put("urlFotoAPI", usuario.getUrlFotoAPI());
    	ObjectNode perm = mapper.createObjectNode();
    	for(Papel p: usuario.getPermissoes()) {
	    	perm.put("id", p.getId());
	    	perm.put("codigo", p.getCodigo());
	    	perm.put("descricao", p.getDescricao());
	    	perm.put("authority", p.getAuthority());
	    	node.putArray("permissoes").add(perm);
    	}
    	ObjectNode pessoa = mapper.createObjectNode();
    	pessoa.put("nome", usuario.getPessoa().getNome());
    	pessoa.put("cpf", usuario.getPessoa().getCpf());
    	pessoa.put("email", usuario.getPessoa().getEmail());
    	node.set("pessoa", pessoa);
    	return node.toString();
    }
}
