package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red1", "103_2"); // Red Leader In Red 1
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "211_9");
                    put("black2", "1_299"); // Black 2 (Black Squadron)
                    put("tie", "9_161"); // Onyx 2 (no Black Squadron)
                    put("ds2", "1_173"); // DS-61-2 (a Black Squadron pilot)
                    put("ds3", "1_174"); // DS-61-3 (a Black Squadron pilot)
                    put("motti", "1_164"); // Admiral Motti
                    put("devastator", "1_301"); // Devastator
                    put("atst", "8_91"); // AT-ST Pilot (no Black Squadron pilot)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PrideOfTheEmpireStatsAreCorrect() {
        /**
         * Title: Pride Of The Empire
         * Side: Dark
         * Type: Effect
         * Subtype: IMMEDIATE
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Special Edition, Virtual Set 11
         * Keywords: Deploys On Characters
         * Set: Virtual Set 11
         * Lore: Imperial starships that perform with distinction are highly publicized in an attempt to make the pilots look like heroes to the citizens of the Empire.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Pride Of The Empire", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Imperial starships that perform with distinction are highly publicized in an attempt to make the pilots look like heroes to the citizens of the Empire.", card.getLore());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        return scn;
    }

    private VirtualTableScenario DeployAboard(String starship, String pilot) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard(starship), scn.GetDSCard("devastator"));
        scn.BoardAsPassenger(scn.GetDSCard("devastator"), scn.GetDSCard("motti"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard(pilot));
        DSReady(scn, 6);
        scn.DSDeployCard(scn.GetDSCard(pilot));
        scn.DSChooseCard(scn.GetDSCard(starship));
        return scn;
    }

    @Test
    public void PrideOfTheEmpireDeploysOnPilotDeployedSimultaneouslyWithBlackSquadronTIE() {
        //test1: aboard a Black Squadron TIE; test2: not aboard another TIE
        for (String starship : List.of("black2", "tie")) {
            var scn = Table();
            scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard(starship), scn.GetDSCard("ds2"));
            DSReady(scn, 8);
            scn.DSDeployCard(scn.GetDSCard(starship));
            scn.DSChooseCard(scn.GetDSCard("ds2"));
            scn.DSChooseCard(scn.GetLSCard("tatooine"));
            assertEquals(starship.equals("black2"), MayPlay(scn)); //test1, test2
            assertTrue(scn.IsAboardAsPilot(scn.GetDSCard(starship), scn.GetDSCard("ds2")));
        }
    }

    private boolean MayPlay(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "Deploy action or Pass"); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("card"))) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void PrideOfTheEmpireDeploysOnPilotJustDeployedAboardBlackSquadronTIE() {
        //test1: on that pilot; test2: not aboard another TIE; test3: not without such a deployment
        var scn = DeployAboard("black2", "ds2");
        assertTrue(MayPlay(scn));
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("motti")));
        scn.DSChooseCard(scn.GetDSCard("ds2"));
        Settle(scn);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("ds2"), scn.GetDSCard("card"))); //test1
        assertFalse(MayPlay(DeployAboard("tie", "ds2"))); //test2
        scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("ds2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        DSReady(scn, 6);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"))); //test3
    }

    private VirtualTableScenario OnPilot() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("ds2"));
        scn.AttachCardsTo(scn.GetDSCard("ds2"), scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void PrideOfTheEmpireKeepsPilotsGameTextFromBeingCanceled() {
        //test1: the pilot; test2: no other card
        var scn = OnPilot();
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromHavingGameTextCanceled(scn.gameState(), scn.GetDSCard("ds2"))); //test1
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromHavingGameTextCanceled(scn.gameState(), scn.GetDSCard("black2"))); //test2
    }

    @Test
    public void PrideOfTheEmpireTakesBlackSquadronPilotIntoHandOnceDuringYourTurn() {
        //test1: a Black Squadron pilot, not another pilot; test2: once in a turn; test3: not in the opponent's turn; test4: again in your next turn
        var scn = OnPilot();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("ds3"), scn.GetDSCard("atst"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Black Squadron");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "ds3"); i++) Step(scn);
        assertFalse(DSMayChoose(scn, "atst")); //test1
        scn.DSChooseCard(scn.GetDSCard("ds3"));
        Settle(scn);
        assertInHand(scn.GetDSCard("ds3"));
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Black Squadron")); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Black Squadron")); //test3
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Black Squadron")); //test4
    }

    private VirtualTableScenario Fight(boolean win) {
        var scn = OnPilot();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("red1"));
        if (win) scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("devastator"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("ds3"), scn.GetDSCard("atst"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tatooine"));
        if (!win) scn.PrepareDSDestiny(0);
        return scn;
    }

    @Test
    public void PrideOfTheEmpireRetrievesBlackSquadronPilotIfPilotJustWonBattle() {
        //test1: won: DS-61-3 is retrieved, the other pilot stays; test2: lost: no such action
        var scn = Fight(true);
        assertTrue(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("card"), "Retrieve", () -> !scn.IsActiveBattle()));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Retrieve");
        for (int i = 0; i < 20 && scn.GetDSLostPile().contains(scn.GetDSCard("ds3")); i++) {
            if (DSMayChoose(scn, "ds3")) scn.DSChooseCard(scn.GetDSCard("ds3"));
            else Step(scn);
        }
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("ds3"))); //test1
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("atst")));
        var lost = Fight(false);
        assertFalse(OfferedUntil(lost, VirtualTableScenario.DS, lost.GetDSCard("card"), "Retrieve", () -> lost.IsReachedDamageSegment())); //test2
        assertTrue(lost.LSWonBattle());
        assertFalse(OfferedUntil(lost, VirtualTableScenario.DS, lost.GetDSCard("card"), "Retrieve", () -> !lost.IsActiveBattle()));
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
}
