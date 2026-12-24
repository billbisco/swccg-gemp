package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "213_35");
                    put("run", "1_52"); // Kessel Run
                    put("falcon", "1_143");
                    put("ship", "207_15"); // This Is MY Ship! (Interrupt, destiny 4)
                    put("clash", "5_38"); // Clash Of Sabers (Interrupt, destiny 3)
                    put("kay", "3_12"); // K-3PO (droid, destiny 4)
                    put("momaw", "1_20");
                    put("trooper", "1_28");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CaptainLandoCalrissianStatsAreCorrect() {
        /**
         * Title: Captain Lando Calrissian
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 3
         * Forfeit: 4
         * Icons: Alien, Pilot, Warrior, Virtual Set 13
         * Keywords: Smuggler, Gambler, Captain
         * Persona: Lando
         * Set: Virtual Set 13
         * Lore: Smuggler and gambler.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("lando").getBlueprint();

        assertEquals("Captain Lando Calrissian", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Smuggler and gambler.", card.getLore());
        assertTrue(card.hasPersona(Persona.LANDO));
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.GAMBLER);
            add(Keyword.CAPTAIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(boolean landoHere, String initiator) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(landoHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        scn.MoveCardsToLSHand(scn.GetLSCard("momaw"));
        if (initiator.equals(VirtualTableScenario.LS)) scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("ship"), scn.GetLSCard("clash"), scn.GetLSCard("kay"));
        scn.InitiateBattle(initiator, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void CaptainLandoCalrissianExchangesCardInHandWithDestinyFourInterruptWhenBattleInitiatedHere() {
        //test1: only an Interrupt of destiny 4; test2: exchanged
        for (String initiator : List.of(VirtualTableScenario.LS, VirtualTableScenario.DS)) {
            var scn = Battle(true, initiator);
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("lando"), "Exchange");
            scn.LSUseCardAction(scn.GetLSCard("lando"), "Exchange");
            for (int i = 0; i < 10 && !LSMayChoose(scn, "ship"); i++) {
                if (scn.GetLSHand().contains(scn.GetLSCard("momaw")) && LSMayChoose(scn, "momaw")) scn.LSChooseCard(scn.GetLSCard("momaw"));
                else Step(scn);
            }
            assertTrue(LSOnlySees(scn, "clash")); //test1
            assertTrue(LSOnlySees(scn, "kay"));
            scn.LSChooseCard(scn.GetLSCard("ship"));
            Settle(scn);
            assertInHand(scn.GetLSCard("ship")); //test2
            assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("momaw"));
        }
    }

    @Test
    public void CaptainLandoCalrissianDoesNotExchangeWhenBattleInitiatedElsewhere() {
        var scn = Battle(false, VirtualTableScenario.DS);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("lando"), "Exchange", scn::AwaitingDSWeaponsSegmentActions));
    }

    @Test
    public void CaptainLandoCalrissianAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("lando"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }

    private VirtualTableScenario KesselRun(String who) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        if (who != null) scn.game().getModifiersQuerying().completedUtinniEffect(who, scn.GetLSCard("run"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void CaptainLandoCalrissianReturnsToHandOncePerGameIfYouCompletedKesselRun() {
        //test1: he returns; test2: once per game
        var scn = KesselRun(VirtualTableScenario.LS);
        scn.LSUseCardAction(scn.GetLSCard("lando"), "Return");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("lando")); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("lando"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("lando"), "Return")); //test2
    }

    @Test
    public void CaptainLandoCalrissianDoesNotReturnUnlessYouCompletedKesselRun() {
        var scn = KesselRun(null);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("lando"), "Return"));
        scn = KesselRun(VirtualTableScenario.DS);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("lando"), "Return"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
