package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("slip", "208_18");
                    put("xwing", "1_146"); // X-wing (snub fighter)
                    put("red1", "1_144"); // Red 1 (snub fighter)
                    put("falcon", "1_143"); // Millennium Falcon (not a snub fighter)
                    put("tibrin", "6_87");
                    put("dutch", "210_13");
                    put("luke", "1_19"); // (ability 4)
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("interceptor", "9_175"); // TIE Interceptor
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CorellianSlipStatsAreCorrect() {
        /**
         * Title: Corellian Slip
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Interrupt, A New Hope, Virtual Set 8
         * Set: Virtual Set 8
         * Lore: First perfected by Corellian starship battle tacticians, this dangerous counter-maneuver has saved numerous hot-shot pilots in life-or-death situations.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("slip").getBlueprint();

        assertEquals("Corellian Slip", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("First perfected by Corellian starship battle tacticians, this dangerous counter-maneuver has saved numerous hot-shot pilots in life-or-death situations.", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(String lightShip, String pilot, String... darkShips) {
        var scn = Start();
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard(lightShip));
        if (pilot != null) scn.BoardAsPilot(scn.GetLSCard(lightShip), scn.GetLSCard(pilot));
        for (String ship : darkShips) scn.MoveCardsToLocation(tibrin, scn.GetDSCard(ship));
        scn.MoveCardsToLSHand(scn.GetLSCard("slip"));
        return scn;
    }

    @Test
    public void CorellianSlipCancelsGameTextOfOpponentsStarfighterButKeepsPermanentPilot() {
        //test1: a starfighter, not a capital starship; test2: game text canceled; test3: permanent pilots still provide their ability; test4: Lost
        var scn = Battle("xwing", null, "tie", "interceptor", "destroyer");
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("slip")));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        int ability = scn.GetDSAbilityAtLocation(scn.GetLSCard("tibrin"));
        scn.LSPlayCard(scn.GetLSCard("slip"), "Cancel a starfighter");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("tie"), scn.GetDSCard("interceptor"))); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("destroyer")));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tie").isGameTextCanceled()); //test2
        assertFalse(scn.GetDSCard("interceptor").isGameTextCanceled());
        assertTrue(ability >= 2);
        assertEquals(ability, scn.GetDSAbilityAtLocation(scn.GetLSCard("tibrin"))); //test3
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tie")));
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("slip").getZone()); //test4
    }

    @Test
    public void CorellianSlipNeedsYourSnubFighterAndOpponentsStarfighterInBattle() {
        //test1: no snub fighter; test2: no starfighter
        var scn = Battle("falcon", "luke", "tie");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("slip"))); //test1
        scn = Battle("xwing", null, "destroyer");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("slip"))); //test2
    }

    private boolean MayTakePilotIntoHand(String ship, String pilot) {
        var scn = Battle(ship, pilot, "destroyer");
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tibrin"));
        for (int i = 0; i < 40 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard(pilot));
        for (int i = 0; i < 12 && scn.IsActiveBattle(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("slip"), "into hand")) {
                scn.LSPlayCard(scn.GetLSCard("slip"), "into hand");
                scn.PassAllResponses();
                assertInHand(scn.GetLSCard(pilot));
                return true;
            }
            Step(scn);
        }
        return false;
    }

    @Test
    public void CorellianSlipTakesPilotOfAbilityLessThanThreeJustLostFromSnubFighterIntoHand() {
        //test1: ability 2 from a snub fighter; test2: ability 4; test3: not from a snub fighter
        assertTrue(MayTakePilotIntoHand("red1", "dutch")); //test1
        assertFalse(MayTakePilotIntoHand("red1", "luke")); //test2
        assertFalse(MayTakePilotIntoHand("falcon", "dutch")); //test3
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
