package uk.gov.hmcts.reform.roleassignment;

import org.kie.api.KieServices;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.StatelessKieSession;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import uk.gov.hmcts.reform.roleassignment.config.EnvironmentConfiguration;
import uk.gov.hmcts.reform.roleassignment.domain.service.common.ParseRequestService;
import uk.gov.hmcts.reform.roleassignment.domain.service.common.PersistenceService;
import uk.gov.hmcts.reform.roleassignment.domain.service.common.PrepareResponseService;
import uk.gov.hmcts.reform.roleassignment.domain.service.common.RetrieveDataService;
import uk.gov.hmcts.reform.roleassignment.domain.service.common.ValidationModelService;
import uk.gov.hmcts.reform.roleassignment.domain.service.createroles.CreateRoleAssignmentOrchestrator;
import uk.gov.hmcts.reform.roleassignment.domain.service.deleteroles.DeleteRoleAssignmentOrchestrator;
import uk.gov.hmcts.reform.roleassignment.domain.service.getroles.RetrieveRoleAssignmentOrchestrator;
import uk.gov.hmcts.reform.roleassignment.domain.service.queryroles.QueryRoleAssignmentOrchestrator;
import uk.gov.hmcts.reform.roleassignment.feignclients.DataStoreApi;
import uk.gov.hmcts.reform.roleassignment.util.CorrelationInterceptorUtil;
import uk.gov.hmcts.reform.roleassignment.util.PersistenceUtil;
import uk.gov.hmcts.reform.roleassignment.util.SecurityUtils;

import static org.mockito.Mockito.when;

@TestConfiguration
public class RoleAssignmentProviderTestConfiguration {

    private final KieServices kieServices = KieServices.Factory.get();

    @Bean
    @Primary
    public PersistenceService persistenceService() {
        return Mockito.mock(PersistenceService.class);
    }

    @Bean
    @Primary
    public PrepareResponseService getPrepareResponseService() {
        return new PrepareResponseService();
    }

    @Bean
    @Primary
    public CorrelationInterceptorUtil correlationInterceptorUtil() {
        return Mockito.mock(CorrelationInterceptorUtil.class);
    }

    @Bean
    @Primary
    public ParseRequestService getParseRequestService() {
        return new ParseRequestService();
    }

    @Bean
    public KieContainer kieContainer() {
        return kieServices.getKieClasspathContainer();
    }

    @Bean
    @Primary
    public SecurityUtils securityUtils() {
        return Mockito.mock(SecurityUtils.class);
    }

    @Bean
    public StatelessKieSession getStatelessKieSession(KieContainer kieContainer) {
        return kieContainer.newStatelessKieSession("role-assignment-validation-session");
    }

    @Bean
    @Primary
    public DataStoreApi dataStoreApi() {
        return Mockito.mock(DataStoreApi.class);
    }

    @Bean
    @Primary
    public CacheManager cacheManager() {
        return Mockito.mock(CacheManager.class);
    }

    @Bean
    @Primary
    public RetrieveDataService getRetrieveDataService(DataStoreApi dataStoreApi, CacheManager cacheManager) {
        return new RetrieveDataService(dataStoreApi, cacheManager);
    }

    @Bean
    @Primary
    public ValidationModelService getValidationModelService(StatelessKieSession statelessKieSession,
                                                            RetrieveDataService retrieveDataService,
                                                            PersistenceService persistenceService,
                                                            EnvironmentConfiguration environmentConfiguration) {
        return new ValidationModelService(statelessKieSession,
                                          retrieveDataService,
                                          persistenceService,
                                          environmentConfiguration);
    }

    @Bean
    @Primary
    public PersistenceUtil getPersistenceUtil() {
        return new PersistenceUtil();
    }

    @Bean
    @Primary
    public RetrieveRoleAssignmentOrchestrator getListOfRoles(PersistenceService persistenceService,
                                                             PrepareResponseService prepareResponseService) {
        return new RetrieveRoleAssignmentOrchestrator(persistenceService, prepareResponseService);
    }

    @Bean
    @Primary
    public CreateRoleAssignmentOrchestrator createRoleAssignment(ParseRequestService parseRequestService,
                                                                 PrepareResponseService prepareResponseService,
                                                                 PersistenceService persistenceService,
                                                                 ValidationModelService validationModelService,
                                                                 PersistenceUtil persistenceUtil) {
        return new CreateRoleAssignmentOrchestrator(parseRequestService, prepareResponseService,
                                                    persistenceService, validationModelService,
                                                    persistenceUtil
        );
    }

    @Bean
    @Primary
    public QueryRoleAssignmentOrchestrator retrieveRoleAssignmentsByQueryRequest(
        PersistenceService persistenceService) {
        return new QueryRoleAssignmentOrchestrator(persistenceService);
    }

    @Bean
    @Primary
    public DeleteRoleAssignmentOrchestrator deleteRoleAssignment(PersistenceService persistenceService,
                                                                 ParseRequestService parseRequestService,
                                                                 ValidationModelService validationModelService,
                                                                 PersistenceUtil persistenceUtil) {
        return new DeleteRoleAssignmentOrchestrator(persistenceService, parseRequestService,
                                                    validationModelService, persistenceUtil
        );
    }

    @Bean
    @Primary
    public EnvironmentConfiguration getEnvironmentConfiguration() {
        EnvironmentConfiguration environmentConfiguration = Mockito.mock(EnvironmentConfiguration.class);
        when(environmentConfiguration.getEnvironment()).thenReturn("pr");
        return environmentConfiguration;
    }

}
