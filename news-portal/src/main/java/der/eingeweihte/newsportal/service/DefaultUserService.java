package der.eingeweihte.newsportal.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import der.eingeweihte.newsportal.controller.UserController;
import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.dto.user.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.user.response.GetUserResponse;
import der.eingeweihte.newsportal.dto.user.response.GetUsersResponse;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.entity.UserAuthTokenEntity;
import der.eingeweihte.newsportal.entity.UserEntity;
import der.eingeweihte.newsportal.exception.UserServiceException;
import der.eingeweihte.newsportal.mapper.UserMapper;
import der.eingeweihte.newsportal.repository.UserAuthTokenRepository;
import der.eingeweihte.newsportal.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultUserService implements UserService  // TODO: Transactions
{                                                       // TODO: Resolve exception categories
    UserRepository userRepository;
    UserAuthTokenRepository userAuthTokenRepository;
    UserMapper userMapper;

    @Override
    public SignInUserResponse createUser(CreateOrSignInUserRequest createUserReq)
    {
        var userEntity = userMapper.toEntity(createUserReq);
        userEntity.setPasswordHash(getPasswordHash(createUserReq.getPassword()));

        var persistUserEntity = userRepository.save(userEntity);
        var persistToken = userAuthTokenRepository.save(new UserAuthTokenEntity(persistUserEntity));

        var response = userMapper.toSignInUserResponse(persistUserEntity);
        response.setAuthToken(persistToken.getToken().toString());

        return addLinks(response);
    }

    @Override  // TODO: Verify token
    public GetUserResponse getUser(UUID id, WithAuthTokenRequest withAuthTokenReq)
    {
        var responseDto = userRepository.findUserByIdAsResponse(id)
                              .orElseThrow(() -> new NoSuchElementException("User with id '" + id + "' is not found"));

        return addLinks(responseDto, id, withAuthTokenReq);
    }

    @Override  // TODO: Verify token
               // TODO: Validate 'sortBy'
    public GetUsersResponse getUsers(int page, int size, String sortBy, WithAuthTokenRequest withAuthTokenReq)
    {
        var responsePage = userRepository.findAllUsersAsResponse(
            PageRequest.of(
                page - 1,
                size,
                Sort.by(Sort.Order.asc(sortBy))
            )
        );

        return addLinks(
            new GetUsersResponse(responsePage.getContent()),
            page, size, sortBy, withAuthTokenReq
        );
    }

    @Override
    public SignInUserResponse signInUser(CreateOrSignInUserRequest signInUserReq) throws UserServiceException
    {
        if (signInUserReq.getUsername() == null && signInUserReq.getEmail() == null)
            throw new UserServiceException("Username or Email are required");
        if (signInUserReq.getPassword() == null)
            throw new UserServiceException("Password is required");

        List<UserEntity> persistUserEntityList = List.of();

        if (signInUserReq.getUsername() != null)
            persistUserEntityList = userRepository.findByUsername(signInUserReq.getUsername());
        else if (signInUserReq.getEmail() != null)
            persistUserEntityList = userRepository.findByEmail(signInUserReq.getEmail());

        var persistUserEntity = persistUserEntityList.stream()
                                    .filter(
                                        elem -> verifyPassword(
                                            signInUserReq.getPassword(),
                                            elem.getPasswordHash()
                                        )
                                    )
                                    .findFirst()
                                    .orElseThrow(() -> new UserServiceException("User is not found"));

        var persistToken = userAuthTokenRepository.save(new UserAuthTokenEntity(persistUserEntity));

        var response = userMapper.toSignInUserResponse(persistUserEntity);
        response.setAuthToken(persistToken.getToken().toString());

        return addLinks(response);
    }

    @Override  // TODO: Verify token
    public void updateUser(UUID id, UpdateUserRequest updatedUserReq) throws UserServiceException
    {
        var persistUserEntity = userRepository.findById(id)
                                    .orElseThrow(
                                        () -> new UserServiceException("User with id '" + id + "' is not found")
                                    );

        if (updatedUserReq.getEmail() != null)
            persistUserEntity.setEmail(updatedUserReq.getEmail());

        if (updatedUserReq.getUsername() != null)
            persistUserEntity.setUsername(updatedUserReq.getUsername());

        if (updatedUserReq.getPassword() != null)
            persistUserEntity.setPasswordHash(getPasswordHash(updatedUserReq.getPassword()));
    }

    @Override  // TODO: Verify token
    public void deleteUser(UUID id, WithAuthTokenRequest withAuthTokenReq)
    {
        var persistUserEntity = userRepository.findById(id)
                                    .orElseThrow(
                                        () -> new UserServiceException("User with id '" + id + "' is not found")
                                    );

        userRepository.delete(persistUserEntity);
    }

    private String getPasswordHash(String password)
    {
        return BCrypt.withDefaults()
                   .hashToString(6, password.toCharArray());
    }

    private boolean verifyPassword(String password, String hashedPassword)
    {
        return BCrypt.verifyer()
                   .verify(password.toCharArray(), hashedPassword.toCharArray())
                   .verified;
    }

    private GetUserResponse addLinks(GetUserResponse responseDto, UUID id, WithAuthTokenRequest withAuthTokenReq)
    {
        var method = methodOn(UserController.class)
                         .getUser(id, withAuthTokenReq);
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }

    private GetUsersResponse addLinks(
        GetUsersResponse responseDto,
        int page,
        int size,
        String sortBy,
        WithAuthTokenRequest withAuthTokenReq
    )
    {
        for (final var elem : responseDto.getUsers())
        {
            addLinks(
                elem,
                UUID.fromString(elem.getId()),
                withAuthTokenReq
            );
        }

        var method = methodOn(UserController.class)
                         .getUsers(page, size, sortBy, withAuthTokenReq);
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }

    private SignInUserResponse addLinks(SignInUserResponse responseDto)
    {
        var method = methodOn(UserController.class)
                         .getUser(
                             UUID.fromString(responseDto.getId()),
                             new WithAuthTokenRequest(responseDto.getAuthToken())
                         );
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }
}
