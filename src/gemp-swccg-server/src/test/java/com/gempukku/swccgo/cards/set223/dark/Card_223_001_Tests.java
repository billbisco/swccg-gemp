package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.LiberatedSystemModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_001_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("dread", "106_13"); // Dreadnaught-Class Heavy Cruiser ([Premium], deploy 5)
                put("dread2", "223_12"); // Eli Vanto In Dreadnaught (not [Premium])
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("luke", "1_19");
                    put("yavin", "1_135"); // Yavin 4
                    put("dunes", "1_130"); // Tatooine: Dune Sea (a battleground site)
                    put("hut", "8_71"); // Endor: Chief Chirpa's Hut
                    put("bantha", "2_17");
                }},
                new HashMap<>() {{
                    put("reach", "223_1");
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("vanto", "219_5"); // Ensign Eli Vanto
                    put("other", "1_168");
                    put("vader", "1_168");
                    put("tatooine", "1_289"); // Tatooine
                }},
                30, 30, StartingSetup.LSStartingLocation("6_87"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void NotWithinSightOrReachStatsAreCorrect() {
        /**
         * Title: Not Within Sight Or Reach
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: When the Empire amasses its fleet, the only option for the Alliance is retreat.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("reach").getBlueprint();

        assertEquals("Not Within Sight Or Reach", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("When the Empire amasses its fleet, the only option for the Alliance is retreat.", card.getLore());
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

    @Test
    public void NotWithinSightOrReachTakesThrawnOrVantoIntoHand() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("reach"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("thrawn"), scn.GetDSCard("vanto"), scn.GetDSCard("other"));
        scn.DSPlayCard(scn.GetDSCard("reach"), "Take card");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "thrawn"));
        assertTrue(DSMayChoose(scn, "vanto"));
        assertTrue(DSOnlySees(scn, "other"));
        scn.DSChooseCard(scn.GetDSCard("thrawn"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("thrawn"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("reach"));
    }

    @Test
    public void NotWithinSightOrReachStopsBothPlayersDrawingPowerAndAttritionDestiniesDuringBattle() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("ben"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("reach"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("reach"), "Prevent"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassBattleStartResponses();
        var rules = scn.game().getModifiersQuerying();
        for (String player : new String[]{VirtualTableScenario.DS, VirtualTableScenario.LS}) {
            assertFalse(rules.mayNotAddDestinyDrawsToPower(scn.gameState(), player));
            assertFalse(rules.mayNotAddDestinyDrawsToAttrition(scn.gameState(), player));
        }
        scn.DSPlayCard(scn.GetDSCard("reach"), "Prevent");
        scn.PassAllResponses();
        for (String player : new String[]{VirtualTableScenario.DS, VirtualTableScenario.LS}) {
            assertTrue(rules.mayNotAddDestinyDrawsToPower(scn.gameState(), player));
            assertTrue(rules.mayNotAddDestinyDrawsToAttrition(scn.gameState(), player));
        }
        assertInZone(Zone.USED_PILE, scn.GetDSCard("reach"));
    }

    private VirtualTableScenario DarkDeployPhase(String... deployed) {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("reach"));
        for (String location : deployed) scn.MoveCardsToLSHand(scn.GetLSCard(location));
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String location : deployed) {
            scn.LSDeployLocation(scn.GetLSCard(location));
            for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
            scn.DSPass();
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("reach"), "outside"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void NotWithinSightOrReachDeploysPremiumDreadnaughtFromOutsideDeckForThreeLess() {
        //test1: only a [Premium] dreadnaught; test2: deploy -3; test3: a Lost Interrupt, once per game
        var scn = DarkDeployPhase("yavin");
        int pile = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("reach"), "outside");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "dread")); //test1
        assertTrue(DSOnlySees(scn, "dread2"));
        scn.DSChooseCard(scn.GetDSCard("dread"));
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("dread"));
        assertEquals(2, pile - scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("reach")); //test3
        scn.MoveCardsToDSHand(scn.GetDSCard("reach"));
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("reach"), "outside"));
    }

    @Test
    public void NotWithinSightOrReachDoesNotDeployDreadnaughtAfterOneSystemOrWithBattlegroundSiteDeployed() {
        var scn = DarkDeployPhase();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("reach"), "outside"));
        scn = DarkDeployPhase("yavin", "dunes");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("reach"), "outside"));
        scn = DarkDeployPhase("yavin", "hut");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("reach"), "outside"));
    }

    @Test
    public void NotWithinSightOrReachDeploysDreadnaughtWhileSystemIsLiberated() {
        for (boolean liberated : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToDSHand(scn.GetDSCard("reach"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            if (liberated) scn.ApplyAdHocModifier(new LiberatedSystemModifier(scn.GetLSCard("luke"), scn.GetDSCard("tatooine")));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(liberated, scn.DSCardPlayAvailable(scn.GetDSCard("reach"), "outside"));
        }
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
