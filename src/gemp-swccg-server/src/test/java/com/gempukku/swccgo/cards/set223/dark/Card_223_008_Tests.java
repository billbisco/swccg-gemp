package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_008_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("deal", "226_12"); // This Deal Is Getting Worse All The Time ([Cloud City] objective)
                put("other", "7_300"); // Ralltiir Operations (no [Cloud City] icon)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lightbespin", "5_76"); // Bespin
                }},
                new HashMap<>() {{
                    put("bespin", "223_8");
                    put("executor", "4_167"); // Executor
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                    put("cardbespin", "5_164"); // Bespin
                    put("occupation", "7_223"); // Cloud City Occupation
                    put("dining", "226_1"); // Cloud City: Dining Room
                    put("chasm", "221_11"); // Cloud City: Chasm Walkway
                    put("carbon", "5_166"); // Cloud City: Carbonite Chamber
                    put("storm1", "1_194");
                    put("storm2", "1_194");
                    put("storm3", "1_194");
                    put("dantooine", "1_282"); // Dantooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void BespinStatsAreCorrect() {
        /**
         * Title: Bespin
         * Side: Dark
         * Type: Location
         * Subtype: SYSTEM
         * Uniqueness: UNIQUE
         * Icons: Light Force, Dark Force, Special Edition, Planet, Virtual Set 23
         * Set: Virtual Set 23
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("bespin").getBlueprint();

        assertEquals("Bespin", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_23);
        }});
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        return scn;
    }

    private boolean MayMove(String ship, boolean vader, String from) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard(from), scn.GetDSCard(ship));
        if (vader) scn.BoardAsPassenger(scn.GetDSCard(ship), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        return scn.DSMoveAvailable(scn.GetDSCard(ship));
    }

    @Test
    public void BespinKeepsExecutorHereUnlessVaderAboard() {
        //test1: may not move; test2: with Vader aboard; test3: another starship; test4: from another system
        assertFalse(MayMove("executor", false, "bespin")); //test1
        assertTrue(MayMove("executor", true, "bespin")); //test2
        assertTrue(MayMove("destroyer", false, "bespin")); //test3
        assertTrue(MayMove("executor", false, "dantooine")); //test4
    }

    private int Cost(String objective, String ship, String system) {
        var scn = Start();
        if (objective != null) {
            scn.GetDSCard(objective).setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(scn.GetDSCard(objective));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard(ship));
        DSReady(scn, 20);
        return DSPays(scn, ship, scn.GetDSCard(system));
    }

    @Test
    public void BespinMakesExecutorDeployMinusEightHereWithYourCloudCityObjective() {
        //test1: with it; test2: not without it or with another objective; test3: elsewhere; test4: another starship
        assertEquals(7, Cost("deal", "executor", "bespin")); //test1
        assertEquals(15, Cost(null, "executor", "bespin")); //test2
        assertEquals(15, Cost("other", "executor", "bespin"));
        assertEquals(15, Cost("deal", "executor", "dantooine")); //test3
        assertEquals(8, Cost("deal", "destroyer", "bespin")); //test4
    }

    private int LostToOccupation(boolean virtualBespin) {
        var scn = GetScenario();
        scn.StartGame();
        var system = virtualBespin ? scn.GetDSCard("bespin") : scn.GetDSCard("cardbespin");
        scn.MoveLocationToTable(system);
        for (String site : List.of("dining", "chasm", "carbon")) scn.MoveLocationToTable(scn.GetDSCard(site));
        scn.MoveCardsToLocation(scn.GetDSCard("dining"), scn.GetDSCard("storm1"));
        scn.MoveCardsToLocation(scn.GetDSCard("chasm"), scn.GetDSCard("storm2"));
        scn.MoveCardsToLocation(scn.GetDSCard("carbon"), scn.GetDSCard("storm3"));
        scn.AttachCardsTo(system, scn.GetDSCard("occupation"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = 0;
        if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("occupation"), "")) scn.DSUseCardAction(scn.GetDSCard("occupation"));
        for (int i = 0; i < 20 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (scn.AwaitingLSForceLossPayment()) lost++;
            Step(scn);
        }
        return lost;
    }

    @Test
    public void BespinLimitsForceLossToCloudCityOccupationToTwo() {
        assertEquals(3, LostToOccupation(false));
        assertEquals(2, LostToOccupation(true));
    }

    @Test
    public void BespinMayNotBeConverted() {
        //test1: this one; test2: the other Bespin may be
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("lightbespin"));
        LSReady(scn, 2);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("lightbespin"))); //test1
        var other = GetScenario();
        other.StartGame();
        other.MoveLocationToTable(other.GetDSCard("cardbespin"));
        other.MoveCardsToLSHand(other.GetLSCard("lightbespin"));
        LSReady(other, 2);
        assertTrue(other.LSDeployAvailable(other.GetLSCard("lightbespin"))); //test2
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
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
