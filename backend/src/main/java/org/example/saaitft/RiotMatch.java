package org.example.saaitft;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * The parts of Riot's match JSON that we store in columns. Fields we leave out are ignored
 * when parsing, and stay available in match.raw.
 */
public record RiotMatch(Metadata metadata, Info info) {

    public record Metadata(@JsonProperty("match_id") String matchId) {}

    public record Info(
            @JsonProperty("game_datetime") long gameDatetime, // milliseconds since 1970, end of the game
            @JsonProperty("tft_set_number") int setNumber,
            @JsonProperty("queue_id") int queueId,
            List<Participant> participants) {}

    public record Participant(
            String puuid,
            @JsonProperty("riotIdGameName") String gameName,
            @JsonProperty("riotIdTagline") String tagLine,
            int placement,
            int level,
            @JsonProperty("gold_left") int goldLeft,
            @JsonProperty("last_round") int lastRound,
            List<Unit> units,
            List<Trait> traits) {}

    public record Unit(
            @JsonProperty("character_id") String characterId,
            @JsonProperty("tier") int starLevel,
            @JsonProperty("itemNames") List<String> itemNames) {}

    public record Trait(
            String name,
            @JsonProperty("num_units") int numUnits,
            @JsonProperty("tier_current") int tierCurrent) {}
}
