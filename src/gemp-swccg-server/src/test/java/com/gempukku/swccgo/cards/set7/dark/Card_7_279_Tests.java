package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_7_279_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("jungle", "4_86");
                }},
                new HashMap<>() {{
                    put("dagobah", "7_279");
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
        var card = scn.GetDSCard("dagobah").getBlueprint();

        assertEquals("Dagobah", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(9, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DagobahDarkPreventsBothPlayersFromForceDrainingHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dagobah"));
        scn.MoveCardsToLocation(scn.GetDSCard("dagobah"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(scn.GetDSCard("dagobah")));
        scn.MoveOutOfPlay(scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSCard("dagobah"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(scn.GetDSCard("dagobah")));
    }

    @Test
    public void DagobahDarkPreventsLightSideForceDrainsAtRelatedLocationsIfDarkSideOccupies() {
        for (boolean occupies : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("dagobah"));
            scn.MoveLocationToTable(scn.GetLSCard("jungle"));
            scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSCard("luke"));
            if (occupies)
                scn.MoveCardsToLocation(scn.GetDSCard("dagobah"), scn.GetDSCard("tie"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(!occupies, scn.LSForceDrainAvailable(scn.GetLSCard("jungle")));
        }
    }
}
