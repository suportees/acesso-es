package br.ufrn.imd.acesso.converter;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import br.ufrn.imd.acesso.dto.UsuarioADDto;
import br.ufrn.imd.acesso.model.UsuarioAD;

@Mapper
public interface UsuarioADConverter {
	@Mapping(source = "setor.id", target = "setorId")
	@Mapping(source = "unidade.id", target = "unidadeId")
	@Mapping(source = "tipoVinculo.id", target = "tipoVinculoId")
	UsuarioADDto toDto(UsuarioAD usuarioAD);
	
	UsuarioAD fromDto(UsuarioADDto usuarioADDto);
}
