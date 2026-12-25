package org.example.saaitft;

import org.springframework.stereotype.Service;

@Service
public class PlayerService {

    private final RiotClient riotClient;
    private final PlayerRepository playerRepository;

    public PlayerService(RiotClient riotClient, PlayerRepository playerRepository) {
        this.riotClient = riotClient;
        this.playerRepository = playerRepository;
    }

    public RiotAccount lookup(String gameName, String tagLine) {
        RiotAccount account = riotClient.getAccount(gameName, tagLine);
        playerRepository.save(account);
        return account;
    }
}