package der.eingeweihte.newsportal.dto.category.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

import java.util.Collection;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class GetCategoriesResponse extends RepresentationModel<GetCategoriesResponse>
{
    private Collection<GetCategoryResponse> categories;
}
