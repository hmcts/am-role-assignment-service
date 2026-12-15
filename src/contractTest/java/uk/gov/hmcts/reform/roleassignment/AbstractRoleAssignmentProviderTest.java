package uk.gov.hmcts.reform.roleassignment;

import au.com.dius.pact.provider.junitsupport.IgnoreNoPactsToVerify;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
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
}
