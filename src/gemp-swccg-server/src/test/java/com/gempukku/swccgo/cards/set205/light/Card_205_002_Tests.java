package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chad", "205_2");
                    put("leia", "1_17"); // Leia Organa (Rebel leader)
                    put("luke", "1_19");
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                    put("jess", "6_21"); // an alien
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("storm2", "1_194");
                    put("gun2", "1_317");
                    put("vader", "1_168");
                    put("gun", "1_317"); // Imperial Blaster
                    put("back", "3_126"); // He Hasn't Come Back Yet
                    put("ig88", "109_11"); // IG-88 With Riot Gun (permanent weapon)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EnsignChadHilseStatsAreCorrect() {
        /**
         * Title: Ensign Chad Hilse
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 1
         * Forfeit: 3
         * Icons: Rebel, Warrior, Virtual Set 5
         * Keywords: Trooper
         * Species: Alderaanian
         * Set: Virtual Set 5
         * Lore: Corellian Corvette trooper Ensign Chad Hilse, an Alderaanian, typifies the loyal Rebel volunteers dedicated to defeating the Empire. Trained in starship and ground combat.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("chad").getBlueprint();

        assertEquals("Ensign Chad Hilse", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Corellian Corvette trooper Ensign Chad Hilse, an Alderaanian, typifies the loyal Rebel volunteers dedicated to defeating the Empire. Trained in starship and ground combat.", card.getLore());
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TROOPER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(boolean here, String companion, String opponent) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(companion), scn.GetDSCard(opponent));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("chad"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void EnsignChadHilseMayAddDestinyToTotalPowerWithStormtrooperOrRebelLeader() {
        //test1: a stormtrooper; test2: a Rebel leader; test3: neither; test4: not in the battle
        var scn = Battle(true, "luke", "storm");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("chad"), "Add one destiny")); //test1
        scn = Battle(true, "leia", "vader");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("chad"), "Add one destiny")); //test2
        scn = Battle(true, "luke", "vader");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("chad"), "Add one destiny")); //test3
        scn = Battle(false, "luke", "storm");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("chad"), "Add one destiny")); //test4
    }

    @Test
    public void EnsignChadHilseAddsDestinyToTotalPowerOnlyOnceEachBattle() {
        //test1: once per battle; test2: total power; test3: only the battle destiny counts as attrition
        var scn = Battle(true, "luke", "storm");
        scn.LSUseCardAction(scn.GetLSCard("chad"), "Add one destiny");
        Settle(scn);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("chad"), "Add one destiny")); //test1
        int power = scn.GetLSTotalPower();
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(5);
        scn.LSPass();
        int best = 0;
        int attrition = 0;
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) {
            best = Math.max(best, scn.GetLSTotalPower());
            if (scn.IsAttritionCalculated()) attrition = Math.max(attrition, scn.GetUnpaidDSAttrition());
            Step(scn);
        }
        assertEquals(power + 5 + 5, best); //test2
        assertEquals(5, attrition); //test3
    }

    private boolean SubtractOffered(boolean here, String target) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(target), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("chad"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("gun"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard(target));
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("chad"), "Subtract", scn::AwaitingLSWeaponsSegmentActions);
    }

    @Test
    public void EnsignChadHilseMaySubtractFromWeaponDestinyTargetingNonJediRebelHere() {
        //test1: a Rebel here; test2: a Jedi; test3: an alien; test4: elsewhere
        assertTrue(SubtractOffered(true, "luke")); //test1
        assertFalse(SubtractOffered(true, "jedi")); //test2
        assertFalse(SubtractOffered(true, "jess")); //test3
        assertFalse(SubtractOffered(false, "luke")); //test4
    }

    private VirtualTableScenario OpponentsInterruptDestiny() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chad"));
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.SkipToPhase(Phase.CONTROL);
        TargetChad(scn, scn.GetDSCard("back"));
        return scn;
    }

    private void TargetChad(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(interrupt);
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("Control action"); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("chad"), "Subtract")) return;
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("chad"))) scn.DSChooseCard(scn.GetLSCard("chad"));
            else Step(scn);
        }
    }

    @Test
    public void EnsignChadHilseMaySubtractFromDestinyOfOpponentsInterruptTargetingNonJediRebelHere() {
        var scn = OpponentsInterruptDestiny();
        scn.LSUseCardAction(scn.GetLSCard("chad"), "Subtract");
        assertTrue(scn.gameState().getLastMessages().getLast().contains("to make the destiny 0"));
    }

    @Test
    public void EnsignChadHilseSubtractsFromDestinyOncePerTurn() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chad"), scn.GetLSCard("luke"), scn.GetDSCard("storm"), scn.GetDSCard("storm2"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
        scn.AttachCardsTo(scn.GetDSCard("storm2"), scn.GetDSCard("gun2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("gun"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("chad"), "Subtract");
        scn.LSUseCardAction(scn.GetLSCard("chad"), "Subtract");
        Settle(scn);
        scn.LSPass();
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("gun2"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("luke"));
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("chad"), "Subtract", scn::AwaitingLSWeaponsSegmentActions));
    }

    @Test
    public void EnsignChadHilseMaySubtractFromDestinyOfPermanentWeapon() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chad"), scn.GetLSCard("luke"), scn.GetDSCard("ig88"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("ig88"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("luke"));
        assertTrue(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("chad"), "Subtract", scn::AwaitingLSWeaponsSegmentActions));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
