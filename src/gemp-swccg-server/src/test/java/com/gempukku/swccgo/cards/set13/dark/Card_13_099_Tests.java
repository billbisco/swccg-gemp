package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_099_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("insert", "1_42");
                }},
                new HashMap<>() {{
                    put("card", "13_99");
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
    public void YouCannotHideForeverStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("You Cannot Hide Forever", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YouCannotHideForeverCancelsInsertCardJustInserted() {
        for (boolean shield : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (shield)
                scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
            scn.MoveCardsToLSHand(scn.GetLSCard("insert"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSPlayCard(scn.GetLSCard("insert"));
            scn.PassAllResponses();
            assertEquals(!shield, scn.GetLSCard("insert").isInserted());
            if (shield)
                assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("insert"));
        }
    }

    /** Dark Side activates past an 'insert' card; may it still activate Force? */
    private boolean MayStillActivate(boolean shield) {
        var scn = GetScenario();
        scn.StartGame();
        if (shield)
            scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetLSCard("insert"), scn.GetDSFiller(1));
        scn.GetLSCard("insert").setInserted(true);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided("1");
        scn.PassAllResponses();
        if (scn.LSAnyDecisionsAvailable())
            scn.LSPass();
        return scn.DSActionAvailable("Activate Force");
    }

    @Test
    public void YouCannotHideForeverCancelsInsertCardJustRevealed() {
        assertFalse(MayStillActivate(false));
        assertTrue(MayStillActivate(true));
    }
}
