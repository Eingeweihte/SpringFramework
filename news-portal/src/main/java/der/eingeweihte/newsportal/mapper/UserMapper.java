package der.eingeweihte.newsportal.mapper;

import at.favre.lib.crypto.bcrypt.BCrypt;
import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.entity.UserAuthTokenEntity;
import der.eingeweihte.newsportal.entity.UserEntity;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.repository.UserRepository;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
@Component
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class UserMapper
{
    UserRepository userRepository;

    @Autowired
    private void setProps(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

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

    public UserEntity toUpdatableEntity(String id, UpdateUserRequest updateUserReq)
    {
        if (id == null || updateUserReq == null)
            return null;

        var uuid = UUID.fromString(id);
        var persistUser = userRepository.findById(uuid)
                             .orElseThrow(() -> new EntityNotFoundException("User with id '" + id + "' is not found"));

        if (updateUserReq.getEmail() != null)
            persistUser.setEmail(updateUserReq.getEmail());

        if (updateUserReq.getUsername() != null)
            persistUser.setUsername(updateUserReq.getUsername());

        if (updateUserReq.getPassword() != null)
            persistUser.setPasswordHash(getPasswordHash(updateUserReq.getPassword()));

        return persistUser;
    }

    protected String getPasswordHash(String password)
    {
        return BCrypt.withDefaults()
                   .hashToString(6, password.toCharArray());
    }
}
