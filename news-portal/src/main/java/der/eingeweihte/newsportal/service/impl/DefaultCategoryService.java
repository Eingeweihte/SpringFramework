package der.eingeweihte.newsportal.service.impl;

import der.eingeweihte.newsportal.controller.CategoryController;
import der.eingeweihte.newsportal.dto.category.request.CreateOrUpdateCategoryRequest;
import der.eingeweihte.newsportal.dto.category.response.GetCategoriesResponse;
import der.eingeweihte.newsportal.dto.category.response.GetCategoryResponse;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.mapper.CategoryMapper;
import der.eingeweihte.newsportal.repository.CategoryRepository;
import der.eingeweihte.newsportal.service.CategoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DefaultCategoryService implements CategoryService
{
    CategoryRepository categoryRepository;
    CategoryMapper categoryMapper;

    @Override
    public GetCategoryResponse createCategory(CreateOrUpdateCategoryRequest requestDto)
    {
        var categoryEntity = categoryMapper.toEntity(requestDto);
        var persistCategoryEntity = categoryRepository.save(categoryEntity);

        var response = categoryMapper.toResponse(persistCategoryEntity);

        return addLinks(response);
    }

    @Override
    public GetCategoryResponse getCategory(String id) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistCategoryEntity = categoryRepository.findById(uuid)
                                        .orElseThrow(() -> getDefMessageENFException(id));
        var response = categoryMapper.toResponse(persistCategoryEntity);

        return addLinks(response);
    }

    @Override
    public GetCategoriesResponse getCategories(int page, int pageSize)
    {
        var responsePage = categoryRepository.getAllByOrderByCategoryDesc(
            PageRequest.of(page - 1, pageSize)
        );
        var responseDto = new GetCategoriesResponse(
            responsePage.stream()
                .map(categoryMapper::toResponse)
                .toList()
        );

        return addLinks(responseDto, page, pageSize);
    }

    @Override
    public void updateCategory(String id, CreateOrUpdateCategoryRequest requestDto) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistCategoryEntity = categoryRepository.findById(uuid)
                                        .orElseThrow(() -> getDefMessageENFException(id));

        persistCategoryEntity.setCategory(requestDto.getCategory());

        categoryRepository.save(persistCategoryEntity);
    }

    @Override
    public void deleteCategory(String id) throws EntityNotFoundException
    {
        var uuid = UUID.fromString(id);
        var persistCategoryEntity = categoryRepository.findById(uuid)
                                        .orElseThrow(() -> getDefMessageENFException(id));

        categoryRepository.delete(persistCategoryEntity);
    }

    private EntityNotFoundException getDefMessageENFException(String id)
    {
        return new EntityNotFoundException("Category with id '" + id + "' is not found");
    }

    private GetCategoryResponse addLinks(GetCategoryResponse responseDto)
    {
        var method = methodOn(CategoryController.class)
                         .getCategory(responseDto.getId());
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }

    private GetCategoriesResponse addLinks(GetCategoriesResponse responseDto, int page, int size)
    {
        for (final var category : responseDto.getCategories())
            addLinks(category);

        var method = methodOn(CategoryController.class)
                         .getCategories(page, size);
        var link = linkTo(method).withSelfRel();
        responseDto.add(link);

        return responseDto;
    }
}
