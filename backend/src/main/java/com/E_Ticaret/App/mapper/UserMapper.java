package com.E_Ticaret.App.mapper;

import com.E_Ticaret.App.dto.UserDto;
import com.E_Ticaret.App.dto.UserDtoIU;
import com.E_Ticaret.App.entity.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(UserEntity userEntity);
    UserEntity toEntity(UserDtoIU userDtoIU);


}
