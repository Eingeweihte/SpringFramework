package der.eingeweihte.contacts.config;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * It is the {@link Configuration @Configuration}, which responsible for exclude the {@link DataSourceAutoConfiguration}
 * bean in order to prevent attempts to connect to a DBMS when using an in-memory repository implementation. <br>
 * This bean is eligible for registration only if profile 'in-memory' is active.
 *
 * @see Profile @Profile
 */
@Configuration
@EnableAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
@Profile("in-memory")
public class UsingInMemoryProfileAppConfig { }
