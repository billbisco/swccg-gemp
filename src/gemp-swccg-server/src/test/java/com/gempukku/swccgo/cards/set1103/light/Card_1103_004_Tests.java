package com.gempukku.swccgo.cards.set1103.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1103_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "1103_4");
                    put("falcon", "1_143");
                    put("tatooine", "1_127");
                    put("hindsight", "5_26");
                    put("luke", "1_19");
                    put("fillerA", "1_52");
                    put("atst", "1109_2");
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
    public void ChewbaccaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chewie").getBlueprint();

        assertEquals("Chewbacca", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.A_NEW_HOPE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ChewbaccaAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var falcon = scn.GetLSCard("falcon");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, falcon);
        scn.BoardAsPilot(falcon, chewie);
        assertEquals(5, scn.GetPower(falcon));
    }

    @Test
    public void ChewbaccaTakesACardWithWookieeInGameTextIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var hindsight = scn.GetLSCard("hindsight");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, chewie);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(hindsight);
        scn.EnsureLSForcePile(2);
        assertTrue(scn.LSCardActionAvailable(chewie, "Take a card into hand from Reserve Deck"));
        scn.LSUseCardAction(chewie, "Take a card into hand from Reserve Deck");
        scn.PassCardAndForceUseResponses();
        scn.LSChooseCard(hindsight);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, hindsight.getZone());
    }

    @Test
    public void ChewbaccaTakesOnlyCardWithChewieOrWookieeInGameTextOncePerTurnForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        var chewie = scn.GetLSCard("chewie");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), chewie);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("luke"), scn.GetLSCard("fillerA"), scn.GetLSCard("atst"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(chewie, "Take a card into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("atst")));
        scn.LSChooseCard(scn.GetLSCard("atst"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("atst"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(chewie));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(chewie));
    }
}
