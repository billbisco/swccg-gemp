-- Update script: Reports about a player ("Report a Player" in the Game Hall), beside the problem reports in bug_report
-- Safe to run multiple times (uses IF NOT EXISTS). Run it after update_add_bug_reports.sql.
-- The server runs without it: problem reports go on as before, and the page tells the player that a report about a
-- player can't be saved yet. The server looks again each time, so it needs no restart.
-- reported_id: the account that the report is about; NULL for a problem in a game. reason: a code, as "cheating".
-- game_id is empty in a report about a player. No email address and no IP address is stored.
-- Rollback: DELETE FROM bug_report WHERE reported_id IS NOT NULL;
--           ALTER TABLE bug_report DROP COLUMN reported_id, DROP COLUMN reason;

ALTER TABLE `bug_report`
  ADD COLUMN IF NOT EXISTS `reported_id` INT(11) NULL ,
  ADD COLUMN IF NOT EXISTS `reason` VARCHAR(16) NULL;
