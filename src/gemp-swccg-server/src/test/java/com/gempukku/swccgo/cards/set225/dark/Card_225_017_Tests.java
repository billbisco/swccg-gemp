package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_225_017_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("doomed", "225_32"); // The First Order Reigns / The Resistance Is Doomed
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "4_48"); // Control
                    put("projection", "15_47"); // Projection Of A Skywalker & Yarna d'al' Gargan
                    put("snowspeeder", "3_69"); // Snowspeeder
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("plateau", "225_17");
                    put("walker", "104_5"); // Imperial Walker (power 4, armor 6)
                    put("elsewhere", "104_5"); // Imperial Walker
                    put("crawler", "1102_43"); // Sandcrawler (transport vehicle)
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void CraitSaltPlateauStatsAreCorrect() {
        /**
         * Title: Crait: Salt Plateau
         * Side: Dark
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Icons: Light Force, Dark Force, Exterior Site, Planet, Episode Vii, Virtual Set 25
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("plateau").getBlueprint();

        assertEquals("Crait: Salt Plateau", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_25);
        }});
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean doomed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plateau"));
        if (doomed) {
            scn.GetDSCard("doomed").setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(scn.GetDSCard("doomed"));
            scn.gameState().flipCard(scn.game(), scn.GetDSCard("doomed"), true);
        }
        return scn;
    }

    @Test
    public void CraitSaltPlateauMakesYourCombatVehiclesPowerAndDefenseValuePlusOneHere() {
        //test1: your combat vehicle here; test2: elsewhere; test3: other vehicles; test4: the opponent's
        var scn = Start(false);
        scn.MoveCardsToLocation(scn.GetDSCard("plateau"), scn.GetDSCard("walker"), scn.GetDSCard("crawler"), scn.GetLSCard("snowspeeder"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("elsewhere"));
        assertEquals(scn.GetPower(scn.GetDSCard("elsewhere")) + 1, scn.GetPower(scn.GetDSCard("walker"))); //test1
        assertEquals(scn.GetDefense(scn.GetDSCard("elsewhere")) + 1, scn.GetDefense(scn.GetDSCard("walker")));
        assertEquals(4, scn.GetPower(scn.GetDSCard("elsewhere"))); //test2
        assertEquals(scn.GetDSCard("crawler").getBlueprint().getPower(), scn.GetPower(scn.GetDSCard("crawler")), scn.epsilon); //test3
        int power = scn.GetPower(scn.GetLSCard("snowspeeder")), defense = scn.GetDefense(scn.GetLSCard("snowspeeder"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("snowspeeder"));
        assertEquals(scn.GetPower(scn.GetLSCard("snowspeeder")), power); //test4
        assertEquals(scn.GetDefense(scn.GetLSCard("snowspeeder")), defense);
    }

    private VirtualTableScenario Drain(boolean doomed, boolean here) {
        var scn = Start(doomed);
        scn.MoveCardsToLSHand(scn.GetLSCard("control"));
        scn.MoveCardsToLocation(here ? scn.GetDSCard("plateau") : scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(here ? scn.GetDSCard("plateau") : scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("control"), ""); i++) Step(scn);
        return scn;
    }

    @Test
    public void CraitSaltPlateauKeepsForceDrainsHereFromBeingCanceledWhileResistanceIsDoomedOnTable() {
        //test1: may not be canceled; test2: without The Resistance Is Doomed; test3: at another site
        assertTrue(Drain(true, true).AwaitingLSForceLossPayment()); //test1
        var scn = Drain(false, true);
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("control"), "")); //test2
        scn = Drain(true, false);
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("control"), "")); //test3
    }

    private int DrainWithProjection(boolean doomed) {
        var scn = Start(doomed);
        scn.MoveCardsToLocation(scn.GetDSCard("plateau"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("plateau"), scn.GetLSCard("projection"));
        scn.SkipToPhase(Phase.CONTROL);
        return DSDrain(scn, scn.GetDSCard("plateau"));
    }

    @Test
    public void CraitSaltPlateauKeepsForceDrainsHereFromBeingReducedWhileResistanceIsDoomedOnTable() {
        assertEquals(1, DrainWithProjection(true));
        assertEquals(0, DrainWithProjection(false));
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
