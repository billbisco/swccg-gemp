SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='TRADITIONAL';

CREATE SCHEMA IF NOT EXISTS `gemp-swccg` DEFAULT CHARACTER SET utf8 ;
USE `gemp-swccg` ;

-- -----------------------------------------------------
-- Table `gemp-swccg`.`gemp_settings`
-- -----------------------------------------------------

CREATE TABLE IF NOT EXISTS `gemp-swccg`.`gemp_settings` (
  `settingName` NVARCHAR(45) PRIMARY KEY,
  `settingValue` BOOLEAN NOT NULL )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;

INSERT IGNORE INTO `gemp-swccg`.`gemp_settings` (settingName,settingValue) values ('privateGamesEnabled',0),
('inGameStatistics',1),('bonusAbilitiesEnabled',0),('newAccountRegistrationEnabled',1),('aiTablesEnabled',0);

-- -----------------------------------------------------
-- Table `gemp-swccg`.`collection`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`collection` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `player_id` INT(11) NOT NULL ,
  `collection` MEDIUMBLOB NOT NULL ,
  `type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  PRIMARY KEY (`id`) ,
  UNIQUE KEY `uq_collection_player_type` (`player_id`,`type`) )
ENGINE = InnoDB
AUTO_INCREMENT = 5788
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`deck`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`deck` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `player_id` INT(11) NOT NULL ,
  `name` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL DEFAULT 'Default' ,
  `type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL DEFAULT 'Default' ,
  `contents` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `valid_formats` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `formats_revision` VARCHAR(64) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `source_collection` VARCHAR(80) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `tags` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `modified` BIGINT NULL ,
  PRIMARY KEY (`id`) ,
  UNIQUE INDEX `player_deck` (`player_id` ASC, `name` ASC) ,
  INDEX `player_id` (`id` ASC) )
ENGINE = InnoDB
AUTO_INCREMENT = 25552
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`deck_version`
-- The versions of a deck before each save (update_add_deck_extras.sql).
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`deck_version` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `deck_id` INT(11) NOT NULL ,
  `saved_at` BIGINT NULL ,
  `replaced_at` BIGINT NOT NULL ,
  `contents` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  PRIMARY KEY (`id`) ,
  INDEX `idx_deck_version_deck` (`deck_id`, `id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`deck_extra`
-- A deck's Maybe pile and notes, never part of the deck (update_add_deck_extras.sql).
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`deck_extra` (
  `deck_id` INT(11) NOT NULL ,
  `maybe` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `notes` TEXT CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_bin' NOT NULL ,
  PRIMARY KEY (`deck_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`game_history`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`game_history` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `winner` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `loser` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `win_reason` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `lose_reason` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `win_recording_id` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `lose_recording_id` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `start_date` DECIMAL(20,0) NOT NULL ,
  `end_date` DECIMAL(20,0) NOT NULL ,
  `format_name` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `winner_deck_name` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `loser_deck_name` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `tournament` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `league_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `sealed_league_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `winner_deck_archetype` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `loser_deck_archetype` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `winner_side` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `dark_deck_string` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' ,
  `light_deck_string` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' ,
  `game_setup` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `winner_id` INT(11) NULL ,
  `loser_id` INT(11) NULL ,
  PRIMARY KEY (`id`) ,
  INDEX `game_history_winner` (`winner`) ,
  INDEX `game_history_loser` (`loser`) ,
  INDEX `game_history_winner_id` (`winner_id`) ,
  INDEX `game_history_loser_id` (`loser_id`) ,
  INDEX `game_history_tournament` (`tournament`(100), `start_date`) ,
  INDEX `game_history_league` (`league_type`, `start_date`) )
ENGINE = InnoDB
AUTO_INCREMENT = 71300
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;

-- #2001: which credit rewards an account has been paid. Rollback: DROP TABLE credit_reward;
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`credit_reward` (
  `player_id` INT(11) NOT NULL ,
  `reward` VARCHAR(100) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `game_id` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `credits` INT(11) NOT NULL ,
  `paid_at` DECIMAL(20,0) NOT NULL ,
  PRIMARY KEY (`player_id`, `reward`) ,
  UNIQUE KEY `credit_reward_game` (`player_id`, `game_id`) )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;

