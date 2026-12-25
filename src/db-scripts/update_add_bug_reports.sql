-- Update script: Add bug_report (problems that players report from inside a game)
-- Safe to run multiple times (uses IF NOT EXISTS). Changes no other table.
-- The server runs without it: until it is there, the page tells the player that reports can't be saved yet.
-- Only admins read these rows: they hold both decks. No email address and no IP address is stored.
-- created_at is epoch milliseconds. reporter_id is the account; NULL for a guest. replays: replay ids, separated by
-- spaces, filled in when the game ends. accounts: the ids of the players in the game and the reporter, as ",1,2,".
-- Rollback: DROP TABLE bug_report;

CREATE TABLE IF NOT EXISTS `bug_report` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `created_at` BIGINT NOT NULL ,
  `status` VARCHAR(8) NOT NULL DEFAULT 'open' ,
  `reporter_id` INT(11) NULL ,
  `game_id` VARCHAR(64) NOT NULL ,
  `format_name` VARCHAR(255) NULL ,
  `note` TEXT NOT NULL ,
  `game_log` MEDIUMTEXT NULL ,
  `decks` MEDIUMTEXT NULL ,
  `replays` TEXT NULL ,
  `accounts` VARCHAR(255) NOT NULL DEFAULT ',' ,
  PRIMARY KEY (`id`) ,
  INDEX `idx_bug_report_status` (`status`, `id`) ,
  INDEX `idx_bug_report_game` (`game_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;
