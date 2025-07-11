package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.comment.request.CreateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.request.UpdateCommentRequest;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentResponse;
import der.eingeweihte.newsportal.dto.comment.response.GetCommentsResponse;
import der.eingeweihte.newsportal.dto.error.ErrorResponse;
import der.eingeweihte.newsportal.validation.annotation.EntityId;
import der.eingeweihte.newsportal.validation.annotation.PageProp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import static org.springframework.hateoas.MediaTypes.HAL_JSON_VALUE;
import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RequestMapping("/api/v1/comment")
@Validated
public interface CommentOperations
{
    @Operation(
        summary = "Create a new comment",
        description = "A comment must be non-blank and have no more than 200 characters; " +
                          "post ID and author auth token must be correct UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "The new comment was created; return that",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetCommentResponse.class)
            )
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
            responseCode = "404",
            description = "At least one of the IDs is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PostMapping(path = "/new", produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    @ResponseStatus(CREATED)
    GetCommentResponse createComment(
        @RequestBody @Validated CreateCommentRequest requestDto
    );

    @Operation(
        summary = "Get comment by ID",
        description = "ID must be correct UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "The comment by id was found; return that",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetCommentResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "The comment ID is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The comment ID is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping(produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    GetCommentResponse getComment(
        @RequestParam @EntityId String id
    );

    @Operation(
        summary = "Get list of all comments",
        description = "Returns pageable result, 'page' and 'size' params must be greater than 0; " +
                          "'postId' and 'userId' params must be a valid UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Return list of all categories or empty list if nothing there",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetCommentsResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the requested parameters is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping(path = "/list", produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    GetCommentsResponse getComments(
        @RequestParam(defaultValue = "1") @PageProp int page,
        @RequestParam(defaultValue = "50") @PageProp int size,
        @RequestParam(required = false) @EntityId(nullable = true) String postId,
        @RequestParam(required = false) @EntityId(nullable = true) String userId
    );

    @Operation(
        summary = "Update comment by ID",
        description = "ID and user auth token must be correct UUID; " +
                          "a comment text must be non-blank and have no more than 200 characters. " +
                          "Only author might to edit comment"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "The comment was updated"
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
            description = "The user is not the author of this comment",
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
    @ResponseStatus(NO_CONTENT)
    void updateComment(
        @RequestParam @EntityId String id,
        @RequestBody @Validated UpdateCommentRequest requestDto
    );

    @Operation(
        summary = "Delete comment by ID",
        description = "ID must be correct UUID. Only author might to delete comment"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "The comment was deleted"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "The comment ID is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "The user is not the author of this comment",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The comment ID is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @DeleteMapping(produces = APPLICATION_JSON_VALUE)
    @ResponseStatus(NO_CONTENT)
    void deleteComment(
        @RequestParam @EntityId String id,
        @RequestBody @Validated WithAuthTokenRequest requestDto
    );
}
