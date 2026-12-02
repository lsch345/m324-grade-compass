package ch.bbzw.m324.grade_compass.grade;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private GradeRepository repository;

    @InjectMocks
    private GradeService service;

    @Test
    void create_savesGradeAndReturnsResponse() {
        when(repository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        GradeResponse response = service.create(new CreateGradeRequest(1L, 5.5));

        assertThat(response.subjectId()).isEqualTo(1L);
        assertThat(response.value()).isEqualTo(5.5);
        verify(repository).save(any(Grade.class));
    }

    @ParameterizedTest
    @ValueSource(doubles = {1.0, 6.0})
    void create_acceptsBoundaryValues(double value) {
        when(repository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        GradeResponse response = service.create(new CreateGradeRequest(1L, value));

        assertThat(response.value()).isEqualTo(value);
        verify(repository).save(any(Grade.class));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.99, 6.01})
    void create_rejectsValuesOutsideRange(double value) {
        assertThatThrownBy(() -> service.create(new CreateGradeRequest(1L, value)))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST));

        verify(repository, never()).save(any());
    }

    @Test
    void create_roundsValueToTwoDecimalPlaces() {
        when(repository.save(any(Grade.class))).thenAnswer(inv -> inv.getArgument(0));

        GradeResponse response = service.create(new CreateGradeRequest(1L, 5.678));

        assertThat(response.value()).isEqualTo(5.68);
    }

    @Test
    void create_repositoryFailureIsPropagatedToCaller() {
        RuntimeException databaseFailure = new RuntimeException("database unavailable");
        when(repository.save(any(Grade.class))).thenThrow(databaseFailure);

        assertThatThrownBy(() -> service.create(new CreateGradeRequest(1L, 4.5)))
                .isSameAs(databaseFailure);
    }

    @Test
    void findAll_mapsEntitiesToResponses() {
        when(repository.findAll()).thenReturn(List.of(new Grade(1L, 4.0), new Grade(2L, 5.5)));

        List<GradeResponse> result = service.findAll();

        assertThat(result).extracting(GradeResponse::value).containsExactly(4.0, 5.5);
    }

    @Test
    void findAll_returnsEmptyListWhenNoGradesExist() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(service.findAll()).isEmpty();
    }
}
