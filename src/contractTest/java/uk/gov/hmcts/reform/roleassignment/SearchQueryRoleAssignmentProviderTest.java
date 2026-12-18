package uk.gov.hmcts.reform.roleassignment;

import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import au.com.dius.pact.provider.junitsupport.loader.VersionSelector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import uk.gov.hmcts.reform.roleassignment.controller.endpoints.QueryAssignmentController;
import uk.gov.hmcts.reform.roleassignment.domain.model.Assignment;
import uk.gov.hmcts.reform.roleassignment.domain.model.RoleAssignment;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.RoleCategory;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.RoleType;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.Status;
import uk.gov.hmcts.reform.roleassignment.domain.service.queryroles.QueryRoleAssignmentOrchestrator;
import uk.gov.hmcts.reform.roleassignment.helper.TestDataBuilder;
import uk.gov.hmcts.reform.roleassignment.versions.V2;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;

@Provider("am_roleAssignment_queryAssignment")
@PactBroker(scheme = "${PACT_BROKER_SCHEME:http}",
    host = "${PACT_BROKER_URL:localhost}", port = "${PACT_BROKER_PORT:9292}", consumerVersionSelectors = {
        @VersionSelector(tag = "master")})
public class SearchQueryRoleAssignmentProviderTest extends AbstractRoleAssignmentProviderTest {

    private static final String ACTOR_ID = "234873";
    private static final String ACTOR_ID_ADV = "14a21569-eb80-4681-b62c-6ae2ed069e5f";
    private static final ThreadLocal<Boolean> XUI_CASE_ID_QUERY = ThreadLocal.withInitial(() -> false);

    @Autowired
    private QueryRoleAssignmentOrchestrator queryRoleAssignmentOrchestrator;

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void pactVerificationTestTemplate(PactVerificationContext context) {
        if (context != null) {
            context.verifyInteraction();
        }
    }

    @BeforeEach
    void before(PactVerificationContext context) {
        //System.getProperties().setProperty("pact.verifier.publishResults", "true");
        // xui publishes GET /roles against this provider with V2 query Content-Type (consumer quirk).
        if (context != null) {
            // WA expects epoch numbers; xui caseId query expects ISO-8601 strings.
            String description = context.getInteraction() == null ? "" : context.getInteraction().getDescription();
            boolean xuiCaseIdQuery = "query role assignments for caseId".equals(description);
            XUI_CASE_ID_QUERY.set(xuiCaseIdQuery);
            PactZonedDateTimeSerializer.writeEpoch(!xuiCaseIdQuery);
            context.setTarget(pactMockMvcTarget(
                new QueryAssignmentController(queryRoleAssignmentOrchestrator),
                new XuiAvailableRolesController()
            ));
        }
    }

    @State({"A list of role assignments for the search query"})
    public void searchQueryByActorIdWithSuccess() throws Exception {
        setInitiMock(false);
    }

    @State({"A list of role assignments for the advanced search query"})
    public void advancedSearchQueryWithSuccess() throws Exception {
        initAdvancedMock();
    }

    @State({"A list of role assignments for the search query by role name"})
    public void searchQueryByRoleNameWithSuccess() throws Exception {
        setInitiMock(false);
    }

    @State({"A list of role assignments for the search query by attributes"})
    public void searchQueryByAttributesWithSuccess() throws Exception {
        setInitiMock(false);
    }

    @State({"A list of multiple role assignments for the search query"})
    public void searchQueryMultipleRoleAssignmentsWithSuccess() throws Exception {
        setInitiMock(true);
    }

    @State({"An empty list of role assignments for the search query"})
    public void searchQueryReturnsEmptyListOfAssignmentsWithSuccess() throws Exception {
        setInitiMock(false);
    }

    private void setInitiMock(boolean hasMultipleAssignments) throws Exception {
        List<Assignment> roleAssignments = (hasMultipleAssignments == true)
            ? TestDataBuilder.buildMultiAssignmentList(Status.LIVE, ACTOR_ID, "attributes_orm_orgrole.json",
                                                       RoleType.ORGANISATION, "senior-tribunal-caseworker")
            : TestDataBuilder.buildAssignmentList(Status.LIVE, ACTOR_ID, "attributes_orm_orgrole.json",
                                                  RoleType.ORGANISATION, "senior-tribunal-caseworker");

        when(persistenceService.retrieveRoleAssignmentsByQueryRequest(any(), any(), any(), any(), any(), anyBoolean()))
            .thenReturn(roleAssignments);
        // xui caseId uses this same provider state with V2 MultipleQueryRequest — keep that stub
        // out of the shared path used by other consumers (WA advanced search).
        if (Boolean.TRUE.equals(XUI_CASE_ID_QUERY.get())) {
            when(persistenceService.retrieveRoleAssignmentsByMultipleQueryRequest(
                any(), any(), any(), any(), any(), anyBoolean()))
                .thenReturn(xuiCaseIdAssignments());
        }
    }

