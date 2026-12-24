package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("threepio", "1_5"); // C-3PO (droid)
                    put("trooper", "1_28");
                    put("saber", "1_157"); // Obi-Wan's Lightsaber
                    put("rifle", "1_152");
                    put("rifle2", "1_152");
                    put("rifle3", "1_152");
                }},
                new HashMap<>() {{
                    put("plutt", "219_25");
                    put("piett", "3_85"); // Captain Piett (ability 3)
                    put("bast", "1_165"); // Chief Bast (ability 2)
                    put("blaster", "1_317");
                    put("blaster2", "1_317");
                    put("blaster3", "1_317");
                    put("blaster4", "1_317");
                    put("comlink", "1_201"); // Comlink (device)
                    put("comlink2", "1_201"); // Comlink (device)
                    put("comlink3", "1_201"); // Comlink (device)
                    put("comlink4", "1_201"); // Comlink (device)
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                    put("tie4", "1_304");
                    put("arfour", "1_193"); // (droid)
                    put("arfour2", "1_193"); // (droid)
                    put("arfour3", "1_193"); // (droid)
                    put("arfour4", "1_193"); // (droid)
                    put("speeder", "1_310");
                    put("speeder2", "1_310");
                    put("speeder3", "1_310");
                    put("speeder4", "1_310");
                    put("ion", "1_318"); // Ion Cannon (starship weapon)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void UnkarPluttStatsAreCorrect() {
        /**
         * Title: Unkar Plutt
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Alien, Episode Vii, Virtual Set 19
         * Keywords: Scavenger, Thief
         * Species: Crolute
         * Set: Virtual Set 19
         * Lore: Crolute scavenger and thief.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("plutt").getBlueprint();

        assertEquals("Unkar Plutt", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Crolute scavenger and thief.", card.getLore());
        assertEquals(Species.CROLUTE, card.getSpecies());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCAVENGER);
            add(Keyword.THIEF);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DestinyTotal(boolean pluttHere, String cards, String player) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("piett"), scn.GetDSCard("bast"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLocation(pluttHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("plutt"));
        if (List.of("comlink", "blaster", "arfour", "speeder", "tie").contains(cards)) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
            for (String copy : List.of("", "2", "3", "4")) {
                if (cards.equals("blaster")) scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard(cards + copy));
                else if (cards.equals("comlink")) scn.AttachCardsTo(scn.GetDSCard("bast"), scn.GetDSCard(cards + copy));
                else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(cards + copy));
            }
        } else if (cards.equals("light")) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
            scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("rifle"), scn.GetLSCard("rifle2"), scn.GetLSCard("rifle3"));
            scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard("saber"));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(3);
        return BattleDestinyTotal(scn, player);
    }

    @Test
    public void UnkarPluttAddsOneQuarterToYourBattleDestinyForEachDeviceDroidStarshipVehicleAndWeaponHere() {
        //test1: nothing here; test2: four of a kind; test3: opponent's cards count too
        assertEquals(3, DestinyTotal(true, "none", VirtualTableScenario.DS)); //test1
        for (String kind : List.of("comlink", "blaster", "arfour", "speeder", "tie")) assertEquals(3 + 1, DestinyTotal(true, kind, VirtualTableScenario.DS)); //test2
        assertEquals(3 + 1, DestinyTotal(true, "light", VirtualTableScenario.DS)); //test3
    }

    @Test
    public void UnkarPluttDoesNotAddToOpponentsBattleDestinyOrToBattleElsewhere() {
        assertEquals(3, DestinyTotal(true, "comlink", VirtualTableScenario.LS));
        assertEquals(3, DestinyTotal(false, "comlink", VirtualTableScenario.DS));
    }

    private int TotalPower(String... others) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("plutt"), scn.GetLSCard("obiwan"));
        for (String other : others) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), other.equals("threepio") ? scn.GetLSCard("threepio") : scn.GetDSCard("arfour"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        int power = 0;
        for (int i = 0; i < 80 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            scn.PrepareDSDestiny(3);
            Step(scn);
            if (scn.IsActiveBattle()) power = Math.max(power, scn.GetDSTotalPower());
        }
        return power;
    }

    @Test
    public void UnkarPluttAddsOneDestinyToTotalPowerDuringBattleWithOpponentsDroid() {
        assertEquals(2, TotalPower());
        assertEquals(2 + 3, TotalPower("threepio"));
        assertEquals(2 + 1, TotalPower("arfour"));
    }

    @Test
    public void UnkarPluttRetrievesDeviceOrCharacterWeaponOncePerGame() {
        //test1: a device or character weapon only; test2: retrieved; test3: once per game
        for (String card : List.of("comlink", "blaster")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("plutt"));
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("comlink"), scn.GetDSCard("blaster"), scn.GetDSCard("ion"), scn.GetDSCard("storm"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSUseCardAction(scn.GetDSCard("plutt"), "Retrieve");
            for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card)); i++) Step(scn);
            assertTrue(DSOnlySees(scn, "ion")); //test1
            assertTrue(DSOnlySees(scn, "storm"));
            scn.DSChooseCard(scn.GetDSCard(card));
            Settle(scn);
            assertInZone(Zone.USED_PILE, scn.GetDSCard(card)); //test2
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("plutt"), "Retrieve")); //test3
        }
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private int BattleDestinyTotal(VirtualTableScenario scn, String player) {
        int best = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, player.equals(VirtualTableScenario.LS) ? scn.GetLSTotalDestiny() : scn.GetDSTotalDestiny());
        }
        return best;
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        System.out.println("DBG L" + new Throwable().getStackTrace()[2].getLineNumber() + (dark ? " DS:" : " LS:") + prompt + scn.GetAvailableActions(decider) + " MSG:" + scn.gameState().getLastMessages().getLast());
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
}
