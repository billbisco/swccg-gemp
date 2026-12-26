package com.gempukku.swccgo.game;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.setup.GameOption;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.game.setup.GameSetup;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.framework.VirtualTableScenario.DS;
import static com.gempukku.swccgo.framework.VirtualTableScenario.LS;
import static org.junit.jupiter.api.Assertions.*;

/** The game option "Reverts: limit": how many times each player may take the game back. */
public class RevertLimitTests {
    private static VirtualTableScenario game(Integer limit) {
        VirtualTableScenario scn = new VirtualTableScenario(new HashMap<>(Map.of("luke", "1_19")), new HashMap<>(Map.of("vader", "1_168")));
        scn.game().getGameState().setMostReverts(limit);
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    private static boolean offered(VirtualTableScenario scn, String player) {
        return "true".equals(scn.GetAwaitingDecision(player).getDecisionParameters().get("revertEligible")[0]);
    }

    /** Asks for the last state but one that is kept, and goes on to the same place when it was allowed. */
    private static void revert(VirtualTableScenario scn, String player, boolean allowed) {
        String other = player.equals(LS) ? DS : LS;
        scn.PlayerDecided(player, "revert");
        assertTrue(scn.GetAwaitingDecision(player).getText().startsWith("Choose game state"));
        scn.PlayerDecided(player, String.valueOf(scn.GetAwaitingDecision(player).getDecisionParameters().get("results").length - 2));
        scn.ChooseOption(other, allowed ? "Yes" : "No");
        if (allowed) {
            scn.ResetGameState();
            scn.SkipToLSTurn(Phase.CONTROL);
        }
    }

    @Test
    public void WithoutALimitRevertsGoOn() {
        VirtualTableScenario scn = game(null);
        for (int i = 0; i < 4; i++) {
            assertTrue(offered(scn, LS));
            revert(scn, LS, true);
        }
        assertTrue(offered(scn, LS));
    }

    @Test
    public void EachPlayerHasTheirOwnNumberAndARefusalDoesNotCount() {
        VirtualTableScenario scn = game(2);
        revert(scn, LS, false);
        revert(scn, LS, true);
        assertTrue(offered(scn, LS));
        revert(scn, LS, true);
        assertFalse(scn.game().mayRevert(LS), "a revert does not give the reverts back");
        assertTrue(scn.game().mayRevert(DS));
        assertFalse(offered(scn, LS));
        // a page that asks all the same is simply asked again
        scn.PlayerDecided(LS, "revert");
        assertTrue(scn.GetAwaitingDecision(LS).getText().startsWith("Choose Control action"));
        assertFalse(scn.game().isRestoreSnapshotPending());
    }

    @Test
    public void NoneMeansNone() {
        VirtualTableScenario scn = game(0);
        assertFalse(offered(scn, LS));
        assertFalse(scn.game().mayRevert(DS));
    }

    @Test
    public void TheOptionShowsItsLimitAndRefusesOddNumbers() {
        var format = VirtualTableScenario._formatLibrary.getFormat("open");
        GameOption option = GameOptions.get(GameOptions.REVERT_LIMIT);
        assertNull(GameSetup.of(format, Map.of(), GameOption.Scope.CASUAL).get(GameOptions.REVERT_LIMIT, format));
        var three = GameSetup.of(format, Map.of(GameOptions.REVERT_LIMIT, "3"), GameOption.Scope.CASUAL);
        assertEquals("3", three.get(GameOptions.REVERT_LIMIT, format));
        assertEquals("Reverts: at most 3 a player", option.getShortLabel("3"));
        assertEquals("Reverts: none", option.getShortLabel("0"));
        assertThrows(IllegalArgumentException.class, () -> GameSetup.of(format, Map.of(GameOptions.REVERT_LIMIT, "21"), GameOption.Scope.CASUAL));
    }
}
