package br.ufrn.imd.acesso.converter;



import org.mapstruct.Mapper;

import br.ufrn.imd.acesso.dto.DadosConfiguracaoDto;
import br.ufrn.imd.acesso.model.DadosConfiguracao;

@Mapper
public interface DadosConfiguracaoConverter {
	DadosConfiguracaoDto toDto(DadosConfiguracao cargo);
	
	DadosConfiguracao toModel(DadosConfiguracaoDto dto);
}
