package der.eingeweihte.studentslist;

import org.jline.utils.AttributedString;
import org.springframework.context.annotation.Configuration;
import org.springframework.shell.jline.PromptProvider;

@Configuration
public class ShellPromptConfig implements PromptProvider
{
    @Override
    public AttributedString getPrompt()
    {
        String username = System.getProperty("user.name", "spring-shell");
        return new AttributedString(username + "@students-list > ");
    }
}
