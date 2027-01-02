-- Which credit rewards an account has been paid (#2001, docs/credits.md): each once, and one at most per game.
-- The server creates this table on first use; run this by hand only where it may not create tables.
-- Rollback: DROP TABLE credit_reward; (everybody could then earn everything again)
CREATE TABLE IF NOT EXISTS credit_reward (
  player_id INT(11) NOT NULL,
  reward VARCHAR(100) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
  game_id VARCHAR(45) CHARACTER SET utf8 COLLATE utf8_bin NULL,
  credits INT(11) NOT NULL,
  paid_at DECIMAL(20,0) NOT NULL,
  PRIMARY KEY (player_id, reward),
  UNIQUE KEY credit_reward_game (player_id, game_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;
