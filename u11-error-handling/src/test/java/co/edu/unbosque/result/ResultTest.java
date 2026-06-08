package co.edu.unbosque.result;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.edu.unbosque.service.UserException;
import org.junit.jupiter.api.Test;

class ResultTest {

    @Test
    void map_transformsOkValue() {
        Result<Integer, UserException> result = Result.<Integer, UserException>ok(4).map(value -> value * 2);

        assertThat(result.isOk()).isTrue();
        assertThat(result.getOrThrow()).isEqualTo(8);
    }

    @Test
    void map_preservesError() {
        Result<Integer, UserException> result = Result.<Integer, UserException>err(new UserException("boom"))
                .map(value -> value * 2);

        assertThat(result.isErr()).isTrue();
    }

    @Test
    void flatMap_chainsOkValues() {
        Result<Integer, UserException> result = Result.<Integer, UserException>ok(4)
                .flatMap(value -> Result.ok(value + 1));

        assertThat(result.getOrThrow()).isEqualTo(5);
    }

    @Test
    void getOrThrow_wrapsError() {
        Result<Integer, UserException> result = Result.err(new UserException("boom"));

        assertThatThrownBy(result::getOrThrow)
                .isInstanceOf(RuntimeException.class)
                .hasRootCauseInstanceOf(UserException.class);
    }
}
