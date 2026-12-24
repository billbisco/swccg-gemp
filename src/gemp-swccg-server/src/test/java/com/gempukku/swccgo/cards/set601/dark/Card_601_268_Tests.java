package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_268_Tests {
    private static final StartingSetup DS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("ops", "7_300"); // Ralltiir Operations
                put("ralltiir", "2_148"); // Ralltiir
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
                }},
                new HashMap<>() {{
                    put("chances", "601_268");
                    put("route", "601_270"); // Ralltiir: Supply Route
                    put("rebellion", "601_269"); // Insignificant Rebellion (Legacy)
                    put("rebellion2", "9_127"); // Insignificant Rebellion (not [Virtual])
                    put("free1", "200_112"); // Something Special Planned For Them
                    put("free2", "200_108"); // Imperial Decree
                    put("onlocation", "207_26"); // Security Precautions (V) (deploys on a location)
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, DS_START,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YouOverestimateTheirChancesStatsAreCorrect() {
        /**
         * Title: You Overestimate Their Chances
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_STARTING
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Interrupt, Legacy Block 6
         * Set: Virtual Block 6
         * Lore: 'Evacuate? In our moment of triumph?'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("chances").getBlueprint();

        assertEquals("You Overestimate Their Chances", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'Evacuate? In our moment of triumph?'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Begin(boolean play) {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSExpectDecision("Choose starting interrupt");
        if (play) scn.DSChooseCard(scn.GetDSCard("chances"));
        else scn.DSPass();
        for (int i = 0; i < 25 && !scn.AwaitingDSActivatePhaseActions() && !scn.DSDecisionAvailable("Choose card to deploy"); i++) Step(scn);
        return scn;
    }

    @Test
    public void YouOverestimateTheirChancesStartsWithSupplyRouteVirtualInsignificantRebellionAndUpToTwoEffects() {
        //test1: the site and the [Virtual] Effect; test2: free Effects that do not deploy on locations; test3: two of them; test4: or one
        for (int effects : new int[]{2, 1}) {
            var scn = Begin(true);
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("route")); //test1
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("rebellion"));
            assertTrue(DSMayChoose(scn, "free1")); //test2
            assertTrue(DSMayChoose(scn, "free2"));
            assertFalse(scn.DSGetADParamAsList("blueprintId").contains("207_26"));
            scn.DSChooseCard(scn.GetDSCard("free1"));
            for (int i = 0; i < 25 && !scn.DSDecisionAvailable("Choose card to deploy"); i++) Step(scn);
            if (effects == 2) scn.DSChooseCard(scn.GetDSCard("free2"));
            else scn.DSPass();
            for (int i = 0; i < 25 && !scn.AwaitingDSActivatePhaseActions(); i++) Step(scn);
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("free1")); //test3
            assertEquals(effects == 2, scn.GetDSCard("free2").getZone() == Zone.SIDE_OF_TABLE); //test4
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("chances"));
        }
    }

    private int BattleCost(boolean play) {
        var scn = Begin(false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        scn.MoveCardsToDSHand(scn.GetDSCard("chances"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("chances"), "Initiate"));
        scn.SkipToPhase(Phase.BATTLE);
        int pile = scn.GetDSForcePileCount();
        if (play) {
            scn.DSPlayCard(scn.GetDSCard("chances"), "Initiate");
            scn.DSChooseCard(scn.GetLSStartingLocation());
        }
        else scn.DSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("weapons segment action"); i++) Step(scn);
        assertTrue(scn.IsActiveBattle());
        int cost = pile - scn.GetDSForcePileCount();
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) Step(scn);
        if (play) assertInZone(Zone.USED_PILE, scn.GetDSCard("chances"));
        return cost;
    }

    @Test
    public void YouOverestimateTheirChancesInitiatesBattleForFree() {
        assertEquals(0, BattleCost(true));
        assertEquals(1, BattleCost(false));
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
