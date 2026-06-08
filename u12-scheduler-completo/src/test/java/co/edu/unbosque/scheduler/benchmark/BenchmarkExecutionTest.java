package co.edu.unbosque.scheduler.benchmark;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.openjdk.jmh.results.format.ResultFormatType;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.openjdk.jmh.runner.options.TimeValue;

class BenchmarkExecutionTest {

    @Test
    void generateBenchmarkReport() throws RunnerException {
        assumeTrue(Boolean.getBoolean("benchmarks"), "Run only when -Dbenchmarks=true");

        String resultFile = Path.of("benchmark-results.json").toAbsolutePath().toString();
        Options options = new OptionsBuilder()
                .include(SchedulerBenchmark.class.getSimpleName())
                .result(resultFile)
                .resultFormat(ResultFormatType.JSON)
                .warmupIterations(0)
                .measurementIterations(1)
                .measurementTime(TimeValue.milliseconds(100))
                .forks(1)
                .build();

        new Runner(options).run();
    }
}
