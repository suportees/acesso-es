package br.ufrn.imd.acesso.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import br.ufrn.imd.acesso.dto.UsuarioDto;
import br.ufrn.imd.imdevframe.model.Usuario;

@Mapper
public interface UsuarioConverter {
	@Mapping(source = "pessoa.nome", target = "nome")
	@Mapping(source = "login", target = "login")
	@Mapping(source = "pessoa.cpf", target = "cpf")
	@Mapping(source = "urlFotoAPI", target = "urlFotoAPI")
	@Mapping(source = "pessoa.email", target = "email")
	@Mapping(source = "pessoa.dataNascimento", target = "dataNascimento")
	@Mapping(source = "senha", target = "senha")
	UsuarioDto toDto(Usuario usuario);
	
	@Mapping(target = "pessoa.nome", source = "nome")
	@Mapping(target = "login", source = "login")
	@Mapping(target = "pessoa.cpf", source = "cpf")
	@Mapping(target = "urlFotoAPI", source = "urlFotoAPI")
	@Mapping(target = "pessoa.email", source = "email")
	@Mapping(target = "pessoa.dataNascimento", source = "dataNascimento")
	@Mapping(target = "senha", source = "senha")
	Usuario fromDto(UsuarioDto usuarioADDto);
}
