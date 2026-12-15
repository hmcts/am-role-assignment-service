package uk.gov.hmcts.reform.roleassignment.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.ConstructorDetector;
import tools.jackson.databind.json.JsonMapper;
import uk.gov.hmcts.reform.roleassignment.domain.model.AssignmentRequest;
import uk.gov.hmcts.reform.roleassignment.domain.model.Case;
import uk.gov.hmcts.reform.roleassignment.domain.model.Request;
import uk.gov.hmcts.reform.roleassignment.domain.model.RoleAssignment;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.ActorIdType;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.Classification;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.GrantType;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.RoleCategory;
import uk.gov.hmcts.reform.roleassignment.domain.model.enums.RoleType;

import java.io.IOException;
import java.io.InputStream;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Golden Jackson 3 round trips for Boot 4 migration data-integrity gates.
 * Uses production {@link JacksonUtils#MAPPER} and a Boot-like JsonMapper matching
 * {@link uk.gov.hmcts.reform.roleassignment.config.JacksonConfiguration}.
 */
class JacksonGoldenRoundTripTest {

    private static final ObjectMapper BOOT_LIKE_MAPPER = JsonMapper.builder()
        .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        .constructorDetector(ConstructorDetector.DEFAULT.withAllowImplicitWithDefaultConstructor(false))
        .findAndAddModules()
        .build();

    private final JsonBConverter jsonBConverter = new JsonBConverter();

    @Test
    @DisplayName("AssignmentRequest fixture round-trips via JacksonUtils.MAPPER")
    void assignmentRequest_roundTrip_jacksonUtils() throws IOException {
        JsonNode golden = readTree("assignmentRequest.json");
        AssignmentRequest request = JacksonUtils.MAPPER.treeToValue(golden, AssignmentRequest.class);

        assertAssignmentRequestShape(request);

        JsonNode rewritten = JacksonUtils.MAPPER.valueToTree(request);
        assertEquals(golden.get("roleRequest").get("assignerId").asString(),
                     rewritten.get("roleRequest").get("assignerId").asString());
        assertEquals(golden.get("roleRequest").get("process").asString(),
                     rewritten.get("roleRequest").get("process").asString());
        assertEquals(golden.get("roleRequest").get("reference").asString(),
                     rewritten.get("roleRequest").get("reference").asString());
        assertEquals(golden.get("roleRequest").get("replaceExisting").asBoolean(),
                     rewritten.get("roleRequest").get("replaceExisting").asBoolean());
        assertEquals(2, rewritten.get("requestedRoles").size());
        assertRolePayloadPreserved(golden.get("requestedRoles").get(0), rewritten.get("requestedRoles").get(0));
        assertRolePayloadPreserved(golden.get("requestedRoles").get(1), rewritten.get("requestedRoles").get(1));
    }

    @Test
    @DisplayName("AssignmentRequest fixture round-trips via Boot-like JsonMapper")
    void assignmentRequest_roundTrip_bootLikeMapper() throws IOException {
        JsonNode golden = readTree("assignmentRequest.json");
        AssignmentRequest request = BOOT_LIKE_MAPPER.treeToValue(golden, AssignmentRequest.class);

        assertAssignmentRequestShape(request);

        AssignmentRequest again = BOOT_LIKE_MAPPER.readValue(
            BOOT_LIKE_MAPPER.writeValueAsString(request), AssignmentRequest.class);
        assertEquals(request.getRequest().getAssignerId(), again.getRequest().getAssignerId());
        assertEquals(request.getRequestedRoles().size(), again.getRequestedRoles().size());
        RoleAssignment first = request.getRequestedRoles().iterator().next();
        RoleAssignment firstAgain = again.getRequestedRoles().iterator().next();
        assertEquals(first.getActorId(), firstAgain.getActorId());
        assertEquals(first.getBeginTime(), firstAgain.getBeginTime());
        assertEquals(first.getAttributes().get("caseId").asString(),
                     firstAgain.getAttributes().get("caseId").asString());
    }

    @Test
    @DisplayName("roleRequest.json round-trips into Request")
    void roleRequest_roundTrip() throws IOException {
        JsonNode golden = readTree("roleRequest.json");
        Request request = JacksonUtils.MAPPER.treeToValue(golden, Request.class);

        assertEquals("52aa3810-af1f-11ea-b3de-0242ac130004", request.getAssignerId());
        assertEquals("Process1", request.getProcess());
        assertEquals("Siva-0001", request.getReference());
        assertFalse(request.isReplaceExisting());

        JsonNode rewritten = JacksonUtils.MAPPER.valueToTree(request);
        assertEquals(golden.get("assignerId").asString(), rewritten.get("assignerId").asString());
        assertEquals(golden.get("process").asString(), rewritten.get("process").asString());
        assertEquals(golden.get("reference").asString(), rewritten.get("reference").asString());
        assertEquals(golden.get("replaceExisting").asBoolean(), rewritten.get("replaceExisting").asBoolean());
    }

    @Test
    @DisplayName("requestedRoles.json round-trips RoleAssignment list with UTC dates")
    void requestedRoles_roundTrip_withUtcDates() throws IOException {
        JsonNode golden = readTree("requestedRoles.json");
        List<RoleAssignment> roles = JacksonUtils.MAPPER.convertValue(golden, new TypeReference<>() {
        });

        assertEquals(2, roles.size());
        RoleAssignment first = roles.get(0);
        assertEquals(ActorIdType.IDAM, first.getActorIdType());
        assertEquals(RoleType.CASE, first.getRoleType());
        assertEquals(GrantType.SPECIFIC, first.getGrantType());
        assertEquals(ZoneId.of("UTC"), first.getBeginTime().getZone());
        assertEquals(ZoneId.of("UTC"), first.getEndTime().getZone());
        assertEquals(2050, first.getBeginTime().getYear());

        JsonNode rewritten = JacksonUtils.MAPPER.valueToTree(roles);
        assertRolePayloadPreserved(golden.get(0), rewritten.get(0));
        assertRolePayloadPreserved(golden.get(1), rewritten.get(1));
    }

    @Test
    @DisplayName("CCD Case snake_case naming is preserved; camelCase Java names stay off the wire")
    void case_snakeCase_naming_roundTrip() throws IOException {
        JsonNode golden = readTree("golden/ccdCase.json");
        Case ccdCase = JacksonUtils.MAPPER.treeToValue(golden, Case.class);

        assertEquals("1607103938250138", ccdCase.getId());
        assertEquals("IA", ccdCase.getJurisdiction());
        assertEquals("Asylum", ccdCase.getCaseTypeId());
        assertEquals(Classification.PUBLIC, ccdCase.getSecurityClassification());
        assertEquals("1", ccdCase.getRegion());
        assertEquals("12345", ccdCase.getBaseLocation());

        JsonNode rewritten = JacksonUtils.MAPPER.valueToTree(ccdCase);
        assertTrue(rewritten.has("case_type"), "wire must keep CCD snake_case case_type");
        assertTrue(rewritten.has("security_classification"));
        assertTrue(rewritten.has("data_classification"));
        assertTrue(rewritten.has("created_on"));
        assertTrue(rewritten.has("last_modified_on"));
        assertFalse(rewritten.has("caseTypeId"), "must not emit Java property name caseTypeId");
        assertFalse(rewritten.has("securityClassification"),
                    "must not emit Java property name securityClassification");
        assertEquals("Asylum", rewritten.get("case_type").asString());
        assertEquals("PUBLIC", rewritten.get("security_classification").asString());
        assertFalse(rewritten.has("unknownCcdField"), "unknown fields must not be re-emitted");

        Case again = BOOT_LIKE_MAPPER.treeToValue(rewritten, Case.class);
        assertEquals(ccdCase.getCaseTypeId(), again.getCaseTypeId());
        assertEquals(ccdCase.getSecurityClassification(), again.getSecurityClassification());
    }

    @Test
    @DisplayName("Unknown properties are ignored; omitted primitives default without FAIL_ON_NULL")
    void unknownAndOmittedFields_areCompatible() throws IOException {
        String payload = """
            {
              "roleRequest": {
                "assignerId": "52aa3810-af1f-11ea-b3de-0242ac130004",
                "process": "Process1",
                "reference": "ref-1",
                "unexpectedFutureField": true
              },
              "requestedRoles": [
                {
                  "actorIdType": "IDAM",
                  "actorId": "003352d0-e699-48bc-b6f5-5810411e60af",
                  "roleType": "ORGANISATION",
                  "roleName": "caseworker",
                  "roleCategory": "LEGAL_OPERATIONS",
                  "classification": "PUBLIC",
                  "grantType": "STANDARD",
                  "extraIgnored": "drop-me"
                }
              ]
            }
            """;

        AssignmentRequest request = JacksonUtils.MAPPER.readValue(payload, AssignmentRequest.class);
        assertFalse(request.getRequest().isReplaceExisting());
        RoleAssignment role = request.getRequestedRoles().iterator().next();
        assertFalse(role.isReadOnly());
        assertEquals(RoleCategory.LEGAL_OPERATIONS, role.getRoleCategory());
        assertEquals(RoleType.ORGANISATION, role.getRoleType());

        AssignmentRequest viaBoot = BOOT_LIKE_MAPPER.readValue(payload, AssignmentRequest.class);
        assertFalse(viaBoot.getRequest().isReplaceExisting());
        assertFalse(viaBoot.getRequestedRoles().iterator().next().isReadOnly());
    }

    @Test
    @DisplayName("JsonBConverter round-trips attributes.json for JSON column path")
    void jsonBConverter_attributes_roundTrip() throws IOException {
        JsonNode attributes = readTree("attributes.json");
        String column = jsonBConverter.convertToDatabaseColumn(attributes);
        assertNotNull(column);
        assertTrue(column.contains("\"caseId\""));
        assertTrue(column.contains("1234567890123456"));

        JsonNode restored = jsonBConverter.convertToEntityAttribute(column);
        assertEquals(attributes, restored);
        assertEquals("IA", restored.get("jurisdiction").asString());
        assertEquals("SALARIED", restored.get("contractType").asString());
    }

    @Test
    @DisplayName("Pre-migration style ZonedDateTime strings deserialize to UTC")
    void zonedDateTime_utcDeserializer_preservesInstant() throws IOException {
        String roleJson = """
            {
              "actorIdType": "IDAM",
              "actorId": "003352d0-e699-48bc-b6f5-5810411e60af",
              "roleType": "CASE",
              "roleName": "JUDGE",
              "roleCategory": "JUDICIAL",
              "classification": "PUBLIC",
              "grantType": "SPECIFIC",
              "readOnly": false,
              "beginTime": "2021-01-01T00:00:00+01:00",
              "endTime": "2022-12-01T00:00Z"
            }
            """;

        RoleAssignment role = JacksonUtils.MAPPER.readValue(roleJson, RoleAssignment.class);
        assertEquals(ZoneId.of("UTC"), role.getBeginTime().getZone());
        assertEquals(2020, role.getBeginTime().getYear());
        assertEquals(23, role.getBeginTime().getHour());
        assertEquals(ZoneId.of("UTC"), role.getEndTime().getZone());
        assertEquals(2022, role.getEndTime().getYear());
    }

    private static void assertAssignmentRequestShape(AssignmentRequest request) {
        assertNotNull(request.getRequest());
        assertEquals("52aa3810-af1f-11ea-b3de-0242ac130004", request.getRequest().getAssignerId());
        assertEquals("Process1", request.getRequest().getProcess());
        assertEquals("Siva-0001", request.getRequest().getReference());
        assertFalse(request.getRequest().isReplaceExisting());
        assertEquals(2, request.getRequestedRoles().size());

        RoleAssignment first = request.getRequestedRoles().iterator().next();
        assertEquals(ActorIdType.IDAM, first.getActorIdType());
        assertEquals(RoleType.CASE, first.getRoleType());
        assertEquals("JUDGE", first.getRoleName());
        assertEquals(RoleCategory.JUDICIAL, first.getRoleCategory());
        assertEquals(Classification.PUBLIC, first.getClassification());
        assertEquals(GrantType.SPECIFIC, first.getGrantType());
        assertFalse(first.isReadOnly());
        assertEquals(ZoneId.of("UTC"), first.getBeginTime().getZone());
        assertEquals("divorce", first.getAttributes().get("jurisdiction").asString());
        assertEquals("1234567890123456", first.getAttributes().get("caseId").asString());
        assertTrue(first.getNotes().isArray());
        assertEquals(2, first.getNotes().size());
    }

    private static void assertRolePayloadPreserved(JsonNode expected, JsonNode actual) {
        assertEquals(expected.get("actorId").asString(), actual.get("actorId").asString());
        assertEquals(expected.get("actorIdType").asString(), actual.get("actorIdType").asString());
        assertEquals(expected.get("roleType").asString(), actual.get("roleType").asString());
        assertEquals(expected.get("roleName").asString(), actual.get("roleName").asString());
        assertEquals(expected.get("roleCategory").asString(), actual.get("roleCategory").asString());
        assertEquals(expected.get("classification").asString(), actual.get("classification").asString());
        assertEquals(expected.get("grantType").asString(), actual.get("grantType").asString());
        assertEquals(expected.get("readOnly").asBoolean(), actual.get("readOnly").asBoolean());
        assertEquals(expected.get("attributes").get("caseId").asString(),
                     actual.get("attributes").get("caseId").asString());
        assertEquals(expected.get("attributes").get("jurisdiction").asString(),
                     actual.get("attributes").get("jurisdiction").asString());
        assertEquals(expected.get("notes").size(), actual.get("notes").size());
        assertNotNull(actual.get("beginTime"));
        assertNotNull(actual.get("endTime"));
    }

    private static JsonNode readTree(String classpathResource) throws IOException {
        try (InputStream inputStream = JacksonGoldenRoundTripTest.class.getClassLoader()
            .getResourceAsStream(classpathResource)) {
            assertNotNull(inputStream, "Missing test resource: " + classpathResource);
            return JacksonUtils.MAPPER.readTree(inputStream);
        }
    }
}
