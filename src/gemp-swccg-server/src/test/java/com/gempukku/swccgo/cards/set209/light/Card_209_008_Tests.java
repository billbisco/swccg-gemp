package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_209_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lak", "209_8");
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("trooper", "1_28");
                    put("corvette", "1_140"); // Corellian Corvette
                    put("tibrin", "6_87"); // Tibrin
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stun", "1_268"); // Set For Stun
                    put("control", "4_139"); // Control
                    put("waters", "200_107"); // Image Of The Dark Lord
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LakSivrakStatsAreCorrect() {
        /**
         * Title: Lak Sivrak
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 4
         * Ability: 2
         * Forfeit: 5
         * Icons: Alien, Pilot, Warrior, Virtual Set 9
         * Keywords: Scout
         * Species: Shistavanen
         * Set: Virtual Set 9
         * Lore: Lak Sivrak is a typical Shistavanen male. Ferocious, but not aggressive. Often trained as scouts at Imperial academies, but they despise the ambitions of the New Order.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("lak").getBlueprint();

        assertEquals("Lak Sivrak", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Lak Sivrak is a typical Shistavanen male. Ferocious, but not aggressive. Often trained as scouts at Imperial academies, but they despise the ambitions of the New Order.", card.getLore());
        assertEquals(Species.SHISTAVANEN, card.getSpecies());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void LakSivrakAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("corvette"));
        int power = scn.GetPower(scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("lak"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("corvette")));
    }

    private VirtualTableScenario Battle(String mover) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSStartingLocation(), scn.GetLSCard("dunes")));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard(mover));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.DrainLSForcePileTo(0);
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard(mover), "react"); i++) Step(scn);
        return scn;
    }

    @Test
    public void LakSivrakMayMoveAsReactForFree() {
        var scn = Battle("lak");
        scn.LSUseCardAction(scn.GetLSCard("lak"), "react");
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("lak"));
        assertTrue(Battle("trooper").AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void LakSivrakMayNotBeTargetedByOpponentsInterruptsAtOpponentsBattleground() {
        for (boolean opponents : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("dunes"));
            var site = opponents ? scn.GetDSStartingLocation() : scn.GetLSCard("dunes");
            scn.MoveCardsToLocation(site, scn.GetLSCard("lak"), scn.GetLSCard("trooper"));
            scn.MoveCardsToDSHand(scn.GetDSCard("stun"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(3);
            scn.DSPlayCard(scn.GetDSCard("stun"));
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("trooper")));
            assertEquals(!opponents, scn.DSHasCardChoiceAvailable(scn.GetLSCard("lak")));
        }
    }

    private VirtualTableScenario Drain(boolean opponents, String character) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        var site = opponents ? scn.GetDSStartingLocation() : scn.GetLSCard("dunes");
        scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        scn.AttachCardsTo(site, scn.GetDSCard("waters"));
        scn.MoveCardsToDSHand(scn.GetDSCard("control"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.LSForceDrainAt(site);
        return scn;
    }

    private int Amount(VirtualTableScenario scn) {
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void LakSivrakStopsReductionOfYourForceDrainsAtOpponentsBattleground() {
        assertEquals(1, Amount(Drain(true, "lak")));
        assertEquals(0, Amount(Drain(false, "lak")));
        assertEquals(0, Amount(Drain(true, "trooper")));
    }

    @Test
    public void LakSivrakStopsCancelingOfYourForceDrainsAtOpponentsBattleground() {
        for (boolean opponents : new boolean[]{true, false}) {
            var scn = Drain(opponents, "lak");
            boolean offered = false;
            for (int i = 0; i < 12 && !scn.AwaitingDSControlPhaseActions() && !offered; i++) {
                offered = scn.DSAnyDecisionsAvailable() && Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("control"), "");
                if (!offered) Step(scn);
            }
            assertEquals(!opponents, offered);
        }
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
