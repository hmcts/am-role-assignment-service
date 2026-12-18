package uk.gov.hmcts.reform.roleassignment;

import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import au.com.dius.pact.provider.junitsupport.loader.VersionSelector;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import uk.gov.hmcts.reform.roleassignment.controller.endpoints.GetAssignmentController;
import uk.gov.hmcts.reform.roleassignment.domain.model.RoleAssignment;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.RoleType;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.Status;
import uk.gov.hmcts.reform.roleassignment.domain.service.getroles.RetrieveRoleAssignmentOrchestrator;
import uk.gov.hmcts.reform.roleassignment.helper.TestDataBuilder;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@Provider("am_roleAssignment_getAssignment")
@PactBroker(scheme = "${PACT_BROKER_SCHEME:http}",
    host = "${PACT_BROKER_URL:localhost}", port = "${PACT_BROKER_PORT:9292}", consumerVersionSelectors = {
        @VersionSelector(tag = "master")})
public class GetActorByIdRoleAssignmentProviderTest extends AbstractRoleAssignmentProviderTest {

    @Autowired
    private RetrieveRoleAssignmentOrchestrator retrieveRoleAssignmentServiceMock;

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
        if (context != null) {
            // xui expects log/notes keys present as null (NON_NULL would omit them).
            context.setTarget(pactMockMvcTarget(JsonInclude.Include.ALWAYS, new GetAssignmentController(
                retrieveRoleAssignmentServiceMock
            )));
        }

    }

    @State({"An actor with provided id is available in role assignment service"})
    public void getActorByIdWithSuccess() throws Exception {
        setInitiMock();
    }

    private void setInitiMock() throws Exception {
        var actorId = "23486";
        // ORM/WA expect primaryLocation; xui expects baseLocation — fixture includes both.
        List<RoleAssignment> roleAssignments
            = TestDataBuilder.buildRoleAssignmentList_Custom(Status.LIVE, actorId, "attributes_xui_baseLocation.json",
                                                             RoleType.ORGANISATION, "senior-tribunal-caseworker");

        when(persistenceService.getAssignmentsByActor(anyString())).thenReturn(roleAssignments);
    }
}
