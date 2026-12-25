package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** I've Got A Really Good Feeling About This */
public class Card_213_053_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_53"); // I've Got A Really Good Feeling About This
                    put("han", "213_37"); // Han... Solo
                    put("oldhan", "1_11"); // Han Solo
                    put("chewie", "2_3"); // Chewbacca
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("warroom", "1_287"); // Death Star: War Room
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IveGotAReallyGoodFeelingAboutThisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I've Got A Really Good Feeling About This", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Two smugglers, one of them the given Han, are on table; Dark Side has more Force icons and one card more in hand than Light Side. */
    private VirtualTableScenario GetToTable(String han, boolean secondSmuggler) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(han), secondSmuggler ? scn.GetLSCard("chewie") : scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void IveGotAReallyGoodFeelingAboutThisDrawsOneCardOrTwoWithSet13Han() {
        for (String han : new String[]{"oldhan", "han"}) {
            var scn = GetToTable(han, true);
            int reserve = scn.GetLSReserveDeckCount();
            int hand = scn.GetLSHandCount();
            scn.LSPlayCard(scn.GetLSCard("card"), "Draw");
            scn.PassAllResponses();
            int drawn = han.equals("han") ? 2 : 1;
            assertEquals(reserve - drawn, scn.GetLSReserveDeckCount());
            assertEquals(hand - 1 + drawn, scn.GetLSHandCount());
            assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
        }
    }

    @Test
    public void IveGotAReallyGoodFeelingAboutThisActivatesOneForceOrTwoWithSet13Han() {
        for (String han : new String[]{"oldhan", "han"}) {
            var scn = GetToTable(han, true);
            int force = scn.GetLSForcePileCount();
            scn.LSPlayCard(scn.GetLSCard("card"), "Activate");
            scn.PassAllResponses();
            assertEquals(force + (han.equals("han") ? 2 : 1), scn.GetLSForcePileCount());
        }
    }

    @Test
    public void IveGotAReallyGoodFeelingAboutThisRecirculates() {
        var scn = GetToTable("oldhan", true);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(3), scn.GetLSFiller(4));
        scn.LSPlayCard(scn.GetLSCard("card"), "Recirculate");
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, scn.GetLSFiller(3), scn.GetLSFiller(4));
    }

    @Test
    public void IveGotAReallyGoodFeelingAboutThisMayNotBePlayedWithOnlyOneSmugglerOrDrawIfOpponentHasFewerCardsInHand() {
        var scn = GetToTable("oldhan", false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("oldhan"), scn.GetLSCard("chewie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Draw"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Recirculate"));
    }
}
