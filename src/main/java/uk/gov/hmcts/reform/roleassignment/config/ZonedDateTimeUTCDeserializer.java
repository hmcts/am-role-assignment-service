package uk.gov.hmcts.reform.roleassignment.config;

import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class ZonedDateTimeUTCDeserializer extends ValueDeserializer<ZonedDateTime> {

    @Override
    public ZonedDateTime deserialize(JsonParser parser, DeserializationContext context) {
        String dateString = parser.getText();
        return ZonedDateTime.parse(dateString, DateTimeFormatter.ISO_DATE_TIME)
            .withZoneSameInstant(ZoneId.of("UTC"));
    }
}
