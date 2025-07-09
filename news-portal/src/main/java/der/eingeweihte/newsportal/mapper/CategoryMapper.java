package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.category.request.CreateOrUpdateCategoryRequest;
import der.eingeweihte.newsportal.dto.category.response.GetCategoriesResponse;
import der.eingeweihte.newsportal.dto.category.response.GetCategoryResponse;
import der.eingeweihte.newsportal.entity.CategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper(
    componentModel = ComponentModel.SPRING,
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
@Component
public abstract class CategoryMapper
{
    @Mapping(target = "id", expression = "java(null)")
    @Mapping(target = "news", expression = "java(null)")
    public abstract CategoryEntity toEntity(CreateOrUpdateCategoryRequest request);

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
