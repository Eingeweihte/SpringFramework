package der.eingeweihte.newsportal.dto.category.request;

import der.eingeweihte.newsportal.validation.annotation.CategoryName;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateOrUpdateCategoryRequest
{
    @CategoryName
    String category;
}
