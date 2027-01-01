package com.gempukku.swccgo.cards.set12.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ascertaining The Truth */
public class Card_12_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_40"); // Ascertaining The Truth
                    put("palpatine", "12_29"); // Senator Palpatine
                    put("yarua", "12_34"); // Yarua
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AscertainingTheTruthStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ascertaining The Truth", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.POLITICAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AscertainingTheTruthDeploysOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
    }

    /** Dark Side has drawn a battle destiny of 5; Light Side holds two senators. */
    private VirtualTableScenario GetDrawn(boolean senatorHere) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        if (senatorHere) scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("palpatine"));
        else scn.MoveCardsToLSHand(scn.GetLSCard("palpatine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("yarua"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("motti"), scn.GetDSCard("stormtrooper"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.DSChooseYes();
        return scn;
    }

    @Test
    public void AscertainingTheTruthPlacesSenatorFromHandToSubtractThreeFromBattleDestiny() {
        var scn = GetDrawn(false);
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSUseCardAction(scn.GetLSCard("card"), "Subtract 3 from battle destiny");
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("palpatine"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("palpatine")));
        assertEquals(2, scn.GetDSTotalDestiny());
    }

    @Test
    public void AscertainingTheTruthLeavesBattleDestinyAloneWhenDeclined() {
        var scn = GetDrawn(false);
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("palpatine"));
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void AscertainingTheTruthMayNotPlaceSecondSenator() {
        var scn = GetDrawn(true);
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("yarua"));
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void AscertainingTheTruthPeeksAtTopTwoCardsOfOpponentsReserveDeckWithOrderAgendaHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("palpatine"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("motti"), scn.GetDSCard("stormtrooper"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Peek at top 2 cards of Reserve Deck");
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose next card to put on");
        scn.LSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("motti"), scn.GetTopOfDSReserveDeck());
    }

    @Test
    public void AscertainingTheTruthMayNotPeekWithoutOrderAgenda() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("yarua"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
