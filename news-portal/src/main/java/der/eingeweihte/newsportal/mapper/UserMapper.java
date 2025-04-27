package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

@Component
@Mapper(
    componentModel = "spring",
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper
{
    UserEntity toEntity(CreateOrSignInUserRequest createUserRequest);

    UserEntity toEntity(UserEntity createUserRequest);

    SignInUserResponse toSignInUserResponse(UserEntity userEntity);
}
