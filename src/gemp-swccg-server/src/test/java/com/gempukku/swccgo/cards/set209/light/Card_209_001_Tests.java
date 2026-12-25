package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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

/** Admiral Raddus */
public class Card_209_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_1"); // Admiral Raddus
                    put("rogue", "206_7"); // Rogue One
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AdmiralRaddusStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Admiral Raddus", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_9);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
        assertEquals(Species.MON_CALAMARI, card.getSpecies());
    }

    @Test
    public void AdmiralRaddusAddsOneToPowerOfYourCapitalStarshipsHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(lsSite, corvette, xwing);
        int power = scn.GetPower(corvette);
        int xwingPower = scn.GetPower(xwing);
        scn.BoardAsPassenger(corvette, card);
        assertEquals(power + 1, scn.GetPower(corvette));
        assertEquals(xwingPower, scn.GetPower(xwing));
    }

    @Test
    public void AdmiralRaddusTakesRogueOneOrNonUniqueCorvetteIntoHandOncePerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var rogue = scn.GetLSCard("rogue");
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var falcon = scn.GetLSCard("falcon");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(rogue, corvette, xwing, falcon);
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(rogue, corvette));
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(rogue);
        scn.PassAllResponses();
        assertInHand(rogue);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }
}
