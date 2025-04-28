package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.dto.user.request.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.user.response.GetUserResponse;
import der.eingeweihte.newsportal.dto.user.response.GetUsersResponse;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/user")
@RequiredArgsConstructor
public class UserController
{
    private final UserService userService;

    @PostMapping(path = "/register", produces = { "application/hal+json" })
    public ResponseEntity<SignInUserResponse> createUser(@RequestBody CreateOrSignInUserRequest createUserReq)
    {
        var responseDto = userService.createUser(createUserReq);
        var uri = URI.create(
            responseDto.getLinks("self")
                .getFirst()
                .getHref()
        );

        return ResponseEntity.created(uri).body(responseDto);
    }

    @GetMapping(produces = { "application/hal+json" })
    public ResponseEntity<GetUserResponse> getUser(
        @RequestParam UUID id,
        @RequestBody WithAuthTokenRequest withAuthTokenReq
    )
    {
        var responseDto = userService.getUser(id, withAuthTokenReq);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(path = "list", produces = { "application/hal+json" })
    public ResponseEntity<GetUsersResponse> getUsers(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "50") int size,
        @RequestParam(defaultValue = "username") String sortBy,
        @RequestBody WithAuthTokenRequest withAuthTokenReq
    )
    {
        var responseDto = userService.getUsers(page, size, sortBy, withAuthTokenReq);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(path = "/sign_in", produces = { "application/hal+json" })
    public ResponseEntity<SignInUserResponse> signInUser(@RequestBody CreateOrSignInUserRequest signInUserReq)
    {
        var responseDto = userService.signInUser(signInUserReq);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping
    public ResponseEntity<?> updateUser(@RequestParam UUID id, @RequestBody UpdateUserRequest updateUserReq)
    {
        userService.updateUser(id, updateUserReq);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteUser(@RequestParam UUID id, @RequestBody WithAuthTokenRequest withAuthTokenReq)
    {
        userService.deleteUser(id, withAuthTokenReq);
        return ResponseEntity.noContent().build();
    }
}
