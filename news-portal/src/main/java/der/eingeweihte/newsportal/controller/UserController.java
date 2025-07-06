package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.error.ErrorResponse;
import der.eingeweihte.newsportal.dto.user.request.CreateOrSignInUserRequest;
import der.eingeweihte.newsportal.dto.user.request.UpdateUserRequest;
import der.eingeweihte.newsportal.dto.user.response.GetUserResponse;
import der.eingeweihte.newsportal.dto.user.response.GetUsersResponse;
import der.eingeweihte.newsportal.dto.user.response.SignInUserResponse;
import der.eingeweihte.newsportal.service.UserService;
import der.eingeweihte.newsportal.validation.annotation.EntityId;
import der.eingeweihte.newsportal.validation.annotation.PageProp;
import der.eingeweihte.newsportal.validation.annotation.UserSignIn;
import der.eingeweihte.newsportal.validation.annotation.UsersSortCriteria;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

import static org.springframework.hateoas.MediaTypes.HAL_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping(path = "/api/v1/user")
@RequiredArgsConstructor
@Validated
public class UserController
{
    private final UserService userService;

    @Operation(
        summary = "Create a new user",
        description = "An email must be match with " +
                          "'^[a-z0-9]+([.\\-][a-z0-9]+)*+@[a-z0-9]+([.\\-][a-z0-9]+)*\\.[a-z0-9]+$' regex and have " +
                          "no more than 60 characters; " +
                          "an username must be match with '^[\\w-]+$' regex and have at least 6 and no more than " +
                          "60 characters; " +
                          "a password must be match with '^\\S+$' regex and have at least 8 and no more than " +
                          "128 characters"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "The new comment was created; return ID, username and auth token",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = SignInUserResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the user properties is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PostMapping(path = "/register", produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<SignInUserResponse> createUser(
        @RequestBody @Validated CreateOrSignInUserRequest createUserReq
    )
    {
        var responseDto = userService.createUser(createUserReq);
        var uri = URI.create(
            responseDto.getLink("self")
                .orElseThrow()
                .getHref()
        );

        return ResponseEntity.created(uri).body(responseDto);
    }

    @Operation(
        summary = "Get user by ID",
        description = "ID and user auth token must be correct UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "The user by ID was found; return that",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetUserResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "The user auth token is not exists",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the IDs is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The user by ID was found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping(produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<GetUserResponse> getUser(
        @RequestParam @EntityId String id,
        @RequestBody @Validated WithAuthTokenRequest withAuthTokenReq
    )
    {
        var responseDto = userService.getUser(id, withAuthTokenReq);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(
        summary = "Get list of all users",
        description = "Returns pageable result, 'page' and 'size' params must be greater than 0;" +
                          "'sortBy' parameter must take values: 'id', 'username', 'email', " +
                          "'newsPostsAmount', 'commentsAmount' or 'registrationSince'"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Return list of all users or empty list if nothing there",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetUsersResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the requested parameters is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "The user auth token is not exists",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
    })
    @GetMapping(path = "/list", produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<GetUsersResponse> getUsers(
        @RequestParam(defaultValue = "1") @PageProp int page,
        @RequestParam(defaultValue = "50") @PageProp int size,
        @RequestParam(defaultValue = "username") @UsersSortCriteria String sortBy,
        @RequestBody @Validated WithAuthTokenRequest withAuthTokenReq
    )
    {
        var responseDto = userService.getUsers(page, size, sortBy, withAuthTokenReq);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(
        summary = "User sign in: get a new user auth token using username/email and password",
        description = "An email must be match with " +
                          "'^[a-z0-9]+([.\\-][a-z0-9]+)*+@[a-z0-9]+([.\\-][a-z0-9]+)*\\.[a-z0-9]+$' regex and have " +
                          "no more than 60 characters; " +
                          "an username must be match with '^[\\w-]+$' regex and have at least 6 and no more than " +
                          "60 characters; " +
                          "a password must be match with '^\\S+$' regex and have at least 8 and no more than " +
                          "128 characters. Checks username first"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "The user by auth data was found; return return ID, username and auth token",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = SignInUserResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the user properties is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The user by auth data was not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping(path = "/sign_in", produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<SignInUserResponse> signInUser(
        @RequestBody @UserSignIn CreateOrSignInUserRequest signInUserReq
    )
    {
        var responseDto = userService.signInUser(signInUserReq);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(
        summary = "Update user by ID",
        description = "ID and user auth token must be correct UUID; " +
                          "an email must be match with " +
                          "'^[a-z0-9]+([.\\-][a-z0-9]+)*+@[a-z0-9]+([.\\-][a-z0-9]+)*\\.[a-z0-9]+$' regex and have " +
                          "no more than 60 characters; " +
                          "an username must be match with '^[\\w-]+$' regex and have at least 6 and no more than " +
                          "60 characters; " +
                          "a password must be match with '^\\S+$' regex and have at least 8 and no more than " +
                          "128 characters. Only owner might to update his account"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "The user was updated"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the comment properties is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "The user is not the owner of this account",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "At least one of the IDs is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PutMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateUser(
        @RequestParam @EntityId String id,
        @RequestBody @Validated UpdateUserRequest updateUserReq
    )
    {
        userService.updateUser(id, updateUserReq);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Delete user by ID",
        description = "ID must be correct UUID. Only owner might to delete his account"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "The user was deleted"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the IDs is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "The user is not the owner of this account",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "At least one of the IDs is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @DeleteMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deleteUser(
        @RequestParam @EntityId String id,
        @RequestBody @Validated WithAuthTokenRequest withAuthTokenReq
    )
    {
        userService.deleteUser(id, withAuthTokenReq);
        return ResponseEntity.noContent().build();
    }
}
