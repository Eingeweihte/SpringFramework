package der.eingeweihte.newsportal.dto.category.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class GetCategoryResponse extends RepresentationModel<GetCategoryResponse>
{
    private String id;
    private String name;
}
