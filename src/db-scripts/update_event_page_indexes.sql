-- Update script: indexes for the page of one event (event.html): the games of a tournament and of a league in game_history, and a tournament by its id.
-- Without them the page works, but each first look at an event reads the whole of game_history.
-- Safe to run multiple times (uses IF NOT EXISTS).
ALTER TABLE game_history ADD INDEX IF NOT EXISTS game_history_tournament (tournament(100), start_date), ADD INDEX IF NOT EXISTS game_history_league (league_type, start_date);
ALTER TABLE tournament ADD INDEX IF NOT EXISTS tournament_tid (tournament_id);
