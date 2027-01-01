package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Kebyc (printed) */
public class Card_5_004o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_4o"); // ?
                    put("bespin", "5_76"); // Bespin
                    put("cloud", "5_77"); // Bespin: Cloud City
                    put("casino", "7_111"); // Cloud City: Casino
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KebycPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kebyc", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
            add(Keyword.FEMALE);
        }});
    }
    /** Light Side drains at the cloud sector of Bespin, with Kebyc at the given site; Dark Side is losing the Force. */
    private VirtualTableScenario GetDrained(boolean kebycOnBespin) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("cloud"));
        scn.MoveLocationToTable(scn.GetLSCard("casino"));
        scn.MoveCardsToLocation(scn.GetLSCard("cloud"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(kebycOnBespin ? scn.GetLSCard("casino") : scn.GetLSCard("bespin"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("trooper"));
        scn.LSForceDrainAt(scn.GetLSCard("cloud"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void KebycPrintedMakesForceDrainAtRelatedCloudSectorComeFromReserveDeck() {
        var scn = GetDrained(true);
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSReserveDeck()));
    }

    @Test
    public void KebycPrintedDoesNothingWhenNotAtSite() {
        var scn = GetDrained(false);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
    }
}
