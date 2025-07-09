package der.eingeweihte.newsportal.mapper;

import at.favre.lib.crypto.bcrypt.BCrypt;
import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.entity.UserAuthTokenEntity;
import der.eingeweihte.newsportal.entity.UserEntity;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
@Component
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class UserMapper
{
    @Mapping(target = "id", expression = "java(null)")
    @Mapping(target = "email", expression = "java(createUserRequest.getEmail())")
    @Mapping(target = "username", expression = "java(createUserRequest.getUsername())")
    @Mapping(
        target = "passwordHash",
        expression = """
            java(
                this.getPasswordHash(createUserRequest.getPassword())
            )
        """
    )
    @Mapping(target = "registrationDate", expression = "java(null)")
    @Mapping(target = "newsPosts", expression = "java(null)")
    @Mapping(target = "comments", expression = "java(null)")
    @Mapping(target = "userAuthTokens", expression = "java(null)")
    public abstract UserEntity toEntity(CreateOrSignInUserRequest createUserRequest);

    @Mapping(target = "id", expression = "java(userEntity.getId().toString())")
    @Mapping(target = "username", expression = "java(userEntity.getUsername())")
    @Mapping(target = "authToken", expression = "java(userAuthToken.getToken().toString())")
    public abstract SignInUserResponse toSignInUserResponse(UserEntity userEntity, UserAuthTokenEntity userAuthToken);

    public UserEntity toUpdatableEntity(UpdateUserRequest updateUserReq, UserEntity userEntity)
    {
        if (updateUserReq == null || userEntity == null)
            return null;

        if (updateUserReq.getEmail() != null)
            userEntity.setEmail(updateUserReq.getEmail());

        if (updateUserReq.getUsername() != null)
            userEntity.setUsername(updateUserReq.getUsername());

        if (updateUserReq.getPassword() != null)
            userEntity.setPasswordHash(getPasswordHash(updateUserReq.getPassword()));

        return userEntity;
    }

    protected String getPasswordHash(String password)
    {
        return BCrypt.withDefaults()
                   .hashToString(6, password.toCharArray());
    }
}
