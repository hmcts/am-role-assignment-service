package uk.gov.hmcts.reform.roleassignment.controller;

import com.opentable.db.postgres.embedded.EmbeddedPostgres;
import net.serenitybdd.annotations.WithTag;
import net.serenitybdd.annotations.WithTags;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.flyway.autoconfigure.FlywayDataSource;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import uk.gov.hmcts.reform.roleassignment.BaseTest;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.Map;

@ActiveProfiles("itest")
@ExtendWith({SerenityJUnit5Extension.class, SpringExtension.class})
@WithTags({@WithTag("testType:Integration")})
public abstract class BaseTestIntegration extends BaseTest {

    @TestConfiguration
    static class Configuration {

        @Bean
        public EmbeddedPostgres embeddedPostgres() throws IOException {
            return EmbeddedPostgres
                    .builder()
                    .start();
        }

        @Bean
        @Primary
        @FlywayDataSource
        public DataSource dataSource(@Autowired EmbeddedPostgres pg) {
            return pg.getPostgresDatabase(Map.of("stringtype", "unspecified"));
        }
    }

}
