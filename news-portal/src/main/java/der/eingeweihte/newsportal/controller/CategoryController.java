package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.category.request.CreateOrUpdateCategoryRequest;
import der.eingeweihte.newsportal.dto.category.response.GetCategoriesResponse;
import der.eingeweihte.newsportal.dto.category.response.GetCategoryResponse;
import der.eingeweihte.newsportal.dto.error.ErrorResponse;
import der.eingeweihte.newsportal.service.CategoryService;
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
@RequestMapping("/api/v1/category")
@RequiredArgsConstructor
@Validated
public class CategoryController
{
    private final CategoryService categoryService;

    @Operation(
        summary = "Create a new category",
        description = "A category name must be match with '^[a-zA-Z\\d]+([\\-_][a-zA-Z\\d]+)*+$' regex " +
                          "and have no more than 20 characters"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "The new category was created; return that",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetCategoryResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "The category name is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PostMapping(path = "/new", produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<GetCategoryResponse> createCategory(
        @RequestBody @Validated CreateOrUpdateCategoryRequest requestDto
    )
    {
        var responseDto = categoryService.createCategory(requestDto);
        var uri = URI.create(
            responseDto.getLink("self")
                .orElseThrow()
                .getHref()
        );

        return ResponseEntity.created(uri).body(responseDto);
    }

    @Operation(
        summary = "Get category by ID",
        description = "ID must be correct UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "The category by id was found; return that",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetCategoryResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "The category ID is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The category ID is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping(produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<GetCategoryResponse> getCategory(
        @RequestParam @EntityId String id
    )
    {
        var responseDto = categoryService.getCategory(id);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(
        summary = "Get list of all categories",
        description = "Returns pageable result, 'page' and 'size' params must be greater than 0"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Return list of all categories or empty list if nothing there",
            content = @Content(
                mediaType = HAL_JSON_VALUE,
                schema = @Schema(implementation = GetCategoriesResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Pageable properties is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @GetMapping(path = "/list", produces = { HAL_JSON_VALUE, APPLICATION_JSON_VALUE })
    public ResponseEntity<GetCategoriesResponse> getCategories(
        @RequestParam(defaultValue = "1") @PageProp int page,
        @RequestParam(defaultValue = "50") @PageProp int size
    )
    {
        var responseDto = categoryService.getCategories(page, size);
        return ResponseEntity.ok(responseDto);
    }

    @Operation(
        summary = "Update category by ID",
        description = "ID must be correct UUID; " +
                          "a category name must be match with '^[a-zA-Z\\d]+([\\-_][a-zA-Z\\d]+)*+$' regex" +
                          "and have no more than 20 characters"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "The category was updated"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "The category ID is not valid; the category name is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The category ID is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @PutMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateCategory(
        @RequestParam @EntityId String id,
        @RequestBody @Validated CreateOrUpdateCategoryRequest requestDto
    )
    {
        categoryService.updateCategory(id, requestDto);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Delete category by ID",
        description = "ID must be correct UUID"
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "204",
            description = "The category was deleted"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "The category ID is not valid",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "The category ID is not found",
            content = @Content(
                mediaType = APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ErrorResponse.class)
            )
        )
    })
    @DeleteMapping(produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deleteCategory(
        @RequestParam @EntityId String id
    )
    {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
