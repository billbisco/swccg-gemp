package com.gempukku.swccgo.cards.set223.light;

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

public class Card_223_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("assault", "223_45");
                    put("sys1", "1_135"); // Yavin 4
                    put("sys2", "1_126"); // Kessel
                    put("sys3", "8_68"); // Endor
                    put("sys4", "9_59"); // Mon Calamari
                    put("leader", "1_19"); // Luke Skywalker (ability 4)
                    put("support", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader (ability 6)
                    put("other1", "1_282"); // Dantooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RebelAssaultStatsAreCorrect() {
        /**
         * Title: Rebel Assault
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Interrupt, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: 'Lock S-foils in attack position.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("assault").getBlueprint();

        assertEquals("Rebel Assault", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("'Lock S-foils in attack position.'", card.getLore());
        assertEquals("When drawn for weapon or battle destiny, destiny +1 for each of your battlegrounds on table (limit +4). If you have deployed four battlegrounds, choose: Shuffle this card into your Force pile. OR During battle, add 2 to your total power.", card.getGameText());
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
        for (int i = 1; i <= moreBattlegrounds; i++) scn.MoveLocationToTable(scn.GetLSCard("sys" + i));
        if (opponentsToo) scn.MoveLocationToTable(scn.GetDSCard("other1"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leader"), scn.GetLSCard("support"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("leader"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        return scn;
    }

    private float BattleDestinyWith(int moreBattlegrounds, boolean opponentsToo) {
        var scn = Table(moreBattlegrounds, opponentsToo);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        PassUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("assault"));
        scn.SkipToDamageSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void RebelAssaultIsPlusOneForEachOfYourBattlegroundsWhenDrawnForBattleDestinyLimitFour() {
        // your starting location is a battleground
        assertEquals(3 + 1, BattleDestinyWith(0, false), 0.001);
        assertEquals(3 + 4, BattleDestinyWith(3, false), 0.001);
        assertEquals(3 + 4, BattleDestinyWith(4, false), 0.001);
    }

    @Test
    public void RebelAssaultDoesNotCountBattlegroundsOfOpponent() {
        assertEquals(3 + 1, BattleDestinyWith(0, true), 0.001);
    }

    private boolean HitsWith(int moreBattlegrounds) {
        var scn = Table(moreBattlegrounds, false);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("assault"));
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        return scn.GetDSCard("vader").isHit();
    }

    @Test
    public void RebelAssaultIsPlusOneForEachOfYourBattlegroundsWhenDrawnForWeaponDestiny() {
        //test1: 3 + 3 against 6; test2: 3 + 4 against 6
        assertFalse(HitsWith(3 - 1)); //test1
        assertTrue(HitsWith(4 - 1)); //test2
    }

    private VirtualTableScenario Deployed(int battlegrounds) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leader"), scn.GetLSCard("support"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        for (int i = 1; i < battlegrounds; i++) scn.MoveCardsToLSHand(scn.GetLSCard("sys" + i));
        scn.MoveCardsToLSHand(scn.GetLSCard("assault"));
        scn.SkipToPhase(Phase.DEPLOY);
        // your starting location counts as deployed
        for (int i = 1; i < battlegrounds; i++) {
            scn.LSDeployLocation(scn.GetLSCard("sys" + i));
            Settle(scn);
            assertInZone(Zone.LOCATIONS, scn.GetLSCard("sys" + i));
            PassUntil(scn, () -> scn.AwaitingLSDeployPhaseActions());
        }
        PassUntil(scn, () -> scn.AwaitingDSDeployPhaseActions());
        PassUntil(scn, () -> scn.AwaitingLSBattlePhaseActions());
        return scn;
    }

    @Test
    public void RebelAssaultShufflesIntoForcePileOnlyIfYouHaveDeployedFourBattlegrounds() {
        //test1: three; test2: four
        var three = Deployed(3);
        assertFalse(three.LSCardPlayAvailable(three.GetLSCard("assault"))); //test1
        var scn = Deployed(4);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("assault"), "Shuffle");
        Settle(scn);
        assertEquals(force + 1, scn.GetLSForcePileCount()); //test2
        assertTrue(scn.GetLSCard("assault").getZone() == Zone.FORCE_PILE || scn.GetLSCard("assault").getZone() == Zone.TOP_OF_FORCE_PILE);
    }

    @Test
    public void RebelAssaultAddsTwoToYourTotalPowerOnlyDuringBattle() {
        //test1: not outside a battle; test2: +2; test3: it is a Used Interrupt
        var scn = Deployed(4);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("assault"), "power")); //test1
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        float mine = scn.GetLSTotalPower();
        float theirs = scn.GetDSTotalPower();
        scn.LSPlayCard(scn.GetLSCard("assault"), "power");
        scn.PassAllResponses();
        assertEquals(mine + 2, scn.GetLSTotalPower(), scn.epsilon); //test2
        assertEquals(theirs, scn.GetDSTotalPower(), scn.epsilon);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("assault")); //test3
    }

    @Test
    public void RebelAssaultMayNotBePlayedInBattleAfterThreeBattlegrounds() {
        var scn = Deployed(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("assault")));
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
