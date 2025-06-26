package der.eingeweihte.newsportal.controller;

import der.eingeweihte.newsportal.dto.category.request.CreateOrUpdateCategoryRequest;
import der.eingeweihte.newsportal.dto.category.response.GetCategoriesResponse;
import der.eingeweihte.newsportal.dto.category.response.GetCategoryResponse;
import der.eingeweihte.newsportal.service.CategoryService;
import der.eingeweihte.newsportal.validation.annotation.EntityId;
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

@RestController
@RequestMapping("/api/v1/category")
@RequiredArgsConstructor
@Validated
public class CategoryController
{
    private final CategoryService categoryService;

    @PostMapping(path = "/new", produces = { "application/hal+json" })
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

    @GetMapping(produces = { "application/hal+json" })
    public ResponseEntity<GetCategoryResponse> getCategory(
        @RequestParam @EntityId String id
    )
    {
        var responseDto = categoryService.getCategory(id);
        return ResponseEntity.ok(responseDto);
    }

    @GetMapping(path = "/list", produces = { "application/hal+json" })
    public ResponseEntity<GetCategoriesResponse> getCategories(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "50") int size
    )
    {
        var responseDto = categoryService.getCategories(page, size);
        return ResponseEntity.ok(responseDto);
    }

    @PutMapping
    public ResponseEntity<?> updateCategory(
        @RequestParam @EntityId String id,
        @RequestBody @Validated CreateOrUpdateCategoryRequest requestDto
    )
    {
        categoryService.updateCategory(id, requestDto);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteCategory(
        @RequestParam @EntityId String id
    )
    {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
