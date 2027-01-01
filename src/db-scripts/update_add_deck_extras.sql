-- Update script: the versions of a deck before each save, and its Maybe pile and notes.
-- Safe to run multiple times (uses IF NOT EXISTS). The server runs without it: decks are saved as before, no versions are
-- kept, and the deck builder says that the Maybe pile and notes can't be saved yet. It looks again each time, so it needs
-- no restart.
-- deck_id is deck.id, so both follow a deck through a new name and a merged account. The server deletes them with the deck,
-- and for a closed account also where the deck itself stays because it was used in a league or tournament.
-- deck_version.contents: as in deck.contents. saved_at: when that version was saved, NULL when the deck has no date.
-- replaced_at: when the next save took its place. The server keeps the last 30 of each deck.
-- deck_extra.maybe: ids of cards, separated by commas; never part of the deck. notes: the owner's own words, at most 2000
-- characters; only the owner sees them.
-- Rollback: DROP TABLE deck_version; DROP TABLE deck_extra;

CREATE TABLE IF NOT EXISTS `deck_version` (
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

CREATE TABLE IF NOT EXISTS `deck_extra` (
  `deck_id` INT(11) NOT NULL ,
  `maybe` TEXT CHARACTER SET 'utf8' COLLATE 'utf8_bin' NOT NULL ,
  `notes` TEXT CHARACTER SET 'utf8mb4' COLLATE 'utf8mb4_bin' NOT NULL ,
  PRIMARY KEY (`deck_id`)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;
