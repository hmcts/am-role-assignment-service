package uk.gov.hmcts.reform.roleassignment.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.JsonNode;

import java.util.Map;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pattern {

    private Map<String, JsonNode> data;
}
