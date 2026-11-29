package org.example.kiwaybackend.mapper;


import org.example.kiwaybackend.model.dto.auth.RegisterRequestDto;
import org.example.kiwaybackend.model.dto.user.UserDto;
import org.example.kiwaybackend.model.entity.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true) // роли устанавливаем отдельно
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toUser(RegisterRequestDto request);

    UserDto toUserDto(User user);
}
