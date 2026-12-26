package com.gempukku.swccgo.rules.persona;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.setup.GameOption;
import com.gempukku.swccgo.game.setup.GameOptions;
import com.gempukku.swccgo.game.setup.GameSetup;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/** The game option "Rules: original persona rule": one Lando on table, not one for each player. */
public class OriginalPersonaRuleTests {
    private static VirtualTableScenario game(boolean original) {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("tamtel", "6_042"); // Tamtel Skreej: the persona Lando under another title
                    put("lando", "5_5");
                }},
                new HashMap<>() {{
                    put("dsLando", "5_99");
                    put("tower", "5_172"); // Cloud City: Security Tower
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
        scn.gameState().setOriginalPersonaRule(original);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tower"));
        return scn;
    }

    @Test
    public void TheOtherSidesLandoKeepsYoursInHand() {
        for (boolean original : new boolean[]{true, false}) {
            var scn = game(original);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("tamtel"));
            scn.MoveCardsToDSHand(scn.GetDSCard("dsLando"));
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(!original, scn.DSDeployAvailable(scn.GetDSCard("dsLando")));
            // when he has left, yours may come
            scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("tamtel"));
            assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), scn.GetDSCard("dsLando")));
        }
    }

    @Test
    public void ReplacingTheOpponentsLandoStillWorks() {
        var scn = game(true);
        var tower = scn.GetDSCard("tower");
        scn.MoveCardsToLocation(tower, scn.GetDSCard("dsLando"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lando"));
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("lando"), "Convert");
        scn.LSChooseCard(scn.GetDSCard("dsLando"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("lando").getZone().isInPlay());
        assertFalse(scn.GetDSCard("dsLando").getZone().isInPlay());
    }

    @Test
    public void ItIsAnOptionForTwoPlayersAndOffByDefault() {
        var format = VirtualTableScenario._formatLibrary.getFormat("open");
        assertEquals("false", GameSetup.of(format, Map.of(), GameOption.Scope.CASUAL).get(GameOptions.ORIGINAL_PERSONA_RULE, format));
        assertEquals("Off", GameOptions.get(GameOptions.ORIGINAL_PERSONA_RULE).getDefaultLabel(format));
        assertEquals("true", GameSetup.of(format, Map.of(GameOptions.ORIGINAL_PERSONA_RULE, "true"), GameOption.Scope.LEAGUE)
                .get(GameOptions.ORIGINAL_PERSONA_RULE, format));
    }
}
