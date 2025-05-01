package der.eingeweihte.newsportal.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.hibernate.validator.HibernateValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig
{
    @Bean
    public Validator validator()
    {
        return Validation.byProvider(HibernateValidator.class)
                   .configure()
                   .failFast(true)
                   .buildValidatorFactory()
                   .getValidator();
    }
}
