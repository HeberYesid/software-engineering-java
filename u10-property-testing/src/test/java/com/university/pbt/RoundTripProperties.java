package com.university.pbt;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.jqwik.api.*;
import java.util.List;
import static org.assertj.core.api.Assertions.*;

@PropertyDefaults(tries = 1000)
class RoundTripProperties {
    private final ObjectMapper mapper = new ObjectMapper();

    @Property
    void jsonRoundTrip(@ForAll List<Integer> elements) throws Exception {
        SortedList<Integer> original = new SortedList<>();
        original.addAll(elements);

        // Serializar a JSON y deserializar
        String json = mapper.writeValueAsString(original.toList());
        List<Integer> deserialized = mapper.readValue(json,
            mapper.getTypeFactory().constructCollectionType(List.class, Integer.class));

        // Round -trip: decode(encode(x)) == x
        assertThat(deserialized).isEqualTo(original.toList());
    }
}