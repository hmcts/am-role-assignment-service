package uk.gov.hmcts.reform.roleassignment;

import au.com.dius.pact.provider.junitsupport.IgnoreNoPactsToVerify;
import au.com.dius.pact.provider.spring.spring7.Spring7MockMvcTestTarget;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.cfg.ConstructorDetector;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.roleassignment.domain.service.common.PersistenceService;
import uk.gov.hmcts.reform.roleassignment.feignclients.DataStoreApi;
import uk.gov.hmcts.reform.roleassignment.util.CorrelationInterceptorUtil;
import uk.gov.hmcts.reform.roleassignment.util.SecurityUtils;

@ExtendWith(SpringExtension.class)
@Import(RoleAssignmentProviderTestConfiguration.class)
@IgnoreNoPactsToVerify
@TestPropertySource(properties = {
    "org.request.byPassOrgDroolRule=true",
    "roleassignment.query.size=20",
    "roleassignment.query.sizeinternal=100",
    "roleassignment.query.sortcolumn=id",
    "roleassignment.query.sortcolumnunique=id",
    "spring.cache.type=none",
    "ras.environment=pr"
})
public abstract class AbstractRoleAssignmentProviderTest {

    @MockitoBean
    protected PersistenceService persistenceService;

    @MockitoBean
    protected SecurityUtils securityUtils;

    @MockitoBean
    protected CorrelationInterceptorUtil correlationInterceptorUtil;

    @MockitoBean
    protected DataStoreApi dataStoreApi;

    @MockitoBean
    protected CacheManager cacheManager;

    /**
     * Pact standalone MockMvc ignores Boot {@code JacksonConfiguration} / {@code spring.jackson.*}.
     * Align converters with Boot 3 verification behaviour: omit nulls, allow omitted primitive
     * booleans, and write dates as numeric timestamps (xui/WA consumer matchers).
     */
    protected Spring7MockMvcTestTarget pactMockMvcTarget(Object... controllers) {
        Spring7MockMvcTestTarget testTarget = new Spring7MockMvcTestTarget();
        testTarget.setControllers(controllers);
        testTarget.setMessageConverters(bootLikeJacksonConverter());
        return testTarget;
    }

    private static JacksonJsonHttpMessageConverter bootLikeJacksonConverter() {
        JsonMapper mapper = JsonMapper.builder()
            .changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(JsonInclude.Include.NON_NULL))
            .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .constructorDetector(ConstructorDetector.DEFAULT.withAllowImplicitWithDefaultConstructor(false))
            .findAndAddModules()
            .build();
        return new JacksonJsonHttpMessageConverter(mapper);
    }
}
