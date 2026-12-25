-- Update script: Add player_tournament (player-made tournaments that wait for players or are being played)
-- Safe to run multiple times (uses IF NOT EXISTS). Changes no other table.
-- The server runs without it: until it is there, these tournaments end when the server restarts, as before.
-- One row per tournament; state is JSON (setup, players, decks, round, results). The row goes when the tournament ends.
-- updated_at is epoch milliseconds.
-- Rollback: DROP TABLE player_tournament;

CREATE TABLE IF NOT EXISTS `player_tournament` (
  `tournament_id` VARCHAR(64) NOT NULL ,
  `state` MEDIUMTEXT NOT NULL ,
  `updated_at` BIGINT NOT NULL ,
  PRIMARY KEY (`tournament_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;
