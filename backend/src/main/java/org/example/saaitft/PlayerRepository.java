package org.example.saaitft;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class PlayerRepository {

    private final JdbcClient jdbcClient;

    public PlayerRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void save(RiotAccount account) {
        jdbcClient.sql("""
                INSERT INTO player (puuid, game_name, tag_line)
                VALUES (:puuid, :gameName, :tagLine)
                ON CONFLICT (puuid) DO UPDATE
                SET game_name = EXCLUDED.game_name,
                    tag_line = EXCLUDED.tag_line
                """)
                .param("puuid", account.puuid())
                .param("gameName", account.gameName())
                .param("tagLine", account.tagLine())
                .update();
    }
}