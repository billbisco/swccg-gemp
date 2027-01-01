package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dagobah", "217_33");
                    put("hut", "216_26");
                    put("test", "225_48");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DagobahStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dagobah").getBlueprint();

        assertEquals("Dagobah", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("dagobah")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("dagobah")));
        assertTrue(card.hasVirtualSuffix());
        assertEquals(9, card.getParsec(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_17);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DagobahTakesJediTestOrDagobahSiteIntoHandOncePerTurn() {
        var scn = GetScenario();
        var dagobah = scn.GetLSCard("dagobah");
        var hut = scn.GetLSCard("hut");
        var test = scn.GetLSCard("test");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(dagobah);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(hut, test, luke);
        scn.LSUseCardAction(dagobah, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(test);
        scn.PassAllResponses();
        assertInHand(test);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(dagobah, "Take card into hand"));
    }

    @Test
    public void DagobahAllowsNoForceDrainsByEitherPlayer() {
        var scn = GetScenario();
        var dagobah = scn.GetLSCard("dagobah");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(dagobah);
        scn.MoveCardsToLocation(dagobah, tie);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(dagobah));

        scn.MoveCardsToDSHand(tie);
        scn.MoveCardsToLocation(dagobah, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(dagobah));
    }
}
