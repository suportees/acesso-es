package br.ufrn.imd.acesso.converter;

import org.mapstruct.Mapper;

import br.ufrn.imd.acesso.dto.TipoVinculoDto;
import br.ufrn.imd.acesso.model.TipoVinculo;

@Mapper
public interface TipoVinculoConverter {
	TipoVinculo fromDto(TipoVinculoDto tipoVinculoDto);
	
	TipoVinculoDto toDto(TipoVinculo tipoVinculoDto);
}
