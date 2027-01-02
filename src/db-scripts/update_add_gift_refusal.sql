-- #2003: from whom a player takes no gifts: players they have muted; from_id 0 is everybody.
-- The server makes the table itself when it is missing.
-- Rollback: DROP TABLE player_gift_refusal;
CREATE TABLE IF NOT EXISTS player_gift_refusal (
  player_id INT(11) NOT NULL ,
  from_id INT(11) NOT NULL ,
  PRIMARY KEY (player_id, from_id)
)
ENGINE=InnoDB
DEFAULT CHARSET=utf8
COLLATE=utf8_bin;
