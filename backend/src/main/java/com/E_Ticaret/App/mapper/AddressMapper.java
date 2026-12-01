package com.E_Ticaret.App.mapper;

import com.E_Ticaret.App.dto.AddressDto;
import com.E_Ticaret.App.dto.AddressDtoIU;
import com.E_Ticaret.App.entity.AddressEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    AddressDto toDto(AddressEntity addressEntity);

    @Mapping(target = "id",ignore = true) //ignore görmezden geliyor demekmiş
    @Mapping(target = "user",ignore = true)
    AddressEntity toEntity(AddressDtoIU addressDtoIU);

    List<AddressDto> toDtoList(List<AddressEntity> entities);
}
