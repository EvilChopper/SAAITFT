package org.example.saaitft;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/player")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping("/{gameName}/{tagLine}")
    public RiotAccount getPlayer(@PathVariable String gameName, @PathVariable String tagLine) {
        return playerService.lookup(gameName, tagLine);
    }
}