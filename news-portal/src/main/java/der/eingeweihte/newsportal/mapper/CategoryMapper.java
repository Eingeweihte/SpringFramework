package der.eingeweihte.newsportal.mapper;

import der.eingeweihte.newsportal.dto.category.request.CudCategoryRequest;
import der.eingeweihte.newsportal.dto.category.response.GetCategoryResponse;
import der.eingeweihte.newsportal.entity.CategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.stereotype.Component;

@Mapper(
    componentModel = "spring",
    nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
@Component
public interface CategoryMapper
{
    CategoryEntity toEntity(CudCategoryRequest cudCategoryRequest);

    @Mapping(source = "category", target = "name")
    GetCategoryResponse toResponse(CategoryEntity categoryEntity);
}
