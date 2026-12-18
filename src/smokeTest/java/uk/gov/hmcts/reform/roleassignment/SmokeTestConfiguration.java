package uk.gov.hmcts.reform.roleassignment;

import com.opentable.db.postgres.embedded.EmbeddedPostgres;
import org.springframework.boot.flyway.autoconfigure.FlywayDataSource;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.Map;

@TestConfiguration
public class SmokeTestConfiguration {

    @Bean
    public EmbeddedPostgres embeddedPostgres() throws IOException {
        return EmbeddedPostgres
            .builder()
            .start();
    }

    @Bean
    @Primary
    @FlywayDataSource
    public DataSource dataSource(EmbeddedPostgres pg) {
        return pg.getPostgresDatabase(Map.of("stringtype", "unspecified"));
    }
}
