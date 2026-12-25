-- Update script: Reports about a player ("Report a Player" in the Game Hall and in games), beside the problem reports in
-- bug_report, and the accounts that may not send reports.
-- Safe to run multiple times (uses IF NOT EXISTS). Run it after update_add_bug_reports.sql.
-- The server runs without it: problem reports go on as before, and the page tells the player that a report about a
-- player can't be saved yet. The server looks again each time, so it needs no restart.
-- reported_id: the account that the report is about; NULL for a problem in a game. reason: codes, as "cheating,abuse".
-- games: the games that the report names, as " 12 15 "; game_id is empty in a report about a player.
-- report_blocked: an administrator stopped the reports of this account. No email address and no IP address is stored.
-- Rollback: DELETE FROM bug_report WHERE reported_id IS NOT NULL;
--           ALTER TABLE bug_report DROP COLUMN reported_id, DROP COLUMN reason, DROP COLUMN games;
--           DROP TABLE report_blocked;

ALTER TABLE `bug_report`
  ADD COLUMN IF NOT EXISTS `reported_id` INT(11) NULL ,
  ADD COLUMN IF NOT EXISTS `reason` VARCHAR(64) NULL ,
  ADD COLUMN IF NOT EXISTS `games` VARCHAR(255) NULL ,
  ADD INDEX IF NOT EXISTS `idx_bug_report_reported` (`reported_id`, `status`);

CREATE TABLE IF NOT EXISTS `report_blocked` (
  `player_id` INT(11) NOT NULL ,
  `created_at` BIGINT NOT NULL ,
  PRIMARY KEY (`player_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;
