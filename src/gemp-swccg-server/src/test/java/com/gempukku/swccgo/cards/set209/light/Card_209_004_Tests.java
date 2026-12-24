package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_209_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("galen", "209_4");
                    put("obiwan", "1_21");
                    put("ownEffect", "1_53"); // K'lor'slug
                    put("corvette", "1_140"); // Corellian Corvette
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("doors", "1_210"); // Blast Door Controls
                    put("escort", "221_28"); // Royal Escort (immune to Alter)
                    put("snoova", "10_48"); // Snoova (alien, ability 2)
                    put("lando", "5_99"); // Lando Calrissian (alien, ability 3)
                    put("motti", "1_164"); // Admiral Motti
                    put("st1", "1_194");
                    put("deathStar", "2_143"); // Death Star
                    put("superlaser", "2_161"); // Superlaser
                    put("ignition", "2_130"); // Commence Primary Ignition
                    put("corridor", "1_284");
                    put("warRoom", "1_287");
                    put("destroyer", "1_302");
                    put("battery", "1_323"); // Turbolaser Battery
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GalenErsoStatsAreCorrect() {
        /**
         * Title: Galen Erso
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 4
         * Icons: Rebel, Virtual Set 9
         * Keywords: Information Broker, Leader, Spy
         * Set: Virtual Set 9
         * Lore: Information broker, leader, and spy.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("galen").getBlueprint();

        assertEquals("Galen Erso", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Information broker, leader, and spy.", card.getLore());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.LEADER);
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GalenErsoPlacesEffectInOwnersUsedPileOncePerGame() {
        //test1: an Effect that is not immune to Alter; test2: owner's Used Pile; test3: once per game
        var scn = Start();
        var galen = scn.GetLSCard("galen");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), galen);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("escort"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(galen, "Place Effect")); //test1
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("doors"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ownEffect"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(galen, "Place Effect");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("doors"), scn.GetLSCard("ownEffect")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("escort")));
        scn.LSChooseCard(scn.GetDSCard("doors"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("doors")); //test2
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("doors")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(galen, "Place Effect")); //test3
    }

    private static final String SWITCH = "Switch battle destiny numbers";

    /** Battle with Galen (or without) in which Light Side draws 2 and Dark Side draws 5; stops where the switch is offered, or returns null. */
    private VirtualTableScenario BattleUntilSwitch(boolean galenInBattle, String[] dark, int force) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(galenInBattle ? site : scn.GetLSStartingLocation(), scn.GetLSCard("galen"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"));
        for (String name : dark) scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(2);
        scn.PrepareDSDestiny(5);
        for (int i = 0; i < 40 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("galen"), SWITCH)) return scn;
            Step(scn);
        }
        return null;
    }

    private void CheckSwitch(String[] dark, int cost) {
        var scn = BattleUntilSwitch(true, dark, 3);
        int pile = scn.GetLSForcePileCount();
        assertEquals(2, scn.GetLSTotalDestiny());
        assertEquals(5, scn.GetDSTotalDestiny());
        scn.LSUseCardAction(scn.GetLSCard("galen"), SWITCH);
        for (int i = 0; i < 6 && scn.GetLSTotalDestiny() != 5; i++) Step(scn);
        assertEquals(5, scn.GetLSTotalDestiny());
        assertEquals(2, scn.GetDSTotalDestiny());
        assertEquals(pile - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void GalenErsoSwitchesBattleDestinyNumbersForTwoForce() {
        CheckSwitch(new String[]{"snoova", "lando"}, 2);
    }

    @Test
    public void GalenErsoSwitchesForFreeWithImperial() {
        CheckSwitch(new String[]{"motti", "st1"}, 0);
    }

    @Test
    public void GalenErsoSwitchNeedsForceBothDestiniesAndGalenInBattle() {
        //test1: not enough Force; test2: Dark Side drew none; test3: Galen elsewhere
        assertNull(BattleUntilSwitch(true, new String[]{"snoova", "lando"}, 1)); //test1
        assertNull(BattleUntilSwitch(true, new String[]{"snoova"}, 3)); //test2
        assertNull(BattleUntilSwitch(false, new String[]{"snoova", "lando"}, 3)); //test3
    }

    private VirtualTableScenario StartDeathStar(boolean galenOnTable) {
        var scn = Start();
        var deathStar = scn.GetDSCard("deathStar");
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("warRoom"));
        scn.AttachCardsTo(deathStar, scn.GetDSCard("superlaser"));
        deathStar.setSystemOrbited("Yavin 4");
        if (galenOnTable) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("galen"));
        return scn;
    }

    private int LostBeforeIgnition(boolean galenOnTable) {
        var scn = StartDeathStar(galenOnTable);
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.DSActivateForceCheat(6);
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        int lost = 0;
        for (int i = 0; i < 40 && scn.GetCurrentDecision() != null && !scn.DescribeDecision(scn.GetDecidingPlayer()).contains("action or Pass"); i++) {
            if (scn.AwaitingDSForceLossPayment()) lost++;
            Step(scn);
        }
        return lost;
    }

    @Test
    public void GalenErsoMakesOpponentLoseTwoForceToFireSuperlaserAtSystem() {
        assertEquals(0, LostBeforeIgnition(false));
        assertEquals(2, LostBeforeIgnition(true));
    }

    private int LostWhenFiring(boolean galenOnTable, String weapon) {
        var scn = StartDeathStar(galenOnTable);
        var system = scn.GetDSCard("deathStar");
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("battery"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard(weapon), "Fire");
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        int lost = 0;
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("corvette"))) scn.DSChooseCard(scn.GetLSCard("corvette"));
            else {
                if (scn.AwaitingDSForceLossPayment()) lost++;
                Step(scn);
            }
        }
        return lost;
    }

    @Test
    public void GalenErsoMakesOpponentLoseTwoForceToFireSuperlaserAtStarship() {
        //test1: superlaser; test2: another weapon; test3: without Galen
        assertEquals(2, LostWhenFiring(true, "superlaser")); //test1
        assertEquals(0, LostWhenFiring(true, "battery")); //test2
        assertEquals(0, LostWhenFiring(false, "superlaser")); //test3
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
