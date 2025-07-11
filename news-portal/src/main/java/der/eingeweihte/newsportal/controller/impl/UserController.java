package der.eingeweihte.newsportal.controller.impl;

import der.eingeweihte.newsportal.controller.UserOperations;
import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.dto.user.response.GetUserResponse;
import der.eingeweihte.newsportal.dto.user.response.GetUsersResponse;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController implements UserOperations
{
    private final UserService userService;

    @Override
    public SignInUserResponse createUser(CreateOrSignInUserRequest createUserReq)
    {
        return userService.createUser(createUserReq);
    }

    @Override
    public GetUserResponse getUser(String id, WithAuthTokenRequest withAuthTokenReq)
    {
        return userService.getUser(id, withAuthTokenReq);
    }

    @Override
    public GetUsersResponse getUsers(int page, int size, String sortBy, WithAuthTokenRequest withAuthTokenReq)
    {
        return userService.getUsers(page, size, sortBy, withAuthTokenReq);
    }

    @Override
    public SignInUserResponse signInUser(CreateOrSignInUserRequest signInUserReq)
    {
        return userService.signInUser(signInUserReq);
    }

    @Override
    public void updateUser(String id, UpdateUserRequest updateUserReq)
    {
        userService.updateUser(id, updateUserReq);
    }

    @Override
    public void deleteUser(String id, WithAuthTokenRequest withAuthTokenReq)
    {
        userService.deleteUser(id, withAuthTokenReq);
    }
}
