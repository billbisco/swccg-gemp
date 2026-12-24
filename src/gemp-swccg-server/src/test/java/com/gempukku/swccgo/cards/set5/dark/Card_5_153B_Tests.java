package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_153B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("access", "1_108");
                    put("r2", "2_14");
                    put("site", "1_132");
                    put("karrde", "10_24");
                    put("grim", "2_49");
                }},
                new HashMap<>() {{
                    put("shocking", "5_153");
                    put("q2", "2_99");
                }},
                10,
                10,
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
    public void ShockingRevelationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shocking").getBlueprint();
        assertEquals("Shocking Revelation", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void ShockingRevelationDisablesScompLinksAtTheTargetedLocationForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only a location with a Scomp link may be targeted
        //test2: opponent's droid there cannot use the Scomp link this turn
        //test3: next turn the Scomp link works again

        var shocking = scn.GetDSCard("shocking");
        var access = scn.GetLSCard("access");
        var r2 = scn.GetLSCard("r2");
        var site = scn.GetLSCard("site");

        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToDSHand(shocking);
        scn.MoveCardsToLSHand(access);
        scn.MoveCardsToLocation(site, r2);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(access));
        scn.LSPass();
        scn.DSPlayCard(shocking);
        assertTrue(scn.DSHasCardChoiceAvailable(site));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSStartingLocation())); //test1
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, shocking);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(access)); //test2

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(access)); //test3
    }

    @Test
    public void ShockingRevelationMakesOpponentLoseFourForceAndTheCardAllowingTheLook() {
        var scn = GetScenario();
        //test1: opponent still looks at the hand
        //test2: opponent loses 4 Force and the card allowing it

        var shocking = scn.GetDSCard("shocking");
        var karrde = scn.GetLSCard("karrde");

        scn.StartGame();
        scn.MoveCardsToDSHand(shocking);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), karrde);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(karrde);
        scn.DSExpectDecision("Peek at a random card in opponent's hand");
        scn.DSPlayCard(shocking);
        scn.PassAllResponses();
        scn.LSExpectDecision("Random cards from opponent's hand"); //test1
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, karrde); //test2
        assertEquals(5, scn.GetLSLostPileCount()); //test2: 4 Force and Karrde
        assertInZone(Zone.TOP_OF_USED_PILE, shocking);
    }

    @Test
    public void ShockingRevelationMayNotBePlayedAgainstGrimtaash() {
        var scn = GetScenario();

        var shocking = scn.GetDSCard("shocking");
        var grim = scn.GetLSCard("grim");

        scn.StartGame();
        scn.MoveCardsToDSHand(shocking);
        scn.MoveCardsToLSHand(grim);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayLostInterrupt(grim);
        scn.DSExpectDecision("Use 4 Force - Optional responses");
        assertFalse(scn.DSCardPlayAvailable(shocking));
        // Dark Side gets no chance to play it before the hand is shown
        scn.PassAllResponsesUntil("Opponent's hand");
        assertInHand(shocking);
    }
}
