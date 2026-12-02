package ch.bbzw.m324.grade_compass.grade;

import ch.bbzw.m324.grade_compass.subject.Subject;
import ch.bbzw.m324.grade_compass.subject.SubjectRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GradeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @BeforeEach
    void cleanDatabase() {
        gradeRepository.deleteAll();
        subjectRepository.deleteAll();
    }

    private long createSubject(String name) {
        return subjectRepository.saveAndFlush(new Subject(name)).getId();
    }

    @Test
    void createGrade_thenList_containsCreatedGrade() throws Exception {
        long subjectId = createSubject("Mathe");

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + subjectId + ",\"value\":5.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subjectId").value(subjectId))
                .andExpect(jsonPath("$.value").value(5.5));

        mockMvc.perform(get("/api/grades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].subjectId").value(subjectId))
                .andExpect(jsonPath("$[0].value").value(5.5));

        assertThat(gradeRepository.count()).isEqualTo(1);
    }

    @Test
    void createGrade_withValueSeven_returns400AndStoresNothing() throws Exception {
        long subjectId = createSubject("Mathe");

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + subjectId + ",\"value\":7}"))
                .andExpect(status().isBadRequest());

        assertThat(gradeRepository.count()).isZero();
    }

    @Test
    void createGrade_withMoreThanTwoDecimalPlaces_isRoundedWhenStored() throws Exception {
        long subjectId = createSubject("Mathe");

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":" + subjectId + ",\"value\":5.678}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value(5.68));

        assertThat(gradeRepository.findAll()).singleElement()
                .extracting(Grade::getValue).isEqualTo(5.68);
    }

    @Test
    void createGrade_forNonExistingSubject_isCurrentlyAcceptedAndStored() throws Exception {
        // Current model stores subjectId as a plain Long and has no foreign-key relation.
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":987654,\"value\":4.5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subjectId").value(987654))
                .andExpect(jsonPath("$.value").value(4.5));

        assertThat(gradeRepository.count()).isEqualTo(1);
        assertThat(gradeRepository.findAll().getFirst().getSubjectId()).isEqualTo(987654L);
    }
}
