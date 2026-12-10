-- Long-running multi-format events. swccg-guild/work#1428.
-- The Java store also creates these on first use. Rollback:
--   DROP TABLE lr_audit, lr_pairing, lr_format_entry, lr_participant, lr_leg, lr_event;

CREATE TABLE IF NOT EXISTS lr_event (
    id INT(11) NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    description TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,
    status VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    scoring_config TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,
    td_list TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

CREATE TABLE IF NOT EXISTS lr_leg (
    id INT(11) NOT NULL AUTO_INCREMENT,
    event_id INT(11) NOT NULL,
    leg_order INT(11) NOT NULL,
    format_code VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    game_setup TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,
    window_start DECIMAL(20,0) NOT NULL,
    window_end DECIMAL(20,0) NOT NULL,
    PRIMARY KEY (id),
    INDEX lr_leg_event (event_id, leg_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

CREATE TABLE IF NOT EXISTS lr_participant (
    id INT(11) NOT NULL AUTO_INCREMENT,
    event_id INT(11) NOT NULL,
    player_id INT(11) NOT NULL,
    status VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    tier VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NULL,
    joined_at DECIMAL(20,0) NOT NULL,
    withdrawn_at DECIMAL(20,0) NULL,
    notes VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL,
    PRIMARY KEY (id),
    UNIQUE KEY lr_participant_once (event_id, player_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

CREATE TABLE IF NOT EXISTS lr_format_entry (
    id INT(11) NOT NULL AUTO_INCREMENT,
    event_id INT(11) NOT NULL,
    leg_id INT(11) NOT NULL,
    player_id INT(11) NOT NULL,
    status VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY lr_format_entry_once (leg_id, player_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

CREATE TABLE IF NOT EXISTS lr_pairing (
    id INT(11) NOT NULL AUTO_INCREMENT,
    event_id INT(11) NOT NULL,
    leg_id INT(11) NOT NULL,
    player_a INT(11) NOT NULL,
    player_b INT(11) NOT NULL,
    window_start DECIMAL(20,0) NOT NULL,
    window_end DECIMAL(20,0) NOT NULL,
    state VARCHAR(16) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    game_id VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NULL,
    winner_id INT(11) NULL,
    recorded_by VARCHAR(8) CHARACTER SET utf8 COLLATE utf8_bin NULL,
    reason VARCHAR(255) CHARACTER SET utf8 COLLATE utf8_bin NULL,
    light_player_id INT(11) NULL,
    PRIMARY KEY (id),
    INDEX lr_pairing_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;

CREATE TABLE IF NOT EXISTS lr_audit (
    id INT(11) NOT NULL AUTO_INCREMENT,
    event_id INT(11) NOT NULL,
    actor VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    at_time DECIMAL(20,0) NOT NULL,
    action VARCHAR(64) CHARACTER SET utf8 COLLATE utf8_bin NOT NULL,
    before_json TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,
    after_json TEXT CHARACTER SET utf8 COLLATE utf8_bin NULL,
    PRIMARY KEY (id),
    INDEX lr_audit_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_bin;
