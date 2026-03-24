package br.ufrn.imd.acesso.converter;

import br.ufrn.imd.acesso.dto.SetorDto;
import br.ufrn.imd.acesso.model.Setor;
import org.mapstruct.Mapper;

@Mapper
public interface SetorConverter {
    SetorDto toDto(Setor setor);


    Setor fromDto(SetorDto setorDto);
}
