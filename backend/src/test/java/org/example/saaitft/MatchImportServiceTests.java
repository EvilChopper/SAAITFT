package org.example.saaitft;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class MatchImportServiceTests {

    @MockitoBean
    RiotClient riotClient; // a fake, so the test needs no API key and no network

    @Autowired
    MatchImportService matchImportService;

    @Autowired
    JdbcClient jdbcClient;

    String json;

    @BeforeEach
    void setUp() throws IOException {
        jdbcClient.sql("DELETE FROM match").update(); // ON DELETE CASCADE empties the child tables
        json = new ClassPathResource("match.json").getContentAsString(StandardCharsets.UTF_8);
        when(riotClient.getAccount("Winner", "EUW")).thenReturn(new RiotAccount("puuid-1", "Winner", "EUW"));
        when(riotClient.getMatchIds(eq("puuid-1"), anyInt())).thenReturn(List.of("EUW1_TEST"));
        when(riotClient.getMatchJson("EUW1_TEST")).thenReturn(json);
    }

    @Test
    void savesEveryPartOfTheMatch() {
        assertThat(matchImportService.importRecent("Winner", "EUW")).isEqualTo(new ImportResult(1, 1));

        assertThat(count("participant")).isEqualTo(2);
        assertThat(count("participant_unit")).isEqualTo(4);
        assertThat(count("participant_unit_item")).isEqualTo(4); // includes three identical items on one unit
        assertThat(count("participant_trait")).isEqualTo(3);

        assertThat(jdbcClient.sql("SELECT game_datetime FROM match").query(OffsetDateTime.class).single().toInstant())
                .isEqualTo(Instant.ofEpochMilli(1766700000000L));
        assertThat(jdbcClient.sql("SELECT raw -> 'info' ->> 'queue_id' FROM match").query(String.class).single())
                .isEqualTo("1100");
        assertThat(jdbcClient.sql("SELECT gold_left FROM participant WHERE puuid = 'puuid-2'")
                .query(Integer.class).single()).isEqualTo(11);
    }

    @Test
    void secondImportSkipsStoredMatches() {
        matchImportService.importRecent("Winner", "EUW");

        assertThat(matchImportService.importRecent("Winner", "EUW")).isEqualTo(new ImportResult(1, 0));
        verify(riotClient, times(1)).getMatchJson("EUW1_TEST");
        assertThat(count("participant")).isEqualTo(2);
    }

    @Test
    void savesNothingWhenOnePartFails() {
        // Placement 9 breaks the CHECK constraint on the second participant, after the first was inserted.
        when(riotClient.getMatchJson("EUW1_TEST")).thenReturn(json.replace("\"placement\": 8", "\"placement\": 9"));

        assertThatThrownBy(() -> matchImportService.importRecent("Winner", "EUW"))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(count("match")).isZero();
        assertThat(count("participant")).isZero();
    }

    private int count(String table) {
        return jdbcClient.sql("SELECT count(*) FROM " + table).query(Integer.class).single();
    }
}
