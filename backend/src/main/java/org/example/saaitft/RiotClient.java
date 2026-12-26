package org.example.saaitft;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class RiotClient {

    private final RestClient restClient;

    public RiotClient(@Value("${riot.api-key}") String apiKey) {
        this.restClient = RestClient.builder()
                .baseUrl("https://europe.api.riotgames.com")
                .defaultHeader("X-Riot-Token", apiKey)
                .build();
    }

    public RiotAccount getAccount(String gameName, String tagLine) {
        return restClient.get()
                .uri("/riot/account/v1/accounts/by-riot-id/{gameName}/{tagLine}", gameName, tagLine)
                .retrieve()
                .body(RiotAccount.class);
    }

    public List<String> getMatchIds(String puuid, int count) {
        return restClient.get()
                .uri("/tft/match/v1/matches/by-puuid/{puuid}/ids?count={count}", puuid, count)
                .retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {});
    }

    /** Returns the JSON as text, so we can store exactly what Riot sent before picking fields from it. */
    public String getMatchJson(String matchId) {
        return restClient.get()
                .uri("/tft/match/v1/matches/{matchId}", matchId)
                .retrieve()
                .body(String.class);
    }
}
