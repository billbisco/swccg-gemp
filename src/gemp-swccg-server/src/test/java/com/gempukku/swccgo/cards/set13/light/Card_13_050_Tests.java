package com.gempukku.swccgo.cards.set13.light;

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

public class Card_13_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "13_50");
                    put("trooperSabacc", "7_109");
                    put("citySabacc", "5_39");
                    put("han", "1_11");
                    put("spare", "1_19");
                }},
                new HashMap<>() {{
                    put("danger", "4_136");
                    put("trooperSabacc", "7_267");
                    put("citySabacc", "5_134");
                    put("tonnika", "1_195");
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
    public void YourShipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ship").getBlueprint();

        assertEquals("Your Ship?", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario shieldOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ship"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSFiller(1), scn.GetDSFiller(1));
        return scn;
    }

    /** Plays a hand of sabacc to its end; neither player draws extra cards. */
    private void finishSabacc(VirtualTableScenario scn, String player, String opponent) {
        scn.PassAllResponses();
        scn.PlayerChooseNo(opponent);
        scn.PlayerChooseNo(player);
        scn.PassAllResponses();
        scn.ExpectDecision(opponent, "Choose card to place in Used Pile");
        scn.PlayerDecided(opponent, scn.GetADParamAsList(opponent, "cardId").getFirst());
        scn.PassAllResponses();
        scn.ExpectDecision(player, "Choose card to place in Used Pile");
        scn.PlayerDecided(player, scn.GetADParamAsList(player, "cardId").getFirst());
        scn.PassAllResponses();
        scn.ExpectDecision(opponent, "Choose Deploy action");
    }

    private void lightPlaysTrooperSabacc(VirtualTableScenario scn) {
        scn.LSPlayCard(scn.GetLSCard("trooperSabacc"));
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.DSPass();
    }

    private void darkPlaysTrooperSabacc(VirtualTableScenario scn) {
        scn.DSPlayCard(scn.GetDSCard("trooperSabacc"));
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.LSPass();
    }

    @Test
    public void YourShipCancelsADangerousTimeWhenItIsPlayed() {
        var scn = shieldOnTable();
        var danger = scn.GetDSCard("danger");
        scn.MoveCardsToDSHand(danger);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayUsedInterrupt(danger);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertInZone(Zone.TOP_OF_LOST_PILE, danger);
    }

    @Test
    public void YourShipLetsEachPlayerPlayOnlyOneSabaccCardEachTurn() {
        var scn = shieldOnTable();
        var first = scn.GetLSCard("trooperSabacc");
        var second = scn.GetLSCard("citySabacc");
        var opponents = scn.GetDSCard("citySabacc");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tonnika"));
        scn.MoveCardsToLSHand(first, second);
        scn.MoveCardsToDSHand(opponents);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(second));
        lightPlaysTrooperSabacc(scn);
        finishSabacc(scn, scn.LS, scn.DS);

        //your card played does not count against opponent
        assertTrue(scn.DSCardPlayAvailable(opponents));
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(second));

        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(second));
    }

    @Test
    public void YourShipStopsOpponentPlayingASecondSabaccCardInTheSameTurn() {
        var scn = shieldOnTable();
        var first = scn.GetDSCard("trooperSabacc");
        var second = scn.GetDSCard("citySabacc");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tonnika"));
        scn.MoveCardsToDSHand(first, second);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(second));
        darkPlaysTrooperSabacc(scn);
        finishSabacc(scn, scn.DS, scn.LS);
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(second));
    }

    @Test
    public void YourShipMayCancelOpponentsSabaccCardByLosingOneForceFromHand() {
        var scn = shieldOnTable();
        var ship = scn.GetLSCard("ship");
        var sabacc = scn.GetDSCard("trooperSabacc");
        var spare = scn.GetLSCard("spare");
        var spare2 = scn.GetLSCard("trooperSabacc");
        scn.MoveCardsToDSHand(sabacc);
        scn.MoveCardsToLSHand(spare, spare2);
        scn.SkipToPhase(Phase.DEPLOY);
        darkPlaysTrooperSabacc(scn);
        scn.LSExpectDecision("Trooper Sabacc");
        scn.LSUseCardAction(ship);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(spare, spare2));
        scn.LSChooseCard(spare);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, spare, sabacc);
        assertInHand(spare2);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void YourShipCancelationOfSabaccIsOptional() {
        var scn = shieldOnTable();
        var sabacc = scn.GetDSCard("trooperSabacc");
        scn.MoveCardsToDSHand(sabacc);
        scn.MoveCardsToLSHand(scn.GetLSCard("spare"));
        scn.SkipToPhase(Phase.DEPLOY);
        darkPlaysTrooperSabacc(scn);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("ship")));
        finishSabacc(scn, scn.DS, scn.LS);
        assertInHand(scn.GetLSCard("spare"));
        assertInZone(Zone.TOP_OF_USED_PILE, sabacc);
    }

    @Test
    public void YourShipMayNotCancelSabaccWithoutACardInHand() {
        var scn = shieldOnTable();
        scn.MoveCardsToDSHand(scn.GetDSCard("trooperSabacc"));
        scn.SkipToPhase(Phase.DEPLOY);
        darkPlaysTrooperSabacc(scn);
        scn.LSExpectDecision("Trooper Sabacc");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("ship")));
    }

    @Test
    public void YourShipMayNotCancelYourOwnSabaccCard() {
        var scn = shieldOnTable();
        scn.MoveCardsToLSHand(scn.GetLSCard("trooperSabacc"), scn.GetLSCard("spare"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        lightPlaysTrooperSabacc(scn);
        scn.DSPass();
        scn.LSExpectDecision("Trooper Sabacc");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("ship")));
    }
}
