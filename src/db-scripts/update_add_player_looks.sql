-- What players bought for their looks, and what they wear (#2003, docs/credits.md): titles, card backs, mats, paints, rooms, scenes and keepsakes.
-- The server creates these tables on first use; run this by hand only where it may not create tables.
-- Rollback: DROP TABLE player_look, player_look_choice; (what was bought is gone and not paid back)
CREATE TABLE IF NOT EXISTS player_look (
  player_id INT(11) NOT NULL,
  item VARCHAR(50) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  credits INT(11) NOT NULL,
  bought_at DECIMAL(20,0) NOT NULL,
  PRIMARY KEY (player_id, item)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

CREATE TABLE IF NOT EXISTS player_look_choice (
  player_id INT(11) NOT NULL,
  kind VARCHAR(20) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  item VARCHAR(50) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  PRIMARY KEY (player_id, kind)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;
