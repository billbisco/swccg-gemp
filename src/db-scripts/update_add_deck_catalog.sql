-- Update script: one catalogue of the decks that everybody may read: the decklists of the wiki, the decks that finished
-- events have made public, and the sample decks. "Find a deck" finds what is in it and opens decks from it.
-- Safe to run multiple times (uses IF NOT EXISTS). The server runs without it, and with it while it has no decks of the
-- wiki: the decks then come from where they are, and those of the wiki are opened from the wiki's files, as before. It looks again
-- every ten minutes, so it needs no restart.
-- After this script fill it from the wiki's file: com.gempukku.swccgo.decks.DeckCatalogImport, see docs/deck-catalogue.md.
-- The server itself keeps the decks of events and the sample decks in step. Everything in here is a copy: it can be
-- emptied and filled again at any time (the ids of the decks are then new).
--
-- deck_catalog.id: names the deck in GEMP ("c123"). source: 'wiki', 'tournament', 'league' or 'sample'. source_key: the
-- number of the wiki page; the number of the entry in the tournament; event and list of a league; the sample's name.
-- alias: another name that leads to it: the deck file uploaded to the wiki, or the league game. revision: a hash of all of the
-- deck; the same hash means that nothing is to be written. page: the title of the wiki page. played_at: milliseconds, 0 when
-- unknown. date: as exact as it is known. side: 'L' or 'D'.
-- cards: "1_168:2,7_297|13_54", the exact cards of GEMP with their numbers, then those outside the deck; empty when GEMP
-- can't tell all of them. notes: JSON, what the player has to know: cards that GEMP lacks, stand-ins, lines nobody can read.
-- deck_catalog_title: every title of a card. All versions of a card have one title and one number.
-- deck_catalog_card: which decks have a card, in any version, in the deck or outside it.
-- Rollback: DROP TABLE deck_catalog_card; DROP TABLE deck_catalog_title; DROP TABLE deck_catalog;

CREATE TABLE IF NOT EXISTS `deck_catalog` (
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

CREATE TABLE IF NOT EXISTS `deck_catalog_title` (
  `id` MEDIUMINT UNSIGNED NOT NULL AUTO_INCREMENT ,
  `title` VARCHAR(190) NOT NULL ,
  PRIMARY KEY (`id`) ,
  UNIQUE INDEX `deck_catalog_title_once` (`title`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_bin;

CREATE TABLE IF NOT EXISTS `deck_catalog_card` (
  `title_id` MEDIUMINT UNSIGNED NOT NULL ,
  `deck_id` INT UNSIGNED NOT NULL ,
  PRIMARY KEY (`title_id`, `deck_id`) ,
  INDEX `idx_deck_catalog_card_deck` (`deck_id`)
)
ENGINE=InnoDB;
