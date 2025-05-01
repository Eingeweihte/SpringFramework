package der.eingeweihte.newsportal.service;

import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.dto.user.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.user.response.GetUserResponse;
import der.eingeweihte.newsportal.dto.user.response.GetUsersResponse;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;

public interface UserService
{
    SignInUserResponse createUser(CreateOrSignInUserRequest createUserReq);

    GetUserResponse getUser(String id, WithAuthTokenRequest withAuthTokenReq) throws EntityNotFoundException;

    GetUsersResponse getUsers(int page, int size, String sortBy, WithAuthTokenRequest withAuthTokenReq);

    SignInUserResponse signInUser(CreateOrSignInUserRequest signInUserReq) throws EntityNotFoundException;

    void updateUser(String id, UpdateUserRequest updatedUserReq) throws EntityNotFoundException;

    void deleteUser(String id, WithAuthTokenRequest withAuthTokenReq) throws EntityNotFoundException;
}
