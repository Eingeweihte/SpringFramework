package der.eingeweihte.newsportal.controller.impl;

import der.eingeweihte.newsportal.controller.CategoryOperations;
import der.eingeweihte.newsportal.dto.category.request.CreateOrUpdateCategoryRequest;
import der.eingeweihte.newsportal.dto.category.response.GetCategoriesResponse;
import der.eingeweihte.newsportal.dto.category.response.GetCategoryResponse;
import der.eingeweihte.newsportal.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CategoryController implements CategoryOperations
{
    private final CategoryService categoryService;

    @Override
    public GetCategoryResponse createCategory(CreateOrUpdateCategoryRequest requestDto)
    {
        return categoryService.createCategory(requestDto);
    }

    @Override
    public GetCategoryResponse getCategory(String id)
    {
        return categoryService.getCategory(id);
    }

    @Override
    public GetCategoriesResponse getCategories(int page, int size)
    {
        return categoryService.getCategories(page, size);
    }

    @Override
    public void updateCategory(String id, CreateOrUpdateCategoryRequest requestDto)
    {
        categoryService.updateCategory(id, requestDto);
    }

    @Override
    public void deleteCategory(String id)
    {
        categoryService.deleteCategory(id);
    }
}
