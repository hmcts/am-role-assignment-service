package uk.gov.hmcts.reform.roleassignment.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;



@Slf4j
@Converter(autoApply = true)
public class JsonBConverter implements AttributeConverter<JsonNode, String> {
    private static final ObjectMapper mapper = JsonMapper.builder()
        .changeDefaultPropertyInclusion(incl -> incl.withValueInclusion(JsonInclude.Include.NON_NULL))
        .build();

    @Override
    public String convertToDatabaseColumn(final JsonNode objectValue) {
        if (objectValue == null) {
            return null;
        }
        return objectValue.toString();
    }

    @Override
    public JsonNode convertToEntityAttribute(final String dataValue) {

        if (dataValue == null) {
            return null;
        }
        try {
            return mapper.readTree(dataValue);
        } catch (JacksonException e) {
            log.error(e.getMessage());
        }
        return null;
    }
}
