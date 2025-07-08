package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.category.request.CreateOrUpdateCategoryRequest;
import der.eingeweihte.newsportal.dto.category.response.GetCategoriesResponse;
import der.eingeweihte.newsportal.dto.category.response.GetCategoryResponse;
import der.eingeweihte.newsportal.entity.CategoryEntity;
import der.eingeweihte.newsportal.exception.EntityNotFoundException;
import der.eingeweihte.newsportal.repository.CategoryRepository;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
@Component
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class CategoryMapper
{
    CategoryRepository categoryRepository;

    @Autowired
    private void setProps(CategoryRepository categoryRepository)
    {
        this.categoryRepository = categoryRepository;
    }

    @Mapping(target = "id", expression = "java(null)")
    @Mapping(target = "news", expression = "java(null)")
    public abstract CategoryEntity toEntity(CreateOrUpdateCategoryRequest request);

    public CategoryEntity toUpdatableEntity(String id, CreateOrUpdateCategoryRequest requestDto)
        throws EntityNotFoundException
    {
        if (id == null || requestDto == null)
            return null;

        var uuid = UUID.fromString(id);
        var persistCategoryEntity = categoryRepository.findById(uuid)
                                        .orElseThrow(
                                            () -> new EntityNotFoundException(
                                                "Category with id '" + id + "' is not found"
                                            )
                                        );
        persistCategoryEntity.setCategory(requestDto.getCategory());

        return persistCategoryEntity;
    }

    @Mapping(source = "category", target = "name")
    public abstract GetCategoryResponse toResponse(CategoryEntity categoryEntity);

    public GetCategoriesResponse toListResponse(List<CategoryEntity> categoryEntities)
    {
        if (categoryEntities == null)
            return null;

        return new GetCategoriesResponse(
            categoryEntities.stream()
                .map(this::toResponse)
                .toList()
        );
    }
}
