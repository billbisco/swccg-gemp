package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                    put("other1", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("assault", "223_14");
                    put("sys1", "1_296"); // Yavin 4
                    put("sys2", "1_288"); // Kessel
                    put("sys3", "8_157"); // Endor
                    put("sys4", "9_149"); // Mon Calamari
                    put("leader", "1_178"); // General Tagge (ability 3)
                    put("support", "1_194");
                    put("blaster", "1_317");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ImperialAssaultStatsAreCorrect() {
        /**
         * Title: Imperial Assault
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Interrupt, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: 'Evacuate? In our moment of triumph?'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("assault").getBlueprint();

        assertEquals("Imperial Assault", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("'Evacuate? In our moment of triumph?'", card.getLore());
        assertEquals("When drawn for weapon or battle destiny, destiny +1 for each of your battlegrounds on table (limit +4). If you have deployed four battlegrounds, choose: Shuffle this card into your Force Pile. OR During battle, add 2 to your total power.", card.getGameText());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(int moreBattlegrounds, boolean opponentsToo) {
        var scn = Start();
        for (int i = 1; i <= moreBattlegrounds; i++) scn.MoveLocationToTable(scn.GetDSCard("sys" + i));
        if (opponentsToo) scn.MoveLocationToTable(scn.GetLSCard("other1"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("leader"), scn.GetDSCard("support"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("leader"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        return scn;
    }

    private float BattleDestinyWith(int moreBattlegrounds, boolean opponentsToo) {
        var scn = Table(moreBattlegrounds, opponentsToo);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("assault"));
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void ImperialAssaultIsPlusOneForEachOfYourBattlegroundsWhenDrawnForBattleDestinyLimitFour() {
        // your starting location is a battleground
        assertEquals(3 + 1, BattleDestinyWith(0, false), 0.001);
        assertEquals(3 + 4, BattleDestinyWith(3, false), 0.001);
        assertEquals(3 + 4, BattleDestinyWith(4, false), 0.001);
    }

    @Test
    public void ImperialAssaultDoesNotCountBattlegroundsOfOpponent() {
        assertEquals(3 + 1, BattleDestinyWith(0, true), 0.001);
    }

    private boolean HitsWith(int moreBattlegrounds) {
        var scn = Table(moreBattlegrounds, false);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("assault"));
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void ImperialAssaultIsPlusOneForEachOfYourBattlegroundsWhenDrawnForWeaponDestiny() {
        //test1: 3 + 1 against 4; test2: 3 + 2 against 4
        assertFalse(HitsWith(1 - 1)); //test1
        assertTrue(HitsWith(2 - 1)); //test2
    }

    private VirtualTableScenario Deployed(int battlegrounds) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("leader"), scn.GetDSCard("support"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        for (int i = 1; i < battlegrounds; i++) scn.MoveCardsToDSHand(scn.GetDSCard("sys" + i));
        scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
        scn.SkipToPhase(Phase.DEPLOY);
        // your starting location counts as deployed
        for (int i = 1; i < battlegrounds; i++) {
            scn.DSDeployLocation(scn.GetDSCard("sys" + i));
            Settle(scn);
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("sys" + i));
            PassUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
        }
        PassUntil(scn, () -> scn.AwaitingLSDeployPhaseActions());
        PassUntil(scn, () -> scn.AwaitingDSBattlePhaseActions());
        return scn;
    }

    @Test
    public void ImperialAssaultShufflesIntoForcePileOnlyIfYouHaveDeployedFourBattlegrounds() {
        //test1: three; test2: four
        var three = Deployed(3);
        assertFalse(three.DSCardPlayAvailable(three.GetDSCard("assault"))); //test1
        var scn = Deployed(4);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("assault"), "Shuffle");
        Settle(scn);
        assertEquals(force + 1, scn.GetDSForcePileCount()); //test2
        assertTrue(scn.GetDSCard("assault").getZone() == Zone.FORCE_PILE || scn.GetDSCard("assault").getZone() == Zone.TOP_OF_FORCE_PILE);
    }

    @Test
    public void ImperialAssaultAddsTwoToYourTotalPowerOnlyDuringBattle() {
        //test1: not outside a battle; test2: +2; test3: it is a Used Interrupt
        var scn = Deployed(4);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("assault"), "power")); //test1
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        float mine = scn.GetDSTotalPower();
        float theirs = scn.GetLSTotalPower();
        scn.DSPlayCard(scn.GetDSCard("assault"), "power");
        scn.PassAllResponses();
        assertEquals(mine + 2, scn.GetDSTotalPower(), scn.epsilon); //test2
        assertEquals(theirs, scn.GetLSTotalPower(), scn.epsilon);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("assault")); //test3
    }

    @Test
    public void ImperialAssaultMayNotBePlayedInBattleAfterThreeBattlegrounds() {
        var scn = Deployed(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("assault")));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void PassUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 80 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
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
}
