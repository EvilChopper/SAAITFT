ALTER TABLE match
    ADD COLUMN queue_id INT NOT NULL;

ALTER TABLE participant
    ADD COLUMN game_name  TEXT,
    ADD COLUMN tag_line   TEXT,
    ADD COLUMN gold_left  INT NOT NULL,
    ADD COLUMN last_round INT NOT NULL;

CREATE TABLE participant_unit (
                                  match_id     TEXT NOT NULL,
                                  puuid        TEXT NOT NULL,
                                  unit_index   INT  NOT NULL,
                                  character_id TEXT NOT NULL,
                                  star_level   INT  NOT NULL CHECK (star_level >= 1),
                                  PRIMARY KEY (match_id, puuid, unit_index),
                                  FOREIGN KEY (match_id, puuid)
                                      REFERENCES participant (match_id, puuid) ON DELETE CASCADE
);

CREATE TABLE participant_unit_item (
                                       match_id   TEXT NOT NULL,
                                       puuid      TEXT NOT NULL,
                                       unit_index INT  NOT NULL,
                                       item_slot  INT  NOT NULL,
                                       item_name  TEXT NOT NULL,
                                       PRIMARY KEY (match_id, puuid, unit_index, item_slot),
                                       FOREIGN KEY (match_id, puuid, unit_index)
                                           REFERENCES participant_unit (match_id, puuid, unit_index) ON DELETE CASCADE
);

CREATE TABLE participant_trait (
                                   match_id     TEXT NOT NULL,
                                   puuid        TEXT NOT NULL,
                                   trait_name   TEXT NOT NULL,
                                   num_units    INT  NOT NULL,
                                   tier_current INT  NOT NULL,
                                   PRIMARY KEY (match_id, puuid, trait_name),
                                   FOREIGN KEY (match_id, puuid)
                                       REFERENCES participant (match_id, puuid) ON DELETE CASCADE
);