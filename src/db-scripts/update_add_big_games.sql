-- Update script: Add big_game and big_game_player (finished games for more than two players)
-- Safe to run multiple times (uses IF NOT EXISTS). Changes no other table.
-- The server runs without them: until they are there, big games are not kept in the game history.
-- They are apart from game_history on purpose: statistics, ratings, leagues and deck lists read only game_history.
-- Dates are epoch milliseconds. player_id is the account; NULL for a bot.
-- Rollback: DROP TABLE big_game_player; DROP TABLE big_game;

CREATE TABLE IF NOT EXISTS `big_game` (
  `game_id` VARCHAR(64) NOT NULL ,
  `mode` VARCHAR(16) NOT NULL ,
  `format_name` VARCHAR(255) NULL ,
  `event` VARCHAR(255) NULL ,
  `start_date` BIGINT NOT NULL ,
  `end_date` BIGINT NOT NULL ,
  `game_setup` TEXT NULL ,
  PRIMARY KEY (`game_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;

CREATE TABLE IF NOT EXISTS `big_game_player` (
  `game_id` VARCHAR(64) NOT NULL ,
  `seat` INT(11) NOT NULL ,
  `player_name` VARCHAR(45) NOT NULL ,
  `player_id` INT(11) NULL ,
  `team` INT(11) NOT NULL ,
  `place` INT(11) NOT NULL ,
  `side` VARCHAR(8) NULL ,
  `deck_name` VARCHAR(255) NULL ,
  `bot` TINYINT(1) NOT NULL DEFAULT 0 ,
  `out_because` VARCHAR(255) NULL ,
  `recording_id` VARCHAR(45) NULL ,
  PRIMARY KEY (`game_id`, `seat`) ,
  INDEX `idx_big_game_player_id` (`player_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;
