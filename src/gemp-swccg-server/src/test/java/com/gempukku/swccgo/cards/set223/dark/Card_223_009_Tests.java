package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("obiwan", "1_21");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("deal", "223_9");
                    put("bespinSE", "223_8"); // Bespin ([Special Edition])
                    put("bespin", "5_164"); // Bespin
                    put("casino", "7_269"); // Cloud City: Casino
                    put("plaza", "7_270"); // Cloud City: Downtown Plaza
                    put("djas", "1_171"); // Djas Puhr (alien)
                    put("djas2", "1_176"); // Feltipern Trevagg (alien)
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("vader", "1_168");
                    put("card1", "1_312");
                    put("card2", "1_317");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DarkDealStatsAreCorrect() {
        /**
         * Title: Dark Deal
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Cloud City, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: 'Perhaps you think you're being treated unfairly?' 'No.' 'Good. It would be unfortunate if I had to leave a garrison here.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("deal").getBlueprint();

        assertEquals("Dark Deal", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("'Perhaps you think you're being treated unfairly?' 'No.' 'Good. It would be unfortunate if I had to leave a garrison here.'", card.getLore());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{ add(Keyword.DEPLOYS_ON_LOCATION); }});
    }

    private VirtualTableScenario Start(String bespin, boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard(bespin));
        scn.MoveLocationToTable(scn.GetDSCard("casino"));
        scn.MoveLocationToTable(scn.GetDSCard("plaza"));
        if (withEffect) scn.AttachCardsTo(scn.GetDSCard(bespin), scn.GetDSCard("deal"));
        return scn;
    }

    private boolean MayDeploy(String bespin, boolean twoSites, boolean opponentControls) {
        var scn = Start(bespin, false);
        scn.MoveCardsToLocation(scn.GetDSCard("casino"), scn.GetDSCard("st1"));
        if (twoSites) scn.MoveCardsToLocation(scn.GetDSCard("plaza"), scn.GetDSCard("st2"));
        if (opponentControls) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("deal"));
        scn.SkipToPhase(Phase.DEPLOY);
        boolean offered = scn.DSCardPlayAvailable(scn.GetDSCard("deal"));
        if (!offered) return false;
        scn.DSDeployCard(scn.GetDSCard("deal"));
        scn.DSChooseCard(scn.GetDSCard(bespin));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(bespin), scn.GetDSCard("deal")));
        return true;
    }

    @Test
    public void DarkDealDeploysOnSpecialEditionBespinWhileYouControlTwoCloudCitySitesAndOpponentNone() {
        assertTrue(MayDeploy("bespinSE", true, false));
        assertFalse(MayDeploy("bespin", true, false));
        assertFalse(MayDeploy("bespinSE", false, false));
        assertFalse(MayDeploy("bespinSE", true, true));
    }

    private int Drain(PhysicalCardImpl site, VirtualTableScenario scn, String... cards) {
        for (String card : cards) scn.MoveCardsToLocation(site, scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, site);
    }

    @Test
    public void DarkDealAddsOneToYourForceDrainsWithAlienImperialPairAtRelatedSites() {
        //test1: with the pair; test2: two aliens or two Imperials; test3: at a site of another system
        var scn = Start("bespinSE", false);
        int printed = Drain(scn.GetDSCard("casino"), scn, "djas", "st1");
        scn = Start("bespinSE", true);
        assertEquals(printed + 1, Drain(scn.GetDSCard("casino"), scn, "djas", "st1")); //test1
        scn = Start("bespinSE", true);
        assertEquals(printed, Drain(scn.GetDSCard("casino"), scn, "djas", "djas2")); //test2
        scn = Start("bespinSE", true);
        assertEquals(printed, Drain(scn.GetDSCard("casino"), scn, "st1", "st2"));
        scn = Start("bespinSE", false);
        int other = Drain(scn.GetDSStartingLocation(), scn, "djas", "st1");
        scn = Start("bespinSE", true);
        assertEquals(other, Drain(scn.GetDSStartingLocation(), scn, "djas", "st1")); //test3
    }

    private boolean TakeOffered(VirtualTableScenario scn, PhysicalCardImpl site, String... dark) {
        for (String card : dark) scn.MoveCardsToLocation(site, scn.GetDSCard(card));
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("card1"), scn.GetDSCard("card2"));
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("deal"), "Used Pile")) return true;
            Step(scn);
        }
        assertFalse(scn.IsActiveBattle());
        return false;
    }

    @Test
    public void DarkDealTakesAnyCardFromUsedPileAfterPairWinsBattle() {
        //test1: any card; test2: may be declined
        var scn = Start("bespinSE", true);
        assertTrue(TakeOffered(scn, scn.GetDSCard("casino"), "vader", "djas"));
        scn.DSUseCardAction(scn.GetDSCard("deal"), "Used Pile");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("card1"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("card2")));
        scn.DSChooseCard(scn.GetDSCard("card1"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("card1"));
        scn = Start("bespinSE", true);
        assertTrue(TakeOffered(scn, scn.GetDSCard("casino"), "vader", "djas"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card1")); //test2
    }

    @Test
    public void DarkDealTakesNoCardWithoutPairOrRelatedSite() {
        var scn = Start("bespinSE", true);
        assertFalse(TakeOffered(scn, scn.GetDSCard("casino"), "vader", "st1"));
        scn = Start("bespinSE", true);
        assertFalse(TakeOffered(scn, scn.GetDSStartingLocation(), "vader", "djas"));
    }

    @Test
    public void DarkDealIsImmuneToAlter() {
        var scn = Start("bespinSE", true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
