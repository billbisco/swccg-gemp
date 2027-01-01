package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Rendezvous Point */
public class Card_7_123o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("point", "7_123o"); // Rendezvous Point
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("pilot", "1_27"); // Rebel Pilot
                }},
                new HashMap<>() {{
                    put("destroyer", "2_155"); // Victory-Class Star Destroyer
                    put("pilot", "1_180"); // Imperial Pilot
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void RendezvousPointPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("point").getBlueprint();

        assertEquals("Rendezvous Point", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.SPACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void RendezvousPointPrintedYourStarshipsDeployForTwoLessHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("point"));
        scn.MoveCardsToLSHand(scn.GetLSCard("falcon"), scn.GetLSCard("pilot"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(3 - 2, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("falcon"), scn.GetLSCard("falcon"), scn.GetLSCard("point"), false, null, false, 0, null, false), scn.epsilon);
        assertEquals(3, scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), scn.GetLSCard("falcon"), scn.GetLSCard("falcon"), scn.GetDSStartingLocation(), false, null, false, 0, null, false), scn.epsilon);
    }
    @Test
    public void RendezvousPointPrintedCancelsOpponentsForceDrainsAndNeitherMayYouDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("point"));
        scn.MoveCardsToLocation(scn.GetLSCard("point"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(scn.GetLSCard("point")));
    }
}
