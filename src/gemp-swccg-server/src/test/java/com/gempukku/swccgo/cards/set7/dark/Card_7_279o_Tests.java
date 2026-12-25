package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_279o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "4_2");
                    put("bog", "4_85");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("dagobah", "7_279o");
                    put("vader", "1_168");
                    put("destroyer", "1_302");
                }},
                20,
                20,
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
        var card = scn.GetDSCard("dagobah").getBlueprint();

        assertEquals("Dagobah", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
    }

    private boolean ForceDrainGoesOn(PhysicalCardImpl site, PhysicalCardImpl drainer, PhysicalCardImpl atDagobah, VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dagobah"));
        scn.MoveLocationToTable(scn.GetLSCard("bog"));
        if (atDagobah != null) {
            scn.MoveCardsToLocation(scn.GetDSCard("dagobah"), atDagobah);
        }
        scn.MoveCardsToLocation(site, drainer);
        if (drainer.getOwner().equals(VirtualTableScenario.LS)) {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
        }
        else {
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(site);
        }
        return scn.gameState().getForceDrainState().canContinue();
    }

    @Test
    public void DagobahCancelsOpponentsForceDrainsAtRelatedLocationsIfOccupied() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var bog = scn.GetLSCard("bog");

        //test1: Dagobah not occupied; test2: occupied by Dark Side
        assertTrue(ForceDrainGoesOn(bog, yoda, null, scn)); //test1
        scn = GetScenario();
        assertFalse(ForceDrainGoesOn(scn.GetLSCard("bog"), scn.GetLSCard("yoda"), scn.GetDSCard("destroyer"), scn)); //test2
    }

    @Test
    public void DagobahDoesNotCancelDarkSidesOwnForceDrainsAtRelatedLocations() {
        var scn = GetScenario();
        var bog = scn.GetLSCard("bog");
        var vader = scn.GetDSCard("vader");
        var destroyer = scn.GetDSCard("destroyer");

        assertTrue(ForceDrainGoesOn(bog, vader, destroyer, scn));
    }

    @Test
    public void DagobahLightSideCancelsDarkSidesForceDrainHere() {
        var scn = GetScenario();
        var dagobah = scn.GetDSCard("dagobah");
        var destroyer = scn.GetDSCard("destroyer");

        assertFalse(ForceDrainGoesOn(dagobah, destroyer, null, scn));
    }

    @Test
    public void DagobahLightSideMayNotForceDrainHere() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var bog = scn.GetLSCard("bog");
        var xwing = scn.GetLSCard("xwing");
        var dagobah = scn.GetDSCard("dagobah");

        scn.StartGame();
        scn.MoveLocationToTable(dagobah);
        scn.MoveLocationToTable(bog);
        scn.MoveCardsToLocation(dagobah, xwing);
        scn.MoveCardsToLocation(bog, yoda);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(bog));
        assertFalse(scn.LSForceDrainAvailable(dagobah));
    }
}