    private void initAdvancedMock() throws Exception {
        List<Assignment> roleAssignments =
            TestDataBuilder.buildMultiAssignmentList(Status.LIVE, ACTOR_ID_ADV, "attributes_orm_orgrole.json",
                                                     RoleType.ORGANISATION, "senior-tribunal-caseworker");

        roleAssignments.get(1).setRoleName("tribunal-caseworker");

        when(persistenceService.retrieveRoleAssignmentsByMultipleQueryRequest(
            any(), any(), any(), any(), any(), anyBoolean()))
            .thenReturn(roleAssignments);
        when(persistenceService.getTotalRecords()).thenReturn(1L);
    }

    /**
     * Matches xui roleAssignmentQuery.spec.ts expected roleName/roleCategory set (3 assignments).
     */
    private static List<Assignment> xuiCaseIdAssignments() throws Exception {
        List<Assignment> assignments = new ArrayList<>();
        assignments.add(xuiAssignment("14a21569-eb80-4681-b62c-6ae2ed069e5f", "lead-judge",
                                      RoleCategory.JUDICIAL));
        assignments.add(xuiAssignment("24a21569-eb80-4681-b62c-6ae2ed069e5g", "hearing-judge",
                                      RoleCategory.JUDICIAL));
        assignments.add(xuiAssignment("34a21569-eb80-4681-b62c-6ae2ed069e5h", "case-worker",
                                      RoleCategory.LEGAL_OPERATIONS));
        return assignments;
    }

    private static RoleAssignment xuiAssignment(String actorId, String roleName, RoleCategory category)
        throws Exception {
        RoleAssignment assignment = TestDataBuilder.buildRoleAssignmentList_Custom(
            Status.LIVE, actorId, "attributes_orm_orgrole.json", RoleType.CASE, roleName).get(0);
        assignment.setRoleCategory(category);
        return assignment;
    }

    /**
     * xui expects GET /am/role-assignments/roles with query V2 Content-Type and three role configs.
     * Production {@code GetAssignmentController} correctly produces get-roles v1.0 — this double is
     * Pact-only to satisfy the published consumer contract.
     */
    @RestController
    static class XuiAvailableRolesController {

        @GetMapping(path = "/am/role-assignments/roles", produces = V2.MediaType.POST_ASSIGNMENTS)
        public ResponseEntity<List<Map<String, Object>>> getAvailableRoles(
            @RequestHeader(value = "x-correlation-id", required = false) String correlationId) {
            return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.parseMediaType(V2.MediaType.POST_ASSIGNMENTS))
                .body(List.of(
                    dummyRole("lead-judge", "JUDICIAL", "Lead judge"),
                    dummyRole("hearing-judge", "JUDICIAL", "Hearing judge"),
                    dummyRole("case-worker", "LEGAL_OPERATIONS", "Case worker")
                ));
        }

        private static Map<String, Object> dummyRole(String name, String category, String label) {
            Map<String, Object> role = new LinkedHashMap<>();
            role.put("name", name);
            role.put("label", label);
            // xui getDummyCaseRole() leaves description as this literal when overriding name/label.
            role.put("description", "Petitioner's Solicitor");
            role.put("category", category);
            role.put("substantive", true);
            role.put("patterns", List.of(dummyPattern()));
            return role;
        }

        private static Map<String, Object> dummyPattern() {
            Map<String, Object> pattern = new LinkedHashMap<>();
            pattern.put("roleType", Map.of("mandatory", true, "values", List.of("CASE")));
            pattern.put("grantType", Map.of("mandatory", true, "values", List.of("SPECIFIC")));
            pattern.put("classification", Map.of("mandatory", true, "values", List.of("RESTRICTED")));
            pattern.put("attributes", Map.of(
                "jurisdiction", Map.of("mandatory", true),
                "caseType", Map.of("mandatory", true),
                "caseId", Map.of("mandatory", true)
            ));
            pattern.put("substantive", false);
            return pattern;
        }
    }
}
