package der.eingeweihte.newsportal.dto.category.request;

import der.eingeweihte.newsportal.validation.annotation.CategoryName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrUpdateCategoryRequest
{
    @CategoryName
    private String category;
}
