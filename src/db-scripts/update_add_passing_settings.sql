-- Update script: the table for the settings a player keeps with the account (player_game_settings)
-- Safe to run multiple times (uses IF NOT EXISTS). Changes no other table.
-- It is the table the Play form's saved options have used since #135; the server also makes it itself when it is missing
-- and it may. Passing in advance (docs/passing.md) adds two rows for a player who has chosen something:
--   form 'passing', format 'presets': {"two":"EVERY_TIME","more":"CONCERNS_ME"}
--   form 'passing', format 'cards':   {"1_44":"ALWAYS", ...}
-- Rollback: DELETE FROM player_game_settings WHERE form='passing';

CREATE TABLE IF NOT EXISTS `player_game_settings` (
  `player_id` INT(11) NOT NULL ,
  `form` VARCHAR(32) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL ,
  `format` VARCHAR(100) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL ,
  `options` TEXT CHARACTER SET utf8 COLLATE utf8_bin NOT NULL ,
  `updated` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP ,
  PRIMARY KEY (`player_id`, `form`, `format`)
);
