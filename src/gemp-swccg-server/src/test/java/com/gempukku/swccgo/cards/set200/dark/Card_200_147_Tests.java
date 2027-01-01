package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Fanfare */
public class Card_200_147_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("areas", "9_40"); // Staging Areas
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "200_147");
                    put("effect", "3_98"); // Breached Defenses
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FanfareTatooineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Fanfare", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void FanfareTatooinePlaysOnTableAndMayTakeImmediateEffectIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("effect"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take Immediate Effect into hand");
        scn.DSChooseCard(scn.GetDSCard("effect"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("effect"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }


    @Test
    public void FanfareTatooineStagingAreasIsSuspendedUnlessOpponentOccupiesBattlegroundSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("areas"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("areas").isSuspended());
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetLSCard("areas").isSuspended());
    }
}
