package der.eingeweihte.newsportal.service;

import der.eingeweihte.newsportal.dto.category.request.CreateOrUpdateCategoryRequest;
import der.eingeweihte.newsportal.dto.category.response.GetCategoriesResponse;
import der.eingeweihte.newsportal.dto.category.response.GetCategoryResponse;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import org.springframework.stereotype.Service;

@Service
public interface CategoryService
{
    GetCategoryResponse createCategory(CreateOrUpdateCategoryRequest requestDto);

    GetCategoryResponse getCategory(String id) throws EntityNotFoundException;

    GetCategoriesResponse getCategories(int page, int pageSize);

    void updateCategory(String id, CreateOrUpdateCategoryRequest requestDto) throws EntityNotFoundException;

    void deleteCategory(String id) throws EntityNotFoundException;
}
