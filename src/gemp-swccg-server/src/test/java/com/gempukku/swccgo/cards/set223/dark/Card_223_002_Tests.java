package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("blasterA", "1_152");
                    put("blasterB", "1_152");
                }},
                new HashMap<>() {{
                    put("wuher", "223_2");
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("trevagg", "1_176"); // Feltipern Trevagg
                    put("st1", "1_194");
                    put("rifleA", "1_312"); // Blaster Rifle
                    put("rifleB", "1_312");
                    put("bolt", "1_205"); // Restraining Bolt
                    put("other", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WuherStatsAreCorrect() {
        /**
         * Title: Wuher
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 1
         * Forfeit: 3
         * Icons: Alien, Jabbas Palace, Virtual Set 23
         * Persona: Wuher
         * Set: Virtual Set 23
         * Lore: Gruff, surly, no-blasters-allowed bartender. Hates droids. 'We don't serve their kind here.' Wants to concoct the perfect drink for Jabba so he can work as his personal bartender.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("wuher").getBlueprint();

        assertEquals("Wuher", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Gruff, surly, no-blasters-allowed bartender. Hates droids. 'We don't serve their kind here.' Wants to concoct the perfect drink for Jabba so he can work as his personal bartender.", card.getLore());
        assertTrue(card.hasPersona(Persona.WUHER));
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        return scn;
    }

    private void FireAt(VirtualTableScenario scn, PhysicalCardImpl weapon, String player, PhysicalCardImpl target) {
        if (player.equals(VirtualTableScenario.LS)) {
            scn.LSUseCardAction(weapon, "Fire");
            scn.LSChooseCard(target);
        } else {
            scn.DSUseCardAction(weapon, "Fire");
            scn.DSChooseCard(target);
        }
        for (int i = 0; i < 12 && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
    }

    /** Both players have two armed characters in a battle at the site; each player fires once. Returns whether [Light Side, Dark Side] may fire a second weapon. */
    private boolean[] SecondShots(boolean wuherAtCantina, boolean battleAtCantina) {
        var scn = Start();
        var cantina = scn.GetDSCard("cantina");
        var site = battleAtCantina ? cantina : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(wuherAtCantina ? cantina : scn.GetLSStartingLocation(), scn.GetDSCard("wuher"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("trevagg"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blasterA"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blasterB"));
        scn.AttachCardsTo(scn.GetDSCard("trevagg"), scn.GetDSCard("rifleA"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifleB"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rifleA"), "Fire");
        FireAt(scn, scn.GetDSCard("rifleA"), VirtualTableScenario.DS, scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("blasterA"), "Fire");
        FireAt(scn, scn.GetLSCard("blasterA"), VirtualTableScenario.LS, scn.GetDSCard("st1"));
        boolean dark = false;
        boolean light = false;
        for (int i = 0; i < 30 && !scn.IsReachedPowerSegment(); i++) {
            dark |= Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("rifleB"), "Fire");
            light |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("blasterB"), "Fire");
            Step(scn);
        }
        return new boolean[]{light, dark};
    }

    @Test
    public void WuherAtCantinaLimitsEachPlayerToOneWeaponInBattleThere() {
        boolean[] shots = SecondShots(true, true);
        assertFalse(shots[0]);
        assertFalse(shots[1]);
    }

    @Test
    public void WuherDoesNotLimitWeaponsElsewhere() {
        //test1: he is not at the Cantina; test2: the battle is not at the Cantina
        boolean[] shots = SecondShots(false, true);
        assertTrue(shots[0] && shots[1]); //test1
        shots = SecondShots(true, false);
        assertTrue(shots[0] && shots[1]); //test2
    }

    private float Generation(VirtualTableScenario scn, String player) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("cantina"), player);
    }

    @Test
    public void WuherAtCantinaStopsOpponentsForceGenerationThereWhileJabbaOnTable() {
        //test1: both conditions; test2: your own generation stays; test3: without Jabba; test4: Wuher elsewhere
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("wuher"));
        assertEquals(scn.GetLSIconsOnLocation(scn.GetDSCard("cantina")), Generation(scn, VirtualTableScenario.LS), scn.epsilon); //test3
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("jabba"));
        assertEquals(0, Generation(scn, VirtualTableScenario.LS), scn.epsilon); //test1
        assertEquals(scn.GetDSIconsOnLocation(scn.GetDSCard("cantina")), Generation(scn, VirtualTableScenario.DS), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("wuher"));
        assertEquals(scn.GetLSIconsOnLocation(scn.GetDSCard("cantina")), Generation(scn, VirtualTableScenario.LS), scn.epsilon); //test4
    }

    @Test
    public void WuherTakesRestrainingBoltFromReserveDeckOncePerGame() {
        var scn = Start();
        var wuher = scn.GetDSCard("wuher");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wuher);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("bolt"), scn.GetDSCard("other"));
        scn.DSUseCardAction(wuher, "Upload Restraining Bolt");
        scn.PassAllResponses();
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("other")));
        scn.DSChooseCard(scn.GetDSCard("bolt"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("bolt"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("bolt"), scn.GetDSCard("other"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(wuher, "Restraining Bolt"));
    }

    @Test
    public void WuherRetrievesRestrainingBoltInstead() {
        var scn = Start();
        var wuher = scn.GetDSCard("wuher");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wuher);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("bolt"), scn.GetDSCard("other"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(wuher, "Retrieve Restraining Bolt");
        for (int i = 0; i < 8 && scn.GetDSCard("bolt").getZone() == Zone.LOST_PILE || scn.GetDSCard("bolt").getZone() == Zone.TOP_OF_LOST_PILE; i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bolt"))) scn.DSChooseCard(scn.GetDSCard("bolt"));
            else Step(scn);
        }
        assertInZone(Zone.USED_PILE, scn.GetDSCard("bolt"));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("other")));
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(wuher, "Restraining Bolt"));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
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
