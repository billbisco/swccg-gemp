package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "1108_16");
                    put("dune", "1_130");
                    put("artoo", "2_14");
                    put("mess", "1_87");
                    put("palace", "6_81");
                    put("crawler", "1_150");
                    put("outside", "7_131");
                }},
                new HashMap<>() {{
                    put("jabba", "6_109");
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
    public void SeeThreepioStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("threepio").getBlueprint();
        assertEquals("See-Threepio", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.C3PO);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PREMIUM);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void threepioAndArtooAtAudienceChamber(VirtualTableScenario scn, boolean withArtoo) {
        var palace = scn.GetLSCard("palace");
        scn.StartGame();
        scn.MoveLocationToTable(palace);
        scn.MoveCardsToLocation(palace, scn.GetLSCard("threepio"));
        scn.MoveCardsToLocation(withArtoo ? palace : scn.GetLSStartingLocation(), scn.GetLSCard("artoo"));
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(1, 3));
    }

    @Test
    public void SeeThreepioPlacesYourHandInUsedPileToDrawAsManyCardsOncePerTurn() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        threepioAndArtooAtAudienceChamber(scn, true);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        int hand = scn.GetLSHandCount();
        var top = scn.GetTopOfLSReserveDeck();
        scn.LSUseCardAction(threepio, "Place hand in Used Pile");
        scn.PassAllResponses();
        while (scn.LSDecisionAvailable("Choose card to put on Used Pile")) {
            scn.LSChooseCard((PhysicalCardImpl) scn.GetLSHand().getFirst());
            scn.PassAllResponses();
        }
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
        assertInHand(top);
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSFiller(1)));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSFiller(3)));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(threepio, "Place hand"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(threepio, "Place hand"));
    }

    @Test
    public void SeeThreepioNeedsArtooWithHim() {
        var scn = GetScenario();
        threepioAndArtooAtAudienceChamber(scn, false);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Place hand"));
    }

    @Test
    public void SeeThreepioNeedsAJabbasPalaceSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"), scn.GetLSCard("artoo"));
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Place hand"));
    }

    @Test
    public void SeeThreepioCannotRedrawWhileJabbaIsOnTable() {
        var scn = GetScenario();
        threepioAndArtooAtAudienceChamber(scn, true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Place hand"));
    }

    @Test
    public void SeeThreepioIsWithArtooWhoIsInsideAnEnclosedVehicle() {
        var scn = GetScenario();
        var outside = scn.GetLSCard("outside");
        var crawler = scn.GetLSCard("crawler");
        scn.StartGame();
        scn.MoveLocationToTable(outside);
        scn.MoveCardsToLocation(outside, scn.GetLSCard("threepio"), crawler);
        scn.BoardAsPassenger(crawler, scn.GetLSCard("artoo"));
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Place hand"));
    }

    /** How Did We Get Into This Mess? costs 1 Force of its own: See-Threepio is at the Dune Sea. */
    private int forceUsedForMess(VirtualTableScenario scn, boolean jabba) {
        var mess = scn.GetLSCard("mess");
        var dune = scn.GetLSCard("dune");
        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, scn.GetLSCard("threepio"));
        if (jabba) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        }
        scn.MoveCardsToLSHand(mess, scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.DrainLSForcePileTo(4);
        scn.LSPlayCard(mess);
        scn.LSChooseCard(scn.GetLSCard("threepio"));
        scn.PassAllResponses();
        while (scn.LSDecisionAvailable("Choose card to put on Used Pile")) {
            scn.LSChooseCard((PhysicalCardImpl) scn.GetLSHand().getFirst());
            scn.PassAllResponses();
        }
        scn.PassAllResponses();
        return 4 - scn.GetLSForcePileCount();
    }

    @Test
    public void SeeThreepioYouMustFirstUseThreeForceToPlayHowDidWeGetIntoThisMess() {
        var scn = GetScenario();
        assertEquals(4, forceUsedForMess(scn, false));
    }

    @Test
    public void SeeThreepioDoesNotChargeForItWhileJabbaIsOnTable() {
        var scn = GetScenario();
        assertEquals(1, forceUsedForMess(scn, true));
    }
}
