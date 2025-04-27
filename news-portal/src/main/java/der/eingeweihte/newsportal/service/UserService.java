package der.eingeweihte.newsportal.service;

import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.dto.user.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.user.response.GetUserResponse;
import der.eingeweihte.newsportal.dto.user.response.GetUsersResponse;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.exception.UserServiceException;

import java.util.UUID;

public interface UserService
{
    SignInUserResponse createUser(CreateOrSignInUserRequest createUserReq) throws UserServiceException;

    GetUserResponse getUser(UUID id, WithAuthTokenRequest withAuthTokenReq) throws UserServiceException;

    GetUsersResponse getUsers(int page, int size, String sortBy, WithAuthTokenRequest withAuthTokenReq) throws UserServiceException;

    SignInUserResponse signInUser(CreateOrSignInUserRequest signInUserReq) throws UserServiceException;

    void updateUser(UUID id, UpdateUserRequest updatedUserReq) throws UserServiceException;

    void deleteUser(UUID id, WithAuthTokenRequest withAuthTokenReq) throws UserServiceException;
}
