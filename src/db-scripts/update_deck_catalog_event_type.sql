-- Update script: the kind of event a deck of the wiki is from (World Championship, national, local ...), so that "Find a deck" can be
-- searched by it. Needs update_add_deck_catalog.sql. Safe to run multiple times. The server runs without it, and needs no restart after it.
-- The next com.gempukku.swccgo.decks.DeckCatalogImport fills the column, from event_type of the wiki's index (docs/deck-catalogue.md). Until
-- then it is NULL and the finder does not offer the filter. The decks of events on GEMP keep NULL: all of them are online.
-- Rollback: ALTER TABLE deck_catalog DROP COLUMN IF EXISTS event_type; and then import again.

ALTER TABLE `deck_catalog` ADD COLUMN IF NOT EXISTS `event_type` VARCHAR(20) CHARACTER SET 'ascii' COLLATE 'ascii_bin' NULL AFTER `event`;
