package org.example.saaitft;

import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Service
public class MatchImportService {

    private static final int MATCH_COUNT = 20;

    private final PlayerService playerService;
    private final RiotClient riotClient;
    private final MatchRepository matchRepository;
    private final JsonMapper jsonMapper;

    public MatchImportService(PlayerService playerService, RiotClient riotClient,
                              MatchRepository matchRepository, JsonMapper jsonMapper) {
        this.playerService = playerService;
        this.riotClient = riotClient;
        this.matchRepository = matchRepository;
        this.jsonMapper = jsonMapper;
    }

    // Not @Transactional on purpose: that would hold a database connection open during all the
    // calls to Riot, and one failed call would undo the matches that were already saved.
    public ImportResult importRecent(String gameName, String tagLine) {
        RiotAccount account = playerService.lookup(gameName, tagLine);
        List<String> matchIds = riotClient.getMatchIds(account.puuid(), MATCH_COUNT);

        int imported = 0;
        for (String matchId : matchIds) {
            if (matchRepository.exists(matchId)) {
                continue; // a finished match never changes, so don't spend a Riot call on it
            }
            String rawJson = riotClient.getMatchJson(matchId);
            RiotMatch match = jsonMapper.readValue(rawJson, RiotMatch.class);
            if (matchRepository.save(match, rawJson)) {
                imported++;
            }
        }
        return new ImportResult(matchIds.size(), imported);
    }
}
