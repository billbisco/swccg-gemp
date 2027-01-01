package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rogue", "222_24");
                    put("objective", "222_27"); // a [Hoth] objective
                    put("dack", "3_4"); // Dack Ralter
                    put("wes", "3_25"); // Wes Janson
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("objective", "222_14"); // The Shield Will Be Down In Moments
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LoneRogueStatsAreCorrect() {
        /**
         * Title: Lone Rogue
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST_OR_STARTING
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Interrupt, Premium, Virtual Set 22
         * Set: Virtual Set 22
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("rogue").getBlueprint();

        assertEquals("Lone Rogue", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean withObjective) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetDSCard("objective"));
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.StartGame();
        if (withObjective) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        else scn.MoveCardsToDSSideOfTable(scn.GetDSCard("objective"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rogue"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("dack"), scn.GetLSCard("wes"), scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void LoneRogueTakesDackOrWesIntoHandWithYourHothObjective() {
        var scn = Start(true);
        scn.LSPlayCard(scn.GetLSCard("rogue"));
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("dack")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("wes")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("wes"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("wes"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("rogue"));
    }

    @Test
    public void LoneRogueMayNotBePlayedWithOnlyOpponentsHothObjective() {
        var scn = Start(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("rogue")));
    }
}
