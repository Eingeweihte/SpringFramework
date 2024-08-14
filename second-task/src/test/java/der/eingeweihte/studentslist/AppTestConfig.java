package der.eingeweihte.studentslist;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.Random;

@TestConfiguration
public class AppTestConfig
{
    @Bean
    public Random random()
    {
        return new Random();
    }
}