-- #2003: titles and card backs that players bought, and what they wear. Rollback: DROP TABLE player_look, player_look_choice;
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`player_look` (
  `player_id` INT(11) NOT NULL ,
  `item` VARCHAR(50) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `credits` INT(11) NOT NULL ,
  `bought_at` DECIMAL(20,0) NOT NULL ,
  PRIMARY KEY (`player_id`, `item`) )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;

CREATE TABLE IF NOT EXISTS `gemp-swccg`.`player_look_choice` (
  `player_id` INT(11) NOT NULL ,
  `kind` VARCHAR(20) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `item` VARCHAR(50) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  PRIMARY KEY (`player_id`, `kind`) )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;

-- #2003: from whom a player takes no gifts; from_id 0 is everybody. Rollback: DROP TABLE player_gift_refusal;
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`player_gift_refusal` (
  `player_id` INT(11) NOT NULL ,
  `from_id` INT(11) NOT NULL ,
  PRIMARY KEY (`player_id`, `from_id`) )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;

-- ticket 1447. Rollback: DROP TABLE achievement_award;
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`achievement_award` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `player_id` INT(11) NOT NULL ,
  `achievement_id` VARCHAR(64) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `game_id` INT(11) NOT NULL ,
  `event_key` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `metal` VARCHAR(8) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `detail` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `earned_at` DECIMAL(20,0) NOT NULL ,
  PRIMARY KEY (`id`) ,
  UNIQUE KEY `achievement_award_once` (`player_id`, `achievement_id`, `game_id`) ,
  INDEX `achievement_award_player` (`player_id`, `achievement_id`) ,
  INDEX `achievement_award_event` (`event_key`, `achievement_id`) )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- View `gemp-swccg`.`deck_archetype_view_public`
-- -----------------------------------------------------
CREATE OR REPLACE VIEW `gemp-swccg`.`deck_archetype_view_public`
AS SELECT id
,winner
,loser
,win_reason
,lose_reason
,start_date
,end_date
,format_name
,tournament
,sealed_league_type
,winner_deck_archetype
,loser_deck_archetype
,winner_side
,from_unixtime(floor(`game_history`.`start_date` / 1000)) AS `startdatetime`
,from_unixtime(floor(`game_history`.`end_date` / 1000)) AS `enddatetime`
FROM `gemp-swccg`.`game_history`
WHERE LOWER(format_name) NOT LIKE '%playtest%' and tournament <>  'Casual (Private)';



-- -----------------------------------------------------
-- Table `gemp-swccg`.`league`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`league` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `name` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `class` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `parameters` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `start` INT(11) NOT NULL ,
  `end` INT(11) NOT NULL ,
  `status` INT(11) NOT NULL ,
  `cost` INT(11) NOT NULL DEFAULT '0' ,
  `allowSpectators` BIT DEFAULT 1,
  `allowTimeExtensions` BIT DEFAULT 0,
  `showPlayerNames` BIT DEFAULT 0,
  `decisionTimeoutSeconds` INT(11) DEFAULT 300 ,
  `timePerPlayerMinutes` INT(11) DEFAULT 50 ,
  `invitationOnly` BIT DEFAULT 0,
  `lockedDeckType` VARCHAR(50) CHARACTER SET 'utf8' COLLATE 'utf8_bin' DEFAULT NULL,
  `registrationInfo` TEXT,
  `schedule_id` INT(11) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) ,
  INDEX `league_schedule_start` (`schedule_id`, `start`) )
