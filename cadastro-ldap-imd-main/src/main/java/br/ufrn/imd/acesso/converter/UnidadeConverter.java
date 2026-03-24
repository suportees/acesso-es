package br.ufrn.imd.acesso.converter;

import br.ufrn.imd.acesso.dto.UnidadeDto;
import br.ufrn.imd.acesso.model.Unidade;
import org.mapstruct.Mapper;

@Mapper
public interface UnidadeConverter {
    UnidadeDto toDto(Unidade unidade);

    Unidade fromDto(UnidadeDto dto);
}
