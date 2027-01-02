-- Update script: Feedback (something a player likes, or an idea) beside the reports in bug_report, and small notices to a
-- player: thanks from another player after a game, and that something they reported is fixed.
-- Safe to run multiple times (uses IF NOT EXISTS). Run it after update_add_player_reports.sql.
-- The server runs without it: reports go on as before, and the page tells the player that this can't be saved yet. The
-- server looks again each time, so it needs no restart.
-- bug_report.kind: 'like' or 'idea'; NULL for something broken and for a report about a player. may_quote: the sender
-- agreed to be quoted, without a name. moment: the place in the game's log that a report is about, as JSON; the replays of
-- all seats have the same log. card_id: the card that a report is about. No email address and no IP address is stored.
-- player_notice.kind: 'thanks', 'fixed' or 'gift' (#2003: game is then the item). from_id: who thanks; 0 for the server. game: for thanks the sender's own replay
-- of the game, which names the game once and for all; else what the notice is about. words: a code, as 'sport', or words.
-- Rollback: DELETE FROM bug_report WHERE kind IS NOT NULL;
--           ALTER TABLE bug_report DROP COLUMN kind, DROP COLUMN may_quote, DROP COLUMN moment, DROP COLUMN card_id;
--           DROP TABLE player_notice;

ALTER TABLE `bug_report`
  ADD COLUMN IF NOT EXISTS `kind` VARCHAR(8) NULL ,
  ADD COLUMN IF NOT EXISTS `may_quote` TINYINT(1) NOT NULL DEFAULT 0 ,
  ADD COLUMN IF NOT EXISTS `moment` VARCHAR(500) NULL ,
  ADD COLUMN IF NOT EXISTS `card_id` VARCHAR(24) NULL ,
  ADD INDEX IF NOT EXISTS `idx_bug_report_card` (`card_id`);

CREATE TABLE IF NOT EXISTS `player_notice` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `created_at` BIGINT NOT NULL ,
  `kind` VARCHAR(8) NOT NULL ,
  `from_id` INT(11) NOT NULL DEFAULT 0 ,
  `to_id` INT(11) NOT NULL ,
  `game` VARCHAR(45) NOT NULL ,
  `words` VARCHAR(255) NOT NULL ,
  `seen` TINYINT(1) NOT NULL DEFAULT 0 ,
  PRIMARY KEY (`id`) ,
  UNIQUE INDEX `player_notice_once` (`from_id`, `to_id`, `game`) ,
  INDEX `idx_player_notice_to` (`to_id`, `seen`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;