ENGINE = InnoDB
AUTO_INCREMENT = 32
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`league_schedule`
-- Recurring league definitions the server turns into league rows (see update_league_schedule.sql for the
-- column notes).  league.schedule_id points back at the row that created a league.
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`league_schedule` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `name` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `league_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `template` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `events` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `name_pattern` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL DEFAULT '{series} - {event}' ,
  `next_event_date` INT(11) NOT NULL ,
  `next_event_index` INT(11) NOT NULL DEFAULT 0 ,
  `interval_months` DECIMAL(6,3) NOT NULL DEFAULT 1.000 ,
  `lead_days` INT(11) NOT NULL DEFAULT 7 ,
  `enabled` BIT(1) NOT NULL DEFAULT b'0' ,
  `last_created_league_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `last_run` DATETIME NULL ,
  `last_error` VARCHAR(1000) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `created_by` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ,
  PRIMARY KEY (`id`) )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`league_match`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`league_match` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `league_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `season_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `winner` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `loser` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `winner_side` VARCHAR(10) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `loser_side` VARCHAR(10) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  PRIMARY KEY (`id`) )
ENGINE = InnoDB
AUTO_INCREMENT = 17753
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`league_participation`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`league_participation` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `league_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `player_name` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `join_ip` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `locked_ls_deck_name` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `locked_ls_deck` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `locked_ds_deck_name` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  `locked_ds_deck` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL ,
  PRIMARY KEY (`id`) ,
  INDEX `league_participation_league_type` (`league_type`) )
ENGINE = InnoDB
AUTO_INCREMENT = 4417
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`merchant_data`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`merchant_data` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `blueprint_id` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `transaction_date` DATETIME NOT NULL ,
  `transaction_price` FLOAT NOT NULL ,
  `transaction_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `sell_count` INT(11) NOT NULL ,
  `buy_count` INT(11) NOT NULL ,
  PRIMARY KEY (`id`) ,
  UNIQUE INDEX `blueprintId_UNIQUE` (`blueprint_id` ASC) )
ENGINE = InnoDB
AUTO_INCREMENT = 3087
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`player`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`player` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `name` VARCHAR(32) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `password` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `type` VARCHAR(15) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL DEFAULT 'u' ,
  `last_login_reward` INT(11) NULL DEFAULT NULL ,
  `banned_until` DECIMAL(20,0) NULL DEFAULT NULL ,
  `last_ip` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `create_ip` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `account_creation_date` DATETIME DEFAULT NOW() ,
  PRIMARY KEY (`id`) ,
  UNIQUE INDEX `name_UNIQUE` (`name` ASC) )
ENGINE = InnoDB
AUTO_INCREMENT = 3811
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`player_password_reset`
-- One-time admin reset codes (hash only), one per player.
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`player_password_reset` (
  `player_id` INT(11) NOT NULL ,
  `code_hash` CHAR(64) CHARACTER SET 'ascii' COLLATE 'ascii_bin' NOT NULL ,
  `expires_at` BIGINT NOT NULL ,
  `created_by` VARCHAR(32) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `created_at` BIGINT NOT NULL ,
  PRIMARY KEY (`player_id`) )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`scheduled_tournament`
-- Read by DbTournamentDAO (getUnstartedScheduledTournamentQueues / updateScheduledTournamentStarted) since the
-- 2020 snapshot, but never created by this script.  Columns as the original GEMP schema this code was written
-- against; `start` is epoch milliseconds, `started` flips to 1 once the hall has opened the queue.
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`scheduled_tournament` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `tournament_id` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `name` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `format` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `start` DECIMAL(20,0) NOT NULL ,
  `cost` DECIMAL(10,0) NOT NULL DEFAULT '0' ,
  `playoff` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `prizes` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `minimum_players` DECIMAL(3,0) NOT NULL ,
  `started` DECIMAL(1,0) NOT NULL DEFAULT '0' ,
  PRIMARY KEY (`id`) ,
  INDEX `started` (`started` ASC) )
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`tournament`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`tournament` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `tournament_id` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `start` DECIMAL(20,0) NOT NULL ,
  `draft_type` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `name` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `format` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `collection` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `stage` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `pairing` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  `round` INT(3) NULL DEFAULT NULL ,
  `prizes` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  PRIMARY KEY (`id`) )
ENGINE = InnoDB
AUTO_INCREMENT = 54
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`tournament_match`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`tournament_match` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `tournament_id` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `round` DECIMAL(2,0) NOT NULL ,
  `player_one` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `player_two` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `winner` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NULL DEFAULT NULL ,
  PRIMARY KEY (`id`) )
