package uk.gov.hmcts.reform.roleassignment;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Pact consumers disagree on date JSON shape: WA uses numeric epochs, xui query uses ISO-8601
 * strings. Toggle per interaction via {@link #writeEpoch}.
 */
final class PactZonedDateTimeSerializer extends ValueSerializer<ZonedDateTime> {

    private static final DateTimeFormatter ISO_INSTANT = DateTimeFormatter.ISO_INSTANT;
    private static final ThreadLocal<Boolean> WRITE_EPOCH = ThreadLocal.withInitial(() -> true);

    private PactZonedDateTimeSerializer() {
    }

    static PactZonedDateTimeSerializer instance() {
        return new PactZonedDateTimeSerializer();
    }

    static void writeEpoch(boolean epoch) {
        WRITE_EPOCH.set(epoch);
    }

    static void clear() {
        WRITE_EPOCH.remove();
    }

    @Override
    public void serialize(ZonedDateTime value, JsonGenerator gen, SerializationContext ctxt) {
        if (value == null) {
            gen.writeNull();
            return;
        }
        if (Boolean.TRUE.equals(WRITE_EPOCH.get())) {
            // Match Jackson WRITE_DATES_AS_TIMESTAMPS + nanos. writeNumber(double) emits
            // scientific notation for epoch seconds (e.g. 1.79E9), which WA numberMatching
            // regex '^[0-9]+(\.[0-9]+)?$' rejects. BigDecimal writes a plain decimal.
            long seconds = value.toEpochSecond();
            int nano = value.getNano();
            if (nano == 0) {
                gen.writeNumber(seconds);
            } else {
                gen.writeNumber(BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nano, 9)));
            }
            return;
        }
        // xui DateTimeMatcher: yyyy-MM-dd'T'HH:mm:ssZ (no fractional seconds)
        gen.writeString(ISO_INSTANT.format(value.withNano(0)));
    }
}
