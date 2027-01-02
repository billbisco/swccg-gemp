package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.save.GameSaveHeader;
import com.gempukku.swccgo.game.save.SaveRoot;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import com.gempukku.swccgo.logic.timing.DefaultUserFeedback;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/** A game as it was at its start, made again from its header, to replay its answers on. */
public final class GameFromHeader {
    private GameFromHeader() {
    }

    /** @param bots makes a seat's bot; null when nobody will ask the bots, because their answers are known */
    public static SaveRoot start(GameSaveHeader header, SwccgoFormatLibrary formats, SwccgCardBlueprintLibrary library,
                                 Function<String, SwccgAiController> bots) {
        SaveRoot root = make(header, formats, library, bots);
        root.game().startGame();
        return root;
    }

    /** The same before its start, so that somebody can listen from the first moment on. */
    public static SaveRoot make(GameSaveHeader header, SwccgoFormatLibrary formats, SwccgCardBlueprintLibrary library,
                                Function<String, SwccgAiController> bots) {
        if (header.table != null && !header.table.canBeMadeAgain())
            throw new IllegalArgumentException("A " + header.table.kind + " table can't be made again from its header");
        GameSetup setup = formats.storedSetup(header.formatCode, header.gameSetup);
        SwccgFormat format = formats.effectiveFormat(setup);
        // Two players' decks come in a HashMap in a live game too (SwccgGameMediator); the engine goes by its order
        Map<String, SwccgDeck> decks = header.mode == null ? new HashMap<>() : new LinkedHashMap<>();
        Map<String, Integer> clocks = new HashMap<>();
        Map<String, SwccgAiController> controllers = new HashMap<>();
        for (GameSaveHeader.Seat seat : header.seats) {
            decks.put(seat.playerId, seat.toDeck());
            clocks.put(seat.playerId, 0);
            if (seat.bot != null && bots != null)
                controllers.put(seat.playerId, bots.apply(seat.bot));
        }
        DefaultUserFeedback feedback = new DefaultUserFeedback();
        DefaultSwccgGame game = new DefaultSwccgGame(format, header.toSeatPlan(), decks, feedback, library, clocks,
                Boolean.TRUE.equals(header.bonusAbilities));
        feedback.setGame(game);
        MiniGameTables.makeAgain(game, header);
        game.getGameState().setRandomSeed(header.seed);
        game.getGameState().setStartingCredits(header.startingCredits);
        HallServer.applySetup(game.getGameState(), setup, format, HallServer.optionFormat(formats, format));
        return new SaveRoot(game, feedback, controllers);
    }
}
