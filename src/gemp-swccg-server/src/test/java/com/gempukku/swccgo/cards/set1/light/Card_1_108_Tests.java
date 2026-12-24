package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_108_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("access", "1_108");
                    put("artoo", "2_14");
                    put("threepio", "1_5");
                    put("farm", "1_132");
                    put("demotion", "1_47");
                }},
                new HashMap<>() {{
                    put("boring", "1_235");
                    put("corridor", "1_286");
                    put("tarkin", "1_179");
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
    public void ScompLinkAccessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("access").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        private java.util.List<Integer> Order(java.util.List<PhysicalCard> pile) {
            return pile.stream().map(PhysicalCard::getPermanentCardId).toList();
        }

    @Test
    public void ScompLinkAccessGlancesAtAndShufflesAnyReserveDeckWithRUnitDroidAtScompLink() {
        var scn = GetScenario();
        //test1: either player's Reserve Deck may be chosen
        //test2: you see the whole deck
        //test3: it is shuffled, the other Reserve Deck is not
        var access = scn.GetLSCard("access");
        var artoo = scn.GetLSCard("artoo");
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, artoo);
        scn.MoveCardsToLSHand(access);
        scn.SkipToLSTurn(Phase.CONTROL);
        var before = Order(scn.gameState().getReserveDeck(scn.DS));
        var own = Order(scn.gameState().getReserveDeck(scn.LS));

        scn.LSPlayCard(access, "Look at Reserve Deck");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetTopOfLSReserveDeck(), scn.GetTopOfDSReserveDeck())); //test1
        scn.LSChooseCard(scn.GetTopOfDSReserveDeck());
        scn.PassAllResponses();
        assertEquals(before.size(), scn.LSGetCardChoiceCount()); //test2
        assertFalse(scn.DSAnyDecisionsAvailable());
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();

        var after = Order(scn.gameState().getReserveDeck(scn.DS)); //test3
        assertNotEquals(before, after);
        assertEquals(new java.util.HashSet<>(before), new java.util.HashSet<>(after));
        assertEquals(own, Order(scn.gameState().getReserveDeck(scn.LS)));
        assertInZone(Zone.USED_PILE, access);
    }

    @Test
    public void ScompLinkAccessRequiresAnRUnitDroidAtAScompLink() {
        var scn = GetScenario();
        //test1: a protocol droid at a Scomp link is not enough
        //test2: neither is an 'R' unit droid at a site without a Scomp link
        var access = scn.GetLSCard("access");
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, threepio);
        scn.MoveCardsToLSHand(access);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(access)); //test1

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), artoo);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(access)); //test2
    }

    @Test
    public void ScompLinkAccessCancelsBoringConversationAnywayWithDroidAtDeathStarScompLink() {
        var scn = GetScenario();
        var access = scn.GetLSCard("access");
        var artoo = scn.GetLSCard("artoo");
        var demotion = scn.GetLSCard("demotion");
        var boring = scn.GetDSCard("boring");
        var corridor = scn.GetDSCard("corridor");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, artoo);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin);
        scn.AttachCardsTo(tarkin, demotion);
        scn.MoveCardsToLSHand(access);
        scn.MoveCardsToDSHand(boring);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(boring);
        scn.DSChooseCard(demotion);
        scn.LSPlayCard(access, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, boring);
        assertInZone(Zone.USED_PILE, access);
        assertTrue(scn.IsAttachedTo(tarkin, demotion));
    }

    @Test
    public void ScompLinkAccessCannotCancelBoringConversationAnywayFromScompLinkElsewhere() {
        var scn = GetScenario();
        var access = scn.GetLSCard("access");
        var artoo = scn.GetLSCard("artoo");
        var demotion = scn.GetLSCard("demotion");
        var farm = scn.GetLSCard("farm");
        var boring = scn.GetDSCard("boring");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, artoo);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin);
        scn.AttachCardsTo(tarkin, demotion);
        scn.MoveCardsToLSHand(access);
        scn.MoveCardsToDSHand(boring);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(boring);
        scn.DSChooseCard(demotion);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, demotion);
        assertInZone(Zone.HAND, access);
    }
}
