package com.gempukku.swccgo.hall;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.save.*;
import com.gempukku.swccgo.game.setup.GameOption;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.game.setup.GameSetup;
import com.gempukku.swccgo.guest.PlayNowBot;
import com.gempukku.swccgo.guest.PlayNowSide;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import org.junit.Test;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/** The options "Reverts: limit" and "Rules: original persona rule" in a saved game. */
public class RevertAndPersonaSaveTests {
    @Test
    public void ASavedGameKeepsTheOptionsAndTheRevertsMade() throws Exception {
        var formats = VirtualTableScenario._formatLibrary;
        var library = VirtualTableScenario._cardLibrary;
        var codec = new GameSaveCodec(library, formats, SaveBuild.current());
        var saves = new PlayNowSaves(new InMemoryGameSaveDAO(), codec, Clock.systemUTC(), SavedGameManager.Settings.defaults(),
                null, null, formats, library, false, null, null);
        var header = PlayNowSaves.header("options-save", "player", PlayNowSide.LIGHT, PlayNowBot.OZZEL, 1234);
        header.gameSetup = GameSetup.of(formats.getFormat(header.formatCode),
                Map.of(GameOptions.REVERT_LIMIT, "1", GameOptions.ORIGINAL_PERSONA_RULE, "true"), GameOption.Scope.BOT).toJson();
        header = GameSaveHeader.fromJson(header.toJson());
        header.kryoClassList = codec.getBuild().getClassListFingerprint();
        var root = saves.newGame(header);
        var count = DefaultSwccgGame.class.getDeclaredMethod("countRevert", String.class);
        count.setAccessible(true);
        count.invoke(root.game(), "player");
        assertFalse(root.game().mayRevert("player"));

        var resumer = new GameResumer(codec, saves);
        var snapshot = resumer.resume(new GameSave(header, new DecisionLog(), codec.write(root), 0, codec.getBuild().getClassFingerprint()));
        assertEquals(GameResumer.Method.SNAPSHOT, snapshot.method());
        assertFalse(snapshot.root().game().mayRevert("player"));
        var moves = resumer.resume(new GameSave(header, new DecisionLog(), null, 0, null));
        for (var game : List.of(snapshot.root().game(), moves.root().game())) {
            assertEquals(Integer.valueOf(1), game.getGameState().getMostReverts());
            assertTrue(flag(game));
        }
    }

    private static boolean flag(DefaultSwccgGame game) throws Exception {
        var field = com.gempukku.swccgo.game.state.GameState.class.getDeclaredField("_originalPersonaRule");
        field.setAccessible(true);
        return field.getBoolean(game.getGameState());
    }
}
