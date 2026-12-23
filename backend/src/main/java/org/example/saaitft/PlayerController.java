package org.example.saaitft;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/player")
public class PlayerController {

    private final RiotClient riotClient;

    public PlayerController(RiotClient riotClient) {
        this.riotClient = riotClient;
    }

    @GetMapping("/{gameName}/{tagLine}")
    public RiotAccount getPlayer(@PathVariable String gameName, @PathVariable String tagLine) {
        return riotClient.getAccount(gameName, tagLine);
    }
}