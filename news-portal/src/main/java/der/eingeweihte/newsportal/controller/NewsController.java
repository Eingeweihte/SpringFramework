package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.WithAuthTokenRequest;
import der.eingeweihte.newsportal.dto.error.ErrorResponse;
import der.eingeweihte.newsportal.dto.news.request.CreateNewsRequest;
import der.eingeweihte.newsportal.dto.news.request.UpdateNewsRequest;
import der.eingeweihte.newsportal.dto.news.response.GetNewsListResponse;
import der.eingeweihte.newsportal.dto.news.response.GetNewsPostResponse;
import der.eingeweihte.newsportal.service.NewsService;
import der.eingeweihte.newsportal.validation.annotation.EntityId;
import der.eingeweihte.newsportal.validation.annotation.PageProp;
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
@RequestMapping(path = "/api/v1/news")
@RequiredArgsConstructor
@Validated
public class NewsController
{
    private final NewsService newsService;

    @Operation(
        summary = "Create a new news post",
        description = "A category must be match with '^[a-zA-Z\\d]+([\\-_][a-zA-Z\\d]+)*+$' regex " +
                          "and have no more then 20 characters; " +
                          "a header must be match with '^[\\w\\s-]+$' regex and have no more then 60 characters; " +
                          "a body must be match with '^[\\w\\s-]+$' regex and have no more then 2000 characters; " +
                          "an author auth token must be correct UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "The new news post was created; return that",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetNewsPostResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the news post's properties is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "User auth token is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PostMapping(path = "/new", produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<GetNewsPostResponse> createNewsPost(
        @RequestBody @Validated CreateNewsRequest requestDto
    )
    {
        var responseDto = newsService.createNewsPost(requestDto);
        var uri = URI.create(
            responseDto.getLink("self")
                .orElseThrow()
                .getHref()
        );

        return ResponseEntity.created(uri).body(responseDto);
    }

    @Operation(
        summary = "Get news post by ID",
        description = "ID must be correct UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "The news post by id was found; return that",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetNewsPostResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "The news post ID is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The news post ID is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping(produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<GetNewsPostResponse> getNewsPost(
        @RequestParam @EntityId String id
    )
    {
        var responseDto = newsService.getNewsPost(id);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(
        summary = "Get list of all news posts",
        description = "Returns pageable result, 'page' and 'size' params must be greater than 0; " +
                          "'postedBy' param must be a valid UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Return list of all news posts or empty list if nothing there",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetNewsListResponse.class)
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
    public ResponseEntity<GetNewsListResponse> getAllNewsPosts(
        @RequestParam(defaultValue = "1") @PageProp int page,
        @RequestParam(defaultValue = "50") @PageProp int size,
        @RequestParam(required = false) String hasCategory,
        @RequestParam(required = false) @EntityId(nullable = true) String postedBy
    )
    {
        var responseDto = newsService.getAllNewsPosts(page, size, hasCategory, postedBy);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(
        summary = "Update news post by ID",
        description = "ID and user auth token must be correct UUID; " +
                          "a category must be match with '^[a-zA-Z\\d]+([\\-_][a-zA-Z\\d]+)*+$' regex " +
                          "and have no more then 20 characters; " +
                          "a header must be match with '^[\\w\\s-]+$' regex and have no more then 60 characters; " +
                          "a body must be match with '^[\\w\\s-]+$' regex and have no more then 2000 characters. " +
                          "Only author might to update the news post"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "The news post was updated"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "At least one of the news post's properties is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "The user is not the author of this post",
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
    public ResponseEntity<?> updateNewsPost(
        @RequestParam @EntityId String id,
        @RequestBody @Validated UpdateNewsRequest requestDto
    )
    {
        newsService.updateNewsPost(id, requestDto);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Delete news post by ID",
        description = "ID must be correct UUID. Only author might to delete the news post"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "The news post was deleted"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "The news post ID is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "The user is not the author of this post",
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
    public ResponseEntity<?> deleteNewsPost(
        @RequestParam @EntityId String id,
        @RequestBody @Validated WithAuthTokenRequest requestDto
    )
    {
        newsService.deleteNewsPost(id, requestDto);
        return ResponseEntity.noContent().build();
    }
}
