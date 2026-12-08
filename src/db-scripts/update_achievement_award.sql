-- swccg-guild/work#1447: one award row per account, achievement, and finished game.
-- event_key is null on a hall game (silver). A tournament name or a league type makes the row gold.
-- Rollback: DROP TABLE achievement_award;
CREATE TABLE IF NOT EXISTS achievement_award (
  id INT(11) NOT NULL AUTO_INCREMENT,
  player_id INT(11) NOT NULL,
  achievement_id VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  game_id INT(11) NOT NULL,
  event_key VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL,
  metal VARCHAR(8) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  detail VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL,
  earned_at DECIMAL(20,0) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY achievement_award_once (player_id, achievement_id, game_id),
  INDEX achievement_award_player (player_id, achievement_id),
  INDEX achievement_award_event (event_key, achievement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;
