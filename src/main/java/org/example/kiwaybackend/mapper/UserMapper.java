package org.example.kiwaybackend.mapper;


import org.example.kiwaybackend.dto.auth.RegisterRequestDto;
import org.example.kiwaybackend.dto.user.UserDto;
import org.example.kiwaybackend.model.user.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toUser(RegisterRequestDto request);

    UserDto toUserDto(User user);
}
