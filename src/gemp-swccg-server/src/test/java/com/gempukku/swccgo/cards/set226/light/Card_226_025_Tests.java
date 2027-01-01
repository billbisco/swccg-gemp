package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("peli", "226_25");
                    put("graveyard", "204_30"); // Jakku: Starship Graveyard
                    put("niima", "204_27"); // Jakku: Niima Outpost Shipyard
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("artoo", "1_24");
                    put("threepio", "1_5");
                    put("xwing", "1_146");
                    put("jawa", "1_12");
                    put("grogu", "216_29");
                    put("han", "1_11");
                    put("lost1", "1_72");
                    put("lost2", "1_74");
                }},
                new HashMap<>() {{
                    put("bay", "1_285"); // Death Star: Docking Bay 327
                    put("lostArtoo", "1_218"); // I've Lost Artoo!
                    put("lateral", "1_222"); // Lateral Damage
                    put("bolt1", "1_205"); // Restraining Bolt
                    put("bolt2", "1_205");
                    put("plains", "3_148"); // Hoth: Ice Plains (no Light Side Force icon)
                    put("yavin4", "1_296");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PeliMottoStatsAreCorrect() {
        /**
         * Title: Peli Motto
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 1
         * Ability: 3
         * Forfeit: 4
         * Icons: Alien, Virtual Set 26
         * Keywords: Female, Scavenger
         * Set: Virtual Set 26
         * Lore: Female mechanic and scavenger.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("peli").getBlueprint();

        assertEquals("Peli Motto", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Female mechanic and scavenger.", card.getLore());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SCAVENGER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("graveyard"));
        scn.MoveLocationToTable(scn.GetLSCard("niima"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        return scn;
    }

    @Test
    public void PeliMottoPowerIsPlusThreeAtGraveyardTatooineSiteOrDockingBay() {
        var scn = Start();
        var peli = scn.GetLSCard("peli");
        for (var site : new PhysicalCardImpl[]{scn.GetLSCard("graveyard"), scn.GetLSCard("dunes"), scn.GetDSCard("bay")}) {
            scn.MoveCardsToLocation(site, peli);
            assertEquals(4, scn.GetPower(peli));
        }
        for (var site : new PhysicalCardImpl[]{scn.GetLSCard("niima"), scn.GetLSStartingLocation()}) {
            scn.MoveCardsToLocation(site, peli);
            assertEquals(1, scn.GetPower(peli));
        }
    }

    private VirtualTableScenario WithCancelTargets(PhysicalCardImpl site, VirtualTableScenario scn) {
        scn.SkipToLSTurn();
        scn.MoveCardsToLocation(site, scn.GetLSCard("peli"), scn.GetLSCard("artoo"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("threepio"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetDSCard("lostArtoo"));
        scn.AttachCardsTo(scn.GetLSCard("artoo"), scn.GetDSCard("bolt1"));
        scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetDSCard("bolt2"));
        scn.LSActivateMaxForceAndPass();
        for (int i = 0; i < 10 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void PeliMottoCancelsIveLostArtooAndRestrainingBoltHere() {
        //test1: cancels I've Lost Artoo! anywhere; test2: Restraining Bolt at her site, not the one elsewhere
        var scn = Start();
        WithCancelTargets(scn.GetLSCard("graveyard"), scn);
        scn.LSUseCardAction(scn.GetLSCard("peli"), "Cancel I've Lost Artoo!");
        scn.LSChooseCard(scn.GetDSCard("lostArtoo"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("lostArtoo")); //test1
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("peli"), "Cancel Restraining Bolt");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("bolt2")));
        scn.LSChooseCard(scn.GetDSCard("bolt1"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("bolt1")); //test2
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("threepio"), scn.GetDSCard("bolt2")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("peli"), "Cancel"));
    }

    @Test
    public void PeliMottoDoesNotCancelAtOtherSites() {
        var scn = Start();
        WithCancelTargets(scn.GetLSCard("niima"), scn);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("peli"), "Cancel"));
    }

    private VirtualTableScenario OpponentDeploysLateralDamage(boolean atSpecificSite) {
        var scn = Start();
        scn.MoveCardsToLocation(atSpecificSite ? scn.GetLSCard("dunes") : scn.GetLSCard("niima"), scn.GetLSCard("peli"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lateral"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("lateral"));
        scn.DSChooseCard(scn.GetDSCard("yavin4"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        return scn;
    }

    @Test
    public void PeliMottoMayCancelLateralDamageAsItIsPlayed() {
        var scn = OpponentDeploysLateralDamage(true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("peli"), "Cancel");
        scn.LSUseCardAction(scn.GetLSCard("peli"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("lateral"));
    }

    @Test
    public void PeliMottoMayDeclineAndCancelIveLostArtooLater() {
        //test1: offered as it is played, and declined; test2: cancels it from the table
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("peli"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lostArtoo"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(5);
        scn.DSDeployCard(scn.GetDSCard("lostArtoo"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("peli"), "Cancel"); //test1
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("xwing"), scn.GetDSCard("lostArtoo")));
        scn.LSUseCardAction(scn.GetLSCard("peli"), "Cancel I've Lost Artoo!");
        scn.LSChooseCard(scn.GetDSCard("lostArtoo"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("lostArtoo")); //test2
    }

    @Test
    public void PeliMottoDoesNotCancelLateralDamageFromAnotherSite() {
        var scn = OpponentDeploysLateralDamage(false);
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("peli"), "Cancel"));
        scn.PassAllResponses();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("peli"), "Cancel"));
    }

    private boolean RetrievesWith(PhysicalCardImpl site, VirtualTableScenario scn, String companion) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("peli"), scn.GetLSCard(companion));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        if (!scn.LSCardActionAvailable(scn.GetLSCard("peli"), "Retrieve 1 Force")) {
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("peli"), "Retrieve 1 Force"));
            return false;
        }
        scn.LSUseCardAction(scn.GetLSCard("peli"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("peli"), "Retrieve 1 Force"));
        return true;
    }

    @Test
    public void PeliMottoRetrievesAtBattlegroundWithGroguJawaOrLandedStarfighter() {
        for (String companion : new String[]{"grogu", "jawa", "xwing"}) {
            var scn = Start();
            assertTrue(RetrievesWith(scn.GetLSCard("niima"), scn, companion));
        }
        var scn = Start();
        assertFalse(RetrievesWith(scn.GetLSCard("niima"), scn, "han"));
        scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        assertFalse(RetrievesWith(scn.GetDSCard("plains"), scn, "jawa"));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
