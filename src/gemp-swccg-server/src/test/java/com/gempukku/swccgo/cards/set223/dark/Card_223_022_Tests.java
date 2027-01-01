package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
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

public class Card_223_022_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("lift", "1_308"); // Lift Tube
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("path", "5_62"); // Path Of Least Resistance
                    put("run", "101_3"); // Run Luke, Run!
                    put("sense", "1_109");
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                }},
                new HashMap<>() {{
                    put("rite", "223_22");
                    put("decree", "200_108"); // Imperial Decree ([Set 0])
                    put("decreeOld", "5_120"); // Imperial Decree
                    put("core", "1_283"); // Death Star: Central Core (interior mobile site)
                    put("st1", "1_194");
                    put("eisleyDS", "1_295"); // Tatooine: Mos Eisley
                    put("plazaDS", "5_173"); // Cloud City: Upper Plaza Corridor (Light Side text: Force drain +1)
                    put("hunter", "1_176"); // Feltipern Trevagg (bounty hunter)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void RiteOfPassageStatsAreCorrect() {
        /**
         * Title: Rite Of Passage
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Cloud City, Virtual Set 23
         * Set: Virtual Set 23
         * Lore: There are many different paths to becoming a Jedi, each with its own risks and consequences. A student must choose wisely.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("rite").getBlueprint();

        assertEquals("Rite Of Passage", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("There are many different paths to becoming a Jedi, each with its own risks and consequences. A student must choose wisely.", card.getLore());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("rite"));
        return scn;
    }

    @Test
    public void RiteOfPassageDeploysLiftTubeFromOutsideDeckOncePerGame() {
        //test1: only in your deploy phase; test2: Lift Tube deploys; test3: Used Interrupt; test4: once per game
        var scn = Start();
        var rite = scn.GetDSCard("rite");
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(rite, "Lift Tube")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(rite, "Lift Tube");
        for (int i = 0; i < 10 && scn.GetDSCard("lift").getZone() != Zone.AT_LOCATION; i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("lift"))) scn.DSChooseCard(scn.GetDSCard("lift"));
            else if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("core"))) scn.DSChooseCard(scn.GetDSCard("core"));
            else Step(scn);
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("core"), scn.GetDSCard("lift")); //test2
        assertInZone(Zone.USED_PILE, rite); //test3
        scn.MoveCardsToDSHand(rite);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(rite, "Lift Tube")); //test4
    }

    private boolean SenseOffered(String mode) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("rite"), mode);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "",
                () -> scn.GetDSCard("rite").getZone() == Zone.USED_PILE || mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("decree")) || mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("lift")));
    }

    @Test
    public void RiteOfPassageIsImmuneToSenseOnlyForLiftTube() {
        assertFalse(SenseOffered("Lift Tube"));
        assertTrue(SenseOffered("Imperial Decree"));
    }

    @Test
    public void RiteOfPassageTakesOnlySetZeroImperialDecree() {
        var scn = Start();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("decree"), scn.GetDSCard("decreeOld"));
        scn.DSPlayCard(scn.GetDSCard("rite"), "Imperial Decree");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("decree")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("decreeOld")));
        scn.DSChooseCard(scn.GetDSCard("decree"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("decree"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("rite"));
    }

    @Test
    public void RiteOfPassageCancelsPathOfLeastResistance() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("path"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("path"));
        for (int i = 0; i < 6 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("rite"), "Cancel"); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("trooper"))) scn.LSChooseCard(scn.GetLSCard("trooper"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation())) scn.LSChooseCard(scn.GetLSStartingLocation());
            else Step(scn);
        }
        scn.DSPlayCard(scn.GetDSCard("rite"), "Cancel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("plaza"), scn.GetLSCard("trooper"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("path"));
    }

    @Test
    public void RiteOfPassageCancelsRunLukeRun() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("st1"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("run"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("run"), "");
        scn.LSPlayCard(scn.GetLSCard("run"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rite"), "Cancel");
        scn.DSPlayCard(scn.GetDSCard("rite"), "Cancel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("run"));
    }

    @Test
    public void RiteOfPassageCancelsOpponentsUpperPlazaCorridorTextUntilEndOfTurn() {
        //test1: opponent's Force drain bonus is gone; test2: back next turn; test3: not usable without either site
        var scn = Start();
        var plaza = scn.GetDSCard("plazaDS");
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("rite"), "site game text")); //test3
        scn = Start();
        plaza = scn.GetDSCard("plazaDS");
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(plaza, scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        float before = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), plaza, VirtualTableScenario.LS);
        scn.DSPlayCard(scn.GetDSCard("rite"), "site game text");
        for (int i = 0; i < 6 && scn.GetDSCard("rite").getZone() != Zone.USED_PILE; i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, plaza)) scn.DSChooseCard(plaza);
            else Step(scn);
        }
        assertEquals(before - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), plaza, VirtualTableScenario.LS), scn.epsilon); //test1
        for (int i = 0; i < 25 && !scn.GetCurrentPlayer().equals(VirtualTableScenario.LS); i++) Step(scn);
        assertEquals(before, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), plaza, VirtualTableScenario.LS), scn.epsilon); //test2
    }

    @Test
    public void RiteOfPassageDoesNotCancelYourOwnMosEisleyText() {
        var scn = Start();
        var eisley = scn.GetDSCard("eisleyDS");
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, scn.GetDSCard("hunter"));
        scn.SkipToPhase(Phase.CONTROL);
        int hunter = scn.GetPower(scn.GetDSCard("hunter"));
        assertEquals(scn.GetDSCard("hunter").getBlueprint().getPower() + 1, hunter, scn.epsilon);
        scn.DSPlayCard(scn.GetDSCard("rite"), "site game text");
        for (int i = 0; i < 6 && scn.GetDSCard("rite").getZone() != Zone.USED_PILE; i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, eisley)) scn.DSChooseCard(eisley);
            else Step(scn);
        }
        assertInZone(Zone.USED_PILE, scn.GetDSCard("rite"));
        assertEquals(hunter, scn.GetPower(scn.GetDSCard("hunter")));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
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
