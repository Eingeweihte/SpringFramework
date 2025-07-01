package der.eingeweihte.newsportal.dto.news.request;

import der.eingeweihte.newsportal.validation.annotation.AuthToken;
import der.eingeweihte.newsportal.validation.annotation.CategoryName;
import der.eingeweihte.newsportal.validation.annotation.NewsBody;
import der.eingeweihte.newsportal.validation.annotation.NewsHeader;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateNewsRequest
{
    @CategoryName(nullable = true)
    String category;

    @NewsHeader(nullable = true)
    String header;

    @NewsBody(nullable = true)
    String body;

    @AuthToken
    String authorAuthToken;
}