ENGINE = InnoDB
AUTO_INCREMENT = 161
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`tournament_player`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`tournament_player` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `tournament_id` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `player` VARCHAR(32) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `deck_name` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `deck` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `dropped` BINARY(1) NOT NULL DEFAULT '0' ,
  PRIMARY KEY (`id`) )
ENGINE = InnoDB
AUTO_INCREMENT = 437
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`transfer`
-- -----------------------------------------------------
CREATE  TABLE IF NOT EXISTS `gemp-swccg`.`transfer` (
  `id` INT(11) NOT NULL AUTO_INCREMENT ,
  `notify` INT(11) NOT NULL ,
  `player` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `reason` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `name` VARCHAR(255) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `currency` INT(11) NOT NULL ,
  `collection` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `transfer_date` DECIMAL(20,0) NOT NULL ,
  `direction` VARCHAR(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  PRIMARY KEY (`id`) ,
  INDEX `ix_player_notify` (`player`,`notify`) ,
  FULLTEXT `ft_player` (`player`) )
ENGINE = InnoDB
AUTO_INCREMENT = 4
DEFAULT CHARACTER SET = utf8
COLLATE = utf8_bin;

-- -----------------------------------------------------
-- Table `gemp-swccg`.`pile_count_by_turn`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`pile_count_by_turn` (
  `id` INT(20) NOT NULL auto_increment,
  `gameId` INT(11),
  `activeGame` BOOLEAN,
  `sequence` INT(11),
  `turnNumber` INT(11),
  `side` VARCHAR(45),
  `darkHand` INT(11),
  `darkReserveDeck` INT(11),
  `darkForcePile` INT(11),
  `darkUsedPile` INT(11),
  `darkLostPile` INT(11),
  `darkOutOfPlay` INT(11),
  `lightHand` INT(11),
  `lightReserveDeck` INT(11),
  `lightForcePile` INT(11),
  `lightUsedPile` INT(11),
  `lightLostPile` INT(11),
  `lightOutOfPlay` INT(11),
  `darkActivation` INT(11),
  `lightActivation` INT(11),
  `darkSecondsElapsed` INT(11),
  `lightSecondsElapsed` INT(11),
  `datetimeStored` DATETIME,
  PRIMARY KEY (`id`),
  INDEX `pilecount_gameId` (`gameId`),
  INDEX `pilecount_gameIdAndSequence` (`gameId`,`sequence`),
  INDEX `pilecount_activeGame` (`activeGame`)
);



-- -----------------------------------------------------
-- Table `gemp-swccg`.`ip_ban`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`ip_ban` (
  `id` int(11) NOT NULL AUTO_INCREMENT ,
  `ip` varchar(45) CHARACTER SET 'utf8' COLLATE 'utf8_bin' DEFAULT NULL ,
  `prefix` int(3) DEFAULT NULL ,
  PRIMARY KEY (`id`) ,
  UNIQUE KEY `ip_UNIQUE` (`ip`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`bot_player_stats`
-- Tracks player statistics when playing against the bot
-- Achievements stored as 144-bit bitfield (18 bytes)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`bot_player_stats` (
  `player_id` INT(11) NOT NULL ,
  `wins` INT(11) NOT NULL DEFAULT 0 ,
  `losses` INT(11) NOT NULL DEFAULT 0 ,
  `games_played` INT(11) NOT NULL DEFAULT 0 ,
  `total_ast_score` INT(11) NOT NULL DEFAULT 0 ,
  `best_route_score` INT(11) NOT NULL DEFAULT 0 ,
  `best_damage` INT(11) NOT NULL DEFAULT 0 ,
  `best_force_remaining` INT(11) NOT NULL DEFAULT 0 ,
  `best_time_seconds` INT(11) DEFAULT NULL ,
  `achievements` BINARY(18) NOT NULL DEFAULT 0 ,
  `first_seen` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ,
  `last_seen` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP ,
  PRIMARY KEY (`player_id`) ,
  CONSTRAINT `fk_bot_stats_player` FOREIGN KEY (`player_id`) REFERENCES `player` (`id`)
    ON DELETE CASCADE ON UPDATE CASCADE ,
  INDEX `idx_bot_stats_wins` (`wins` DESC) ,
  INDEX `idx_bot_stats_ast_score` (`total_ast_score` DESC) ,
  INDEX `idx_bot_stats_games` (`games_played` DESC)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`game_save`
-- Saved games (save/resume). Server-side only; deleted 15 days after the last activity.
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`game_save` (
  `game_id` VARCHAR(64) NOT NULL ,
  `owner` VARCHAR(64) NOT NULL ,
  `header` MEDIUMTEXT NOT NULL ,
  `move_log` MEDIUMBLOB NOT NULL ,
  `snapshot` MEDIUMBLOB NULL ,
  `snapshot_log_size` INT(11) NOT NULL DEFAULT 0 ,
  `snapshot_fingerprint` VARCHAR(64) NULL ,
  `updated_at` BIGINT NOT NULL ,
  PRIMARY KEY (`game_id`) ,
  INDEX `idx_game_save_owner` (`owner`) ,
  INDEX `idx_game_save_updated` (`updated_at`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`player_game_settings`
-- Settings a player keeps with the account: the Play form's options (#135) and passing in advance (docs/passing.md).
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`player_game_settings` (
  `player_id` INT(11) NOT NULL ,
  `form` VARCHAR(32) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL ,
  `format` VARCHAR(100) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL ,
  `options` TEXT CHARACTER SET utf8 COLLATE utf8_bin NOT NULL ,
  `updated` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP ,
  PRIMARY KEY (`player_id`, `form`, `format`)
);


-- -----------------------------------------------------
-- Tables `gemp-swccg`.`big_game` and `gemp-swccg`.`big_game_player`
-- Finished games for more than two players; no statistics read them (docs/multiplayer.md).
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`big_game` (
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

CREATE TABLE IF NOT EXISTS `gemp-swccg`.`big_game_player` (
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


-- -----------------------------------------------------
-- Table `gemp-swccg`.`bug_report`
-- Problems that players report from inside a game, and reports about a player (reported_id, reason and games; game_id is empty),
-- and feedback (kind: 'like' or 'idea'; NULL for the others).
-- Only admins read them (they hold both decks).
-- Never stores an email address or an IP address.
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`bug_report` (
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
  `reported_id` INT(11) NULL ,
  `reason` VARCHAR(64) NULL ,
  `games` VARCHAR(255) NULL ,
  `kind` VARCHAR(8) NULL ,
  `may_quote` TINYINT(1) NOT NULL DEFAULT 0 ,
  `moment` VARCHAR(500) NULL ,
  `card_id` VARCHAR(24) NULL ,
  PRIMARY KEY (`id`) ,
  INDEX `idx_bug_report_status` (`status`, `id`) ,
  INDEX `idx_bug_report_game` (`game_id`) ,
  INDEX `idx_bug_report_reported` (`reported_id`, `status`) ,
  INDEX `idx_bug_report_card` (`card_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`player_notice`
-- Small notices to a player: thanks from another player after a game, once for each game (update_add_feedback.sql).
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`player_notice` (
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


-- -----------------------------------------------------
-- Table `gemp-swccg`.`report_blocked`
-- Accounts whose reports an administrator has stopped.
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`report_blocked` (
  `player_id` INT(11) NOT NULL ,
  `created_at` BIGINT NOT NULL ,
  PRIMARY KEY (`player_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`player_tournament`
-- Player-made tournaments that wait for players or are being played, so that they go on after a restart.
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`player_tournament` (
  `tournament_id` VARCHAR(64) NOT NULL ,
  `state` MEDIUMTEXT NOT NULL ,
  `updated_at` BIGINT NOT NULL ,
  PRIMARY KEY (`tournament_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`metrics_event`
-- Guest/play metrics. Never stores IP, username, email, user agent, location,
-- chat or decklists. Raw rows are deleted after 90 days.
-- event_time is UTC epoch milliseconds truncated to the minute.
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`metrics_event` (
  `id` BIGINT NOT NULL AUTO_INCREMENT ,
  `event_time` BIGINT NOT NULL ,
  `event` VARCHAR(32) NOT NULL ,
  `guest_id` VARCHAR(64) NULL ,
  `game_id` VARCHAR(64) NULL ,
  `logged_in` TINYINT(1) NOT NULL DEFAULT 0 ,
  `details` TEXT NULL ,
  PRIMARY KEY (`id`) ,
  INDEX `idx_metrics_event_time` (`event_time`) ,
  INDEX `idx_metrics_event_type` (`event`, `event_time`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;


-- -----------------------------------------------------
-- Table `gemp-swccg`.`metrics_daily`
-- Totals for one UTC day. No guest or game ids. Kept indefinitely.
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `gemp-swccg`.`metrics_daily` (
  `day` DATE NOT NULL ,
  `metric` VARCHAR(64) NOT NULL ,
  `count` INT(11) NOT NULL DEFAULT 0 ,
  PRIMARY KEY (`day`, `metric`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;








-- -----------------------------------------------------
-- The deck catalogue; what is in it: update_add_deck_catalog.sql, update_deck_catalog_event_type.sql
-- -----------------------------------------------------

CREATE TABLE IF NOT EXISTS `gemp-swccg`.`deck_catalog` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT ,
  `source` VARCHAR(10) CHARACTER SET 'ascii' COLLATE 'ascii_bin' NOT NULL ,
  `source_key` VARCHAR(190) NOT NULL ,
  `alias` VARCHAR(190) NULL ,
  `revision` CHAR(40) CHARACTER SET 'ascii' COLLATE 'ascii_bin' NOT NULL ,
  `name` VARCHAR(190) NOT NULL ,
  `page` VARCHAR(255) NULL ,
  `player` VARCHAR(190) NULL ,
  `event_id` VARCHAR(190) NULL ,
  `event` VARCHAR(190) NULL ,
  `event_type` VARCHAR(20) CHARACTER SET 'ascii' COLLATE 'ascii_bin' NULL ,
  `stage` VARCHAR(60) NULL ,
  `format` VARCHAR(100) NULL ,
  `format_name` VARCHAR(100) NULL ,
  `played_at` BIGINT NOT NULL ,
  `date` VARCHAR(10) NULL ,
  `year` SMALLINT NULL ,
  `side` CHAR(1) CHARACTER SET 'ascii' COLLATE 'ascii_bin' NULL ,
  `finish` VARCHAR(60) NULL ,
  `wins` SMALLINT NULL ,
  `start` VARCHAR(190) NULL ,
  `archetype` VARCHAR(120) NULL ,
  `size` SMALLINT NOT NULL ,
  `complete` TINYINT(1) NOT NULL ,
  `cards` TEXT CHARACTER SET 'ascii' COLLATE 'ascii_bin' NOT NULL ,
  `notes` MEDIUMTEXT NULL ,
  PRIMARY KEY (`id`) ,
  UNIQUE INDEX `deck_catalog_source` (`source`, `source_key`) ,
  INDEX `idx_deck_catalog_alias` (`alias`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_bin;

CREATE TABLE IF NOT EXISTS `gemp-swccg`.`deck_catalog_title` (
  `id` MEDIUMINT UNSIGNED NOT NULL AUTO_INCREMENT ,
  `title` VARCHAR(190) NOT NULL ,
  PRIMARY KEY (`id`) ,
  UNIQUE INDEX `deck_catalog_title_once` (`title`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_bin;

CREATE TABLE IF NOT EXISTS `gemp-swccg`.`deck_catalog_card` (
  `title_id` MEDIUMINT UNSIGNED NOT NULL ,
  `deck_id` INT UNSIGNED NOT NULL ,
  PRIMARY KEY (`title_id`, `deck_id`) ,
  INDEX `idx_deck_catalog_card_deck` (`deck_id`)
)
ENGINE=InnoDB;

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
