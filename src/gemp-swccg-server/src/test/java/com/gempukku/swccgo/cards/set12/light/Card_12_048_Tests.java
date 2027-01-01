package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gravest", "12_48");
                    put("yarua", "12_34");
                    put("bendon", "12_32");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void TheGravestOfCircumstancesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("gravest").getBlueprint();

        assertEquals("The Gravest Of Circumstances", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.POLITICAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side draws a battle destiny of 3 with the Effect on table and a senator in hand. */
    private void DrawBattleDestiny(VirtualTableScenario scn, boolean senatorHere) {
        var gravest = scn.GetLSCard("gravest");
        var yarua = scn.GetLSCard("yarua");
        var bendon = scn.GetLSCard("bendon");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, stormtrooper);
        scn.MoveCardsToLSSideOfTable(gravest);
        if (senatorHere) scn.StackCardsOn(gravest, yarua);
        scn.MoveCardsToLSHand(bendon, trooper);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
    }

    @Test
    public void TheGravestOfCircumstancesMayPlaceSenatorFromHandHereToAddThreeToBattleDestinyJustDrawn() {
        var scn = GetScenario();
        var gravest = scn.GetLSCard("gravest");
        var bendon = scn.GetLSCard("bendon");
        //test1: the senator is placed here
        //test2: 3 + 3
        DrawBattleDestiny(scn, false);
        assertTrue(Offered(scn, VirtualTableScenario.LS, gravest));
        scn.LSUseCardAction(gravest, "Add 3 to battle destiny");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(gravest, bendon)); //test1
        assertEquals(3 + 3, scn.GetLSTotalDestiny()); //test2
    }

    @Test
    public void TheGravestOfCircumstancesCannotAddToBattleDestinyWithSenatorAlreadyHere() {
        var scn = GetScenario();
        var gravest = scn.GetLSCard("gravest");

        DrawBattleDestiny(scn, true);
        assertFalse(Offered(scn, VirtualTableScenario.LS, gravest));
    }

    /** The Effect is on table with the senator here; it is used in Light Side's turn to place Luke in the Used Pile. */
    private void PlaceCard(VirtualTableScenario scn) {
        var gravest = scn.GetLSCard("gravest");
        var yarua = scn.GetLSCard("yarua");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(gravest);
        scn.StackCardsOn(gravest, yarua);
        scn.MoveCardsToLSHand(luke);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(gravest, "Place card from hand in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, luke);
    }

    @Test
    public void TheGravestOfCircumstancesTaxationAgendaHereLetsYouPlaceCardInUsedPileAndOpponentUsesOneForce() {
        var scn = GetScenario();
        var gravest = scn.GetLSCard("gravest");
        //test1: 1 Force used
        //test2: once per turn
        PlaceCard(scn);
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        scn.DSChoose("Use 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        assertEquals(lost, scn.GetDSLostPileCount());
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(gravest)); //test2
    }

    @Test
    public void TheGravestOfCircumstancesTaxationAgendaHereLetsYouPlaceCardInUsedPileAndOpponentLosesOneForce() {
        var scn = GetScenario();
        PlaceCard(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSChoose("Dark Side Player loses 1 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void TheGravestOfCircumstancesNeedsTaxationAgendaHereToPlaceCardInUsedPile() {
        var scn = GetScenario();
        var gravest = scn.GetLSCard("gravest");
        var yarua = scn.GetLSCard("yarua");
        var bendon = scn.GetLSCard("bendon");
        var luke = scn.GetLSCard("luke");
        //test1: agendas justice and peace
        //test2: justice and taxation, but in the opponent's turn
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(gravest);
        scn.StackCardsOn(gravest, bendon);
        scn.MoveCardsToLSHand(luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(gravest)); //test1
        scn.StackCardsOn(gravest, yarua);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(gravest)); //test2
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
