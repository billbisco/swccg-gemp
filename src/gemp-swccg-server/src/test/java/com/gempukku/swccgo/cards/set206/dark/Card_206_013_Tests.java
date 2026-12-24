package com.gempukku.swccgo.cards.set206.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_206_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("blaster", "1_152");
                    put("lukeSaber", "108_3"); // Luke With Lightsaber
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("methods", "206_13");
                    put("boba", "7_167"); // Boba Fett
                    put("jodo", "110_9"); // Jodo Kast
                    put("djas", "1_171"); // Djas Puhr
                    put("binders", "5_106"); // Binders
                    put("jetPack", "6_140"); // Jet Pack
                    put("armor", "5_109"); // Mandalorian Armor
                    put("rifle", "1_312"); // Blaster Rifle
                    put("pistol", "1_317");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AnyMethodsNecessaryStatsAreCorrect() {
        /**
         * Title: Any Methods Necessary
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Premium, Virtual Set 6
         * Set: Virtual Set 6
         * Lore: Darth Vader authorized the bounty hunters to use any means at their disposal to find and capture the Millennium Falcon - not that they needed any encouragement.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("methods").getBlueprint();

        assertEquals("Any Methods Necessary", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Darth Vader authorized the bounty hunters to use any means at their disposal to find and capture the Millennium Falcon - not that they needed any encouragement.", card.getLore());
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("methods"));
        return scn;
    }

    private VirtualTableScenario Targeted(String target, boolean permanentWeapon) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        var shooter = scn.GetLSCard(permanentWeapon ? "lukeSaber" : "han");
        scn.MoveCardsToLocation(site, shooter, scn.GetDSCard(target), scn.GetDSCard("st1"));
        if (!permanentWeapon) scn.AttachCardsTo(shooter, scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        var weapon = permanentWeapon ? shooter : scn.GetLSCard("blaster");
        PassUntil(scn, VirtualTableScenario.LS, weapon, "Fire");
        scn.LSUseCardAction(weapon, "Fire");
        scn.PrepareLSDestiny(7);
        scn.LSChooseCard(scn.GetDSCard(target));
        return scn;
    }

    @Test
    public void AnyMethodsNecessaryCancelsWeaponTargetingOfFettOrJodoKast() {
        //test1: not hit; test2: the weapon goes to its owner's Used Pile
        for (String target : List.of("boba", "jodo")) {
            var scn = Targeted(target, false);
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("methods"), "Cancel weapon targeting");
            scn.DSPlayCard(scn.GetDSCard("methods"), "Cancel weapon targeting");
            scn.PassAllResponses();
            assertFalse(scn.GetDSCard(target).isHit()); //test1
            assertInZone(Zone.USED_PILE, scn.GetLSCard("blaster"), scn.GetDSCard("methods")); //test2
            assertEquals(VirtualTableScenario.LS, scn.GetLSCard("blaster").getZoneOwner());
        }
    }

    @Test
    public void AnyMethodsNecessaryLeavesCharacterWithPermanentWeaponOnTable() {
        var scn = Targeted("boba", true);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("methods"), "Cancel weapon targeting");
        scn.DSPlayCard(scn.GetDSCard("methods"), "Cancel weapon targeting");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("boba").isHit());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lukeSaber"));
    }

    @Test
    public void AnyMethodsNecessaryDoesNotProtectOthers() {
        var scn = Targeted("djas", false);
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("methods"), "Cancel weapon targeting"));
            Step(scn);
        }
        assertTrue(scn.GetDSCard("djas").isHit());
    }

    private void AssertChoices(VirtualTableScenario scn) {
        for (String card : List.of("binders", "jetPack", "armor", "rifle"))
            assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card)));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("pistol")));
    }

    @Test
    public void AnyMethodsNecessaryTakesNamedCardIntoHand() {
        var scn = Start();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("binders"), scn.GetDSCard("jetPack"), scn.GetDSCard("armor"), scn.GetDSCard("rifle"), scn.GetDSCard("pistol"));
        scn.DSPlayCard(scn.GetDSCard("methods"), "Take card into hand");
        scn.PassAllResponses();
        AssertChoices(scn);
        scn.DSChooseCard(scn.GetDSCard("binders"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("binders"));
    }

    private VirtualTableScenario ReactTo(boolean battle, boolean opponents) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        if (battle) scn.MoveCardsToLocation(site, scn.GetDSCard("djas"));
        else scn.MoveCardsToLocation(site, opponents ? scn.GetLSCard("han") : scn.GetDSCard("djas"));
        String player = opponents ? VirtualTableScenario.LS : VirtualTableScenario.DS;
        StepTo(scn, player, battle ? Phase.BATTLE : Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("binders"), scn.GetDSCard("jetPack"), scn.GetDSCard("armor"), scn.GetDSCard("rifle"), scn.GetDSCard("pistol"));
        if (battle) scn.InitiateBattle(player, site);
        else scn.LSForceDrainAt(site);
        return scn;
    }

    @Test
    public void AnyMethodsNecessaryDeploysNamedCardAsReactToOpponentsBattle() {
        var scn = ReactTo(true, true);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("methods"), "'react'");
        scn.DSPlayCard(scn.GetDSCard("methods"), "'react'");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("rifle")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("pistol")));
        scn.DSChooseCard(scn.GetDSCard("rifle"));
        for (int i = 0; i < 12 && !scn.IsAttachedTo(scn.GetDSCard("djas"), scn.GetDSCard("rifle")); i++) {
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("djas"))) scn.DSChooseCard(scn.GetDSCard("djas"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("djas"), scn.GetDSCard("rifle")));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void AnyMethodsNecessaryDoesNotReactToYourOwnBattle() {
        var scn = ReactTo(true, false);
        for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("methods"), "'react'"));
            Step(scn);
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
