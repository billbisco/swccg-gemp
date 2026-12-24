package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_048_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "219_48");
                put("lothal", "219_38"); // Lothal
                put("temple", "219_41"); // Lothal: Jedi Temple
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("temple"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("roost", "219_40"); // Lothal: Comm Tower E-272 (Ezra's Roost)
                    put("tarkintown", "219_42"); // Lothal: Tarkintown
                    put("yavin4", "1_135"); // Yavin 4
                    put("kanan", "203_6");
                    put("kananJedi", "217_38"); // Kanan Jarrus, Jedi Knight
                    put("ezra", "210_14");
                    put("hera", "204_3");
                    put("sabine", "207_9");
                    put("zeb", "208_13");
                    put("chopper", "208_2");
                    put("ahsoka", "211_59");
                    put("obiwan", "1_21");
                    put("yoda", "4_2");
                    put("harc", "7_20"); // Harc Seff
                    put("madakor", "12_1"); // Captain Madakor ([Episode I], ability 2)
                    put("threepio", "11_13"); // Threepio With His Parts Showing ([Episode I], no ability)
                    put("poe", "204_8"); // Poe Dameron ([Episode VII])
                    put("luke", "1_19");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("trooper4", "1_28");
                    put("alien1", "1_30"); // Shistavanen Wolfman
                    put("menace", "9_38"); // Menace Fades
                    put("projection", "6_56"); // Projection Of A Skywalker
                    put("falcon", "1_143"); // Millennium Falcon
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("plains", "3_148"); // Hoth: Ice Plains (5th Marker), no Light Side Force icon
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("st3", "1_194");
                    put("sunsdown", "1_230");
                    put("rifle", "1_312"); // Blaster Rifle
                    put("tie", "1_304");
                    put("hunter", "221_42"); // Zuckuss And 4-LOM In Mist Hunter (players may not draw more than one battle destiny here)
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private void TableLothalSites(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("roost"));
        scn.MoveLocationToTable(scn.GetLSCard("tarkintown"));
    }

    private VirtualTableScenario StartFlipped() {
        var scn = Start();
        TableLothalSites(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetLSCard("tarkintown"), scn.GetLSCard("trooper3"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void ZeroHourStatsAreCorrect() {
        /**
         * Title: Zero Hour / Liberation Of Lothal
         * Side: Light
         * Type: Objective
         * Destiny: 0 / 7
         * Icons: Virtual Set 19
         * Set: Virtual Set 19
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();
        assertEquals("Zero Hour", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ZeroHourDeploysLothalSystemAndLothalSite() {
        var scn = Start();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("lothal"), scn.GetLSCard("temple"));
    }

    @Test
    public void ZeroHourCancelsMenaceFadesAndProjectionOfASkywalker() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("menace"), scn.GetLSCard("projection"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("menace"), scn.GetLSCard("projection"));
    }

    @Test
    public void ZeroHourCancelsMenaceFadesWhenPlayed() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("menace"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("menace"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("menace"));
    }

    @Test
    public void ZeroHourAddsTwoToDeployCosts() {
        //test1: Harc and Jedi are deploy +2, Ahsoka and Kanan are not
        //test2: your [Episode I] and [Episode VII] cards with ability are deploy +2, those without ability and other cards are not
        //test3: opponent's [Episode I] cards are not
        var scn = Start();
        assertEquals(4, scn.GetDeployCost(scn.GetLSCard("harc"))); //test1
        assertEquals(7, scn.GetDeployCost(scn.GetLSCard("obiwan")));
        assertEquals(7, scn.GetDeployCost(scn.GetLSCard("yoda")));
        assertEquals(5, scn.GetDeployCost(scn.GetLSCard("ahsoka")));
        assertEquals(5, scn.GetDeployCost(scn.GetLSCard("kananJedi")));
        assertEquals(4, scn.GetDeployCost(scn.GetLSCard("madakor"))); //test2
        assertEquals(6, scn.GetDeployCost(scn.GetLSCard("poe")));
        assertEquals(2, scn.GetDeployCost(scn.GetLSCard("threepio")));
        assertEquals(3, scn.GetDeployCost(scn.GetLSCard("luke")));
        assertEquals(8, scn.GetDeployCost(scn.GetDSCard("maul"))); //test3
    }

    @Test
    public void ZeroHourGivesPhoenixSquadronToTheSixNamedCharacters() {
        var scn = Start();
        for (String name : List.of("chopper", "ezra", "hera", "kanan", "sabine", "zeb"))
            assertTrue(scn.HasKeyword(scn.GetLSCard(name), Keyword.PHOENIX_SQUADRON));
        assertFalse(scn.HasKeyword(scn.GetLSCard("ahsoka"), Keyword.PHOENIX_SQUADRON));
    }

    @Test
    public void ZeroHourDeploysLothalSiteOncePerTurn() {
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(objective, "Deploy a Lothal site");
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("yavin4")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("roost")));
        scn.LSChooseCard(scn.GetLSCard("roost"));
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("roost"));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy a Lothal site"));
    }

    @Test
    public void ZeroHourFlipsWhenRebelsControlThreeLothalLocations() {
        //test1: Rebels control two and an alien controls the third: no flip
        //test2: Rebels control three: flips
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        TableLothalSites(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetLSCard("tarkintown"), scn.GetLSCard("alien1"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("tarkintown"), scn.GetLSCard("trooper3"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test2
    }

    @Test
    public void ZeroHourDoesNotFlipWhileOpponentControlsLothalLocation() {
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        TableLothalSites(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetLSCard("tarkintown"), scn.GetLSCard("trooper3"));
        scn.MoveCardsToLocation(scn.GetLSCard("lothal"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped());
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void ZeroHourFlipsWhenYouOccupyThreeLothalLocationsWithPhoenixSquadron() {
        //test1: occupying, but not controlling, with other Rebels is not enough
        //test2: with Phoenix Squadron characters it is
        var scn = Start();
        var objective = scn.GetLSCard("objective");
        TableLothalSites(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("trooper1"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetLSCard("trooper2"), scn.GetDSCard("st2"));
        scn.MoveCardsToLocation(scn.GetLSCard("tarkintown"), scn.GetLSCard("trooper3"), scn.GetDSCard("st3"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("sabine"));
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetLSCard("zeb"));
        scn.MoveCardsToLocation(scn.GetLSCard("tarkintown"), scn.GetLSCard("hera"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test2
    }

    @Test
    public void LiberationOfLothalAddsOneToYourOtherForceDrainsAtBattlegrounds() {
        //test1: first drain at a battleground is not increased; test2: the next one is
        var scn = StartFlipped();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, LSDrain(scn, scn.GetLSCard("temple"))); //test1
        scn.DSPass();
        assertEquals(2, LSDrain(scn, scn.GetLSCard("roost"))); //test2
    }

    @Test
    public void LiberationOfLothalIgnoresForceDrainAtNonBattleground() {
        //test1: a drain at a non-battleground gives no bonus; test2: nor does it get one
        var scn = StartFlipped();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("trooper4"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int first = LSDrain(scn, scn.GetDSCard("plains"));
        scn.DSPass();
        assertEquals(1, LSDrain(scn, scn.GetLSCard("temple"))); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        LSDrain(scn, scn.GetLSCard("temple"));
        scn.DSPass();
        assertEquals(first, LSDrain(scn, scn.GetDSCard("plains"))); //test2
    }

    @Test
    public void LiberationOfLothalForceDrainBonusEndsWithTheTurnAndIsNotForOpponent() {
        var scn = StartFlipped();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        LSDrain(scn, scn.GetLSCard("temple"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(1, DSDrain(scn, scn.GetDSStartingLocation()));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, LSDrain(scn, scn.GetLSCard("temple")));
    }

    private int DrainAfterFlipDuringControlPhase(boolean battleground) {
        var scn = Start();
        TableLothalSites(scn);
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("trooper4"));
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("trooper1"));
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("lothal"), scn.GetDSCard("sunsdown"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        LSDrain(scn, battleground ? scn.GetLSCard("temple") : scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("tarkintown"), scn.GetLSCard("trooper3"));
        scn.DSPass();
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("alter"));
        scn.LSChooseCard(scn.GetDSCard("sunsdown"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sunsdown"));
        assertTrue(scn.GetLSCard("objective").isFlipped());
        scn.DSPass();
        return LSDrain(scn, scn.GetLSCard("roost"));
    }

    @Test
    public void LiberationOfLothalCountsForceDrainMadeEarlierThisTurnOnlyIfAtBattleground() {
        assertEquals(2, DrainAfterFlipDuringControlPhase(true));
        assertEquals(1, DrainAfterFlipDuringControlPhase(false));
    }

    private VirtualTableScenario BattleAtTempleWithPhoenixSquadronAtTwoBattlegrounds(boolean lukeThere) {
        var scn = StartFlipped();
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("sabine"), scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        if (lukeThere) scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetLSCard("zeb"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("temple"));
        return scn;
    }

    @Test
    public void LiberationOfLothalSubtractsFromOpponentsBattleDestiny() {
        //test1: X = 2 battlegrounds occupied with Phoenix Squadron characters (the third, with only a Rebel trooper, does not count)
        //test2: opponent's battle destiny is reduced by 2
        var scn = BattleAtTempleWithPhoenixSquadronAtTwoBattlegrounds(false);
        var objective = scn.GetLSCard("objective");
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(5);
        PassUntil(scn, VirtualTableScenario.LS, objective, "Subtract 2 from destiny"); //test1
        assertTrue(scn.LSDecisionAvailable("battle destiny"));
        scn.LSUseCardAction(objective, "Subtract 2 from destiny");
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSTotalDestiny()); //test2: 5 - 2, and Vader adds 1
    }

    @Test
    public void LiberationOfLothalAddsToYourBattleDestinyOncePerTurn() {
        //test1: your battle destiny is increased by 2
        //test2: opponent's battle destiny may not be changed as well that turn
        var scn = BattleAtTempleWithPhoenixSquadronAtTwoBattlegrounds(true);
        var objective = scn.GetLSCard("objective");
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(3);
        PassUntil(scn, VirtualTableScenario.LS, objective, "Add 2 to destiny");
        scn.LSUseCardAction(objective, "Add 2 to destiny");
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, objective, "destiny")); //test2
            Step(scn);
        }
        assertEquals(5, scn.GetLSTotalDestiny()); //test1
        assertTrue(scn.GetDSTotalDestiny() > 0);
    }

    @Test
    public void LiberationOfLothalChangesOpponentsWeaponDestinyButNotYours() {
        var scn = BattleAtTempleWithPhoenixSquadronAtTwoBattlegrounds(false);
        var objective = scn.GetLSCard("objective");
        scn.LSPass();
        scn.DSActivateForceCheat(2);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("rifle"));
        scn.DSChooseCard(scn.GetLSCard("sabine"));
        PassUntil(scn, VirtualTableScenario.LS, objective, "Subtract 2 from destiny");
        assertTrue(scn.LSDecisionAvailable("weapon destiny"));
        scn.LSUseCardAction(objective, "Subtract 2 from destiny");
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("sabine").isHit());
    }

    private int LSBattleDestinyDrawsAgainstMistHunterAt(String system) {
        var scn = StartFlipped();
        scn.MoveLocationToTable(scn.GetLSCard("yavin4"));
        scn.MoveCardsToLocation(scn.GetLSCard(system), scn.GetLSCard("falcon"), scn.GetDSCard("hunter"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("hera"), scn.GetLSCard("luke"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("sabine"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard(system));
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), VirtualTableScenario.LS, false, true);
    }

    @Test
    public void LiberationOfLothalStopsLimitsOnBattleDestinyDrawsAtLothalSystemOnly() {
        assertEquals(2, LSBattleDestinyDrawsAgainstMistHunterAt("lothal"));
        assertEquals(1, LSBattleDestinyDrawsAgainstMistHunterAt("yavin4"));
    }

    @Test
    public void LiberationOfLothalFlipsWhenOpponentControlsMoreLothalLocations() {
        //test1: one each: no flip; test2: opponent controls two against one: flips
        var scn = StartFlipped();
        var objective = scn.GetLSCard("objective");
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"));
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("roost"), scn.GetDSCard("st2"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(objective.isFlipped()); //test2
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
