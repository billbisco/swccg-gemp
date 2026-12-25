package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("strike", "7_60");
                    put("slip", "7_83");
                    put("slip2", "2_47");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("advisor", "6_160");
                    put("effect", "4_116");
                    put("tk", "1_194");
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
    public void DrawTheirFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("strike").getBlueprint();

        assertEquals("Draw Their Fire", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Effect is on table; the given player initiates a battle at the Dark Side starting location. */
    private VirtualTableScenario Battle(boolean dark, int opponentsForce) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("strike"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tk"), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("advisor"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        if (dark)
            scn.SkipToPhase(Phase.BATTLE);
        else
            scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.DSActivateForceCheat(opponentsForce + (dark == true ? 1 : 0));
        if (dark)
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
        else
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        if (dark && scn.AwaitingLSForceLossPayment())
            scn.LSPayForceLossFromReserveDeck();
        else if (!dark && scn.AwaitingDSForceLossPayment())
            scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DrawTheirFireMakesInitiatingPlayerRetrieveOneForceAndDefenderLoseOneForce() {
        for (boolean dark : new boolean[]{true, false}) {
            var scn = Battle(dark, 5);
            assertEquals(dark ? 1 : 3, scn.GetDSLostPileCount());
            assertEquals(dark ? 3 : 1, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void DrawTheirFireMakesOpponentUseOneMoreForceToPlayInterruptInBattleYouInitiate() {
        var scn = Battle(false, 4);
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("advisor"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        scn = Battle(false, 3);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("advisor")));
    }

    @Test
    public void DrawTheirFireDoesNotAffectInterruptsInBattleOpponentInitiates() {
        var scn = Battle(true, 3);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("advisor"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }
}
