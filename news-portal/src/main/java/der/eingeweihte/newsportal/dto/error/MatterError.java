package der.eingeweihte.newsportal.dto.error;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatterError
{
    private int status;
    private String reason;
    private String message;
    private String path;
}
