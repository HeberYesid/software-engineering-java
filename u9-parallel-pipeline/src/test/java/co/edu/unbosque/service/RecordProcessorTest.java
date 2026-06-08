package co.edu.unbosque.service;

import co.edu.unbosque.model.Record;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class RecordProcessorTest {

    @Test
    void throughputRegressionTest() throws Exception {
        RecordProcessor processor = new RecordProcessor();
        List<String> data = IntStream.range(0, 1000)
                .mapToObj(i -> i + ",data-" + i + ",src")
                .collect(Collectors.toList());

        long start = System.currentTimeMillis();
        List<Record> results = processor.processAsync(data);
        long elapsed = System.currentTimeMillis() - start;

        assertThat(results).isNotEmpty();
        // Regresión: no debe tardar más de 3000ms
        assertThat(elapsed)
                .as("Regression: processAsync must complete 1000 records in under 3000ms")
                .isLessThan(3000L);
    }
}