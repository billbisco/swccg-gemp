package com.gempukku.swccgo.cards.set1.dark;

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

/** A Disturbance In The Force */
public class Card_1_208_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "1_208");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ADisturbanceInTheForceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("A Disturbance In The Force", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ADisturbanceInTheForceInsertedCardIsLostWhenItReachesTopAndOpponentMayActivateNoMoreForceThatTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("card").isInserted());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("luke"), scn.GetDSCard("card"), scn.GetLSFiller(1));
        scn.GetDSCard("card").setInserted(true);
        scn.SkipToLSTurn();
        scn.LSChooseAction("Activate Force");
        scn.LSDecided(1);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
        assertEquals(1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSActionAvailable("Activate Force"));
    }

    @Test
    public void ADisturbanceInTheForceMayBeInsertedOnlyDuringYourDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
