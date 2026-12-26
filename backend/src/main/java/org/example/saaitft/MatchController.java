package org.example.saaitft;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/player/{gameName}/{tagLine}/matches")
public class MatchController {

    private final MatchImportService matchImportService;

    public MatchController(MatchImportService matchImportService) {
        this.matchImportService = matchImportService;
    }

    @PostMapping("/import")
    public ImportResult importMatches(@PathVariable String gameName, @PathVariable String tagLine) {
        return matchImportService.importRecent(gameName, tagLine);
    }
}
