package com.gempukku.swccgo.cards.set1112.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1112_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "1112_16");
                    put("chamber", "12_76");
                    put("naboo", "12_83");
                    put("credits", "12_42");
                    put("episode", "12_68");
                    put("control", "12_57");
                    put("oldInterrupt", "1_109");
                    put("token", "1_17");
                    put("luke", "1_19");
                    put("lukeSaber", "9_90");
                    put("quigonSaber", "11_49");
                }},
                new HashMap<>() {{
                    put("search", "8_131");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("vaderSaber", "1_324");
                    put("disarmed", "1_214");
                    put("beaten", "5_163");
                }},
                25, 25,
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
    public void MasterQuiGonStatsAndEpisodeIDeployDiscountAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("quigon");
        var blueprint = card.getBlueprint();
        var chamber = scn.GetLSCard("chamber");
        var site = scn.GetLSStartingLocation();

        assertEquals("Master Qui-Gon", blueprint.getTitle());
        assertTrue(blueprint.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(Side.LIGHT, blueprint.getSide());
        assertEquals(1, blueprint.getDestiny(), scn.epsilon);
        assertEquals(7, blueprint.getDeployCost(), scn.epsilon);
        assertEquals(6, blueprint.getPower(), scn.epsilon);
        assertEquals(7, blueprint.getAbility(), scn.epsilon);
        assertEquals(7, blueprint.getForfeit(), scn.epsilon);
        assertTrue(blueprint.hasPersona(Persona.QUIGON));
        scn.BlueprintCardTypeCheck(blueprint, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(blueprint, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.JEDI_MASTER);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, blueprint.getExpansionSet());
        assertEquals(Rarity.V, blueprint.getRarity());

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        float episode = scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), card, card, chamber, false, null, false, 0, null, false);
        float other = scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), card, card, site, false, null, false, 0, null, false);
        assertEquals(6, episode, scn.epsilon);
        assertEquals(7, other, scn.epsilon);
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private void DeployForCost(boolean episodeI, int cost) {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var naboo = scn.GetLSCard("naboo");
        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToHand(quigon);
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        var site = episodeI ? naboo : scn.GetLSStartingLocation();
        scn.LSDeployCard(quigon);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, quigon);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void MasterQuiGonDeploysForSixToEpisodeILocation() {
        DeployForCost(true, 6);
    }

    @Test
    public void MasterQuiGonDeploysForSevenElsewhere() {
        DeployForCost(false, 7);
    }

    private VirtualTableScenario LostForceToEffect(boolean creditsOnTable) {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var search = scn.GetDSCard("search");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("quigon"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSSideOfTable(search);
        if (creditsOnTable)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        scn.MoveCardsToHand(scn.GetLSCard("token"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DRAW);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("oldInterrupt"), scn.GetLSCard("control"), scn.GetLSCard("episode"));
        scn.PrepareLSDestiny(2);
        scn.DSUseCardAction(search, "lose 1 Force");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("quigon")));
        return scn;
    }

    @Test
    public void MasterQuiGonMayTakeEpisodeIInterruptExceptControlAfterLosingForceToOpponentsEffect() {
        var scn = LostForceToEffect(true);
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("episode"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("episode"));
        assertInHand(scn.GetLSCard("token"));
    }

    @Test
    public void MasterQuiGonMayPlaceCardFromHandUnderCreditsInstead() {
        var scn = LostForceToEffect(true);
        var token = scn.GetLSCard("token");
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Stack a card");
        scn.LSChooseCard(token);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("credits"), token));
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("episode"));
    }

    @Test
    public void MasterQuiGonMayDoOnlyOneOfTheTwoForOneLoss() {
        var scn = LostForceToEffect(true);
        scn.LSUseCardAction(scn.GetLSCard("quigon"), "Stack a card");
        scn.LSChooseCard(scn.GetLSCard("token"));
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("quigon")));
    }

    @Test
    public void MasterQuiGonOnlyOffersTheSearchWithoutCreditsWillDoFine() {
        var scn = LostForceToEffect(false);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("quigon"), "Take card into hand"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("quigon"), "Stack a card"));
    }

    @Test
    public void MasterQuiGonOffersNothingAfterForceDrainLoss() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("quigon"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("quigon")));
    }

    private VirtualTableScenario Armed() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("quigon"), scn.GetLSCard("quigonSaber"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lukeSaber"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vaderSaber"));
        scn.MoveCardsToHand(scn.GetDSCard("disarmed"), scn.GetDSCard("beaten"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void MasterQuiGonIsImmuneToDisarmed() {
        var scn = Armed();
        scn.DSDeployCard(scn.GetDSCard("disarmed"));
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("quigon")));
    }

    @Test
    public void MasterQuiGonIsImmuneToYouAreBeaten() {
        var scn = Armed();
        scn.DSPlayCard(scn.GetDSCard("beaten"), "Prevent character from moving or battling");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("quigon")));
    }

    @Test
    public void MasterQuiGonIsImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("quigon"), scn.GetLSCard("luke"));
        var querying = scn.game().getModifiersQuerying();
        assertEquals(Float.MAX_VALUE, querying.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("quigon")), scn.epsilon);

    }
}
