package org.example.saaitft;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

@Repository
public class MatchRepository {

    private final JdbcClient jdbcClient;

    public MatchRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public boolean exists(String matchId) {
        return jdbcClient.sql("SELECT EXISTS (SELECT 1 FROM match WHERE match_id = :matchId)")
                .param("matchId", matchId)
                .query(Boolean.class)
                .single();
    }

    /**
     * Saves a match with all its participants, units, items and traits.
     * One transaction: either every row is saved, or none are.
     *
     * @return false if the match was already stored
     */
    @Transactional
    public boolean save(RiotMatch match, String rawJson) {
        String matchId = match.metadata().matchId();
        if (insertMatch(match, rawJson) == 0) {
            return false;
        }
        // Parents before children, because of the foreign keys.
        for (RiotMatch.Participant participant : match.info().participants()) {
            insertParticipant(matchId, participant);
            insertUnits(matchId, participant);
            insertTraits(matchId, participant);
        }
        return true;
    }

    private int insertMatch(RiotMatch match, String rawJson) {
        return jdbcClient.sql("""
                INSERT INTO match (match_id, game_datetime, set_number, queue_id, raw)
                VALUES (:matchId, :gameDatetime, :setNumber, :queueId, CAST(:raw AS jsonb))
                ON CONFLICT (match_id) DO NOTHING
                """)
                .param("matchId", match.metadata().matchId())
                .param("gameDatetime", Instant.ofEpochMilli(match.info().gameDatetime()).atOffset(ZoneOffset.UTC))
                .param("setNumber", match.info().setNumber())
                .param("queueId", match.info().queueId())
                .param("raw", rawJson)
                .update();
    }

    private void insertParticipant(String matchId, RiotMatch.Participant participant) {
        jdbcClient.sql("""
                INSERT INTO participant
                    (match_id, puuid, game_name, tag_line, placement, level, gold_left, last_round)
                VALUES
                    (:matchId, :puuid, :gameName, :tagLine, :placement, :level, :goldLeft, :lastRound)
                """)
                .param("matchId", matchId)
                .param("puuid", participant.puuid())
                .param("gameName", participant.gameName())
                .param("tagLine", participant.tagLine())
                .param("placement", participant.placement())
                .param("level", participant.level())
                .param("goldLeft", participant.goldLeft())
                .param("lastRound", participant.lastRound())
                .update();
    }

    private void insertUnits(String matchId, RiotMatch.Participant participant) {
        List<RiotMatch.Unit> units = participant.units();
        for (int unitIndex = 0; unitIndex < units.size(); unitIndex++) {
            RiotMatch.Unit unit = units.get(unitIndex);
            jdbcClient.sql("""
                    INSERT INTO participant_unit (match_id, puuid, unit_index, character_id, star_level)
                    VALUES (:matchId, :puuid, :unitIndex, :characterId, :starLevel)
                    """)
                    .param("matchId", matchId)
                    .param("puuid", participant.puuid())
                    .param("unitIndex", unitIndex)
                    .param("characterId", unit.characterId())
                    .param("starLevel", unit.starLevel())
                    .update();
            insertItems(matchId, participant.puuid(), unitIndex, unit.itemNames());
        }
    }

    private void insertItems(String matchId, String puuid, int unitIndex, List<String> itemNames) {
        for (int itemSlot = 0; itemSlot < itemNames.size(); itemSlot++) {
            jdbcClient.sql("""
                    INSERT INTO participant_unit_item (match_id, puuid, unit_index, item_slot, item_name)
                    VALUES (:matchId, :puuid, :unitIndex, :itemSlot, :itemName)
                    """)
                    .param("matchId", matchId)
                    .param("puuid", puuid)
                    .param("unitIndex", unitIndex)
                    .param("itemSlot", itemSlot)
                    .param("itemName", itemNames.get(itemSlot))
                    .update();
        }
    }

    private void insertTraits(String matchId, RiotMatch.Participant participant) {
        for (RiotMatch.Trait trait : participant.traits()) {
            jdbcClient.sql("""
                    INSERT INTO participant_trait (match_id, puuid, trait_name, num_units, tier_current)
                    VALUES (:matchId, :puuid, :traitName, :numUnits, :tierCurrent)
                    """)
                    .param("matchId", matchId)
                    .param("puuid", participant.puuid())
                    .param("traitName", trait.name())
                    .param("numUnits", trait.numUnits())
                    .param("tierCurrent", trait.tierCurrent())
                    .update();
        }
    }
}
