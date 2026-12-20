CREATE TABLE player (
                        puuid      TEXT PRIMARY KEY,
                        game_name  TEXT NOT NULL,
                        tag_line   TEXT NOT NULL
);

CREATE TABLE match (
                       match_id      TEXT PRIMARY KEY,
                       game_datetime TIMESTAMPTZ NOT NULL,
                       set_number    INT,
                       raw           JSONB NOT NULL
);

CREATE TABLE participant (
                             match_id   TEXT REFERENCES match(match_id) ON DELETE CASCADE,
                             puuid      TEXT NOT NULL,
                             placement  INT  NOT NULL CHECK (placement BETWEEN 1 AND 8),
                             level      INT,
                             PRIMARY KEY (match_id, puuid)
);