package org.example.saaitft;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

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
}