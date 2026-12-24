package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "13_9"); // Chewie, Enraged ([Maintenance])
                    put("obiwan", "1_21");
                    put("lando", "13_27"); // Lando Calrissian, Scoundrel ([Maintenance] pilot)
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("rystall", "226_10");
                    put("dantooine", "1_281");
                    put("destroyer", "1_302");
                    put("city", "7_277"); // Coruscant: Imperial City
                    put("vigo", "10_53"); // (Black Sun agent)
                    put("xizor", "10_45"); // Prince Xizor (Black Sun agent)
                    put("vader", "1_168");
                    put("lost1", "1_194");
                    put("lost2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RystallStatsAreCorrect() {
        /**
         * Title: Rystall
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 1
         * Ability: 2
         * Forfeit: 3
         * Icons: Alien, Special Edition, Virtual Set 26
         * Keywords: Musician, Female
         * Set: Virtual Set 26
         * Lore: Musician. Raised by Ortolans. Grew up on the streets of Coruscant. Rescued from the Black Sun crime cartel by Lando Calrissian.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("rystall").getBlueprint();

        assertEquals("Rystall", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Musician. Raised by Ortolans. Grew up on the streets of Coruscant. Rescued from the Black Sun crime cartel by Lando Calrissian.", card.getLore());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void RystallIsPowerAndForfeitPlusTwoAtCoruscantSite() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("rystall"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("rystall")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("rystall")));
        scn.MoveLocationToTable(scn.GetDSCard("city"));
        scn.MoveCardsToLocation(scn.GetDSCard("city"), scn.GetDSCard("rystall"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("rystall")));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("rystall")));
    }

    private VirtualTableScenario Deploy(String card, boolean sameSite) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("rystall"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vigo"), scn.GetDSCard("xizor"), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"));
        DSReady(scn, 14);
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(sameSite ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
        return scn;
    }

    @Test
    public void RystallRetrievesOneForceOncePerTurnWhenYouDeployBlackSunAgentToSameSite() {
        //test1: 1 Force; test2: once per turn
        var scn = Deploy("vigo", true);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rystall"), "Retrieve");
        scn.DSUseCardAction(scn.GetDSCard("rystall"), "Retrieve");
        Settle(scn);
        assertEquals(1, scn.GetDSLostPileCount()); //test1
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("xizor"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        assertFalse(OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rystall"), "Retrieve", scn::AwaitingLSDeployPhaseActions)); //test2
    }

    @Test
    public void RystallDoesNotRetrieveForAnotherCharacterOrAnotherSite() {
        assertFalse(RetrieveOffered(Deploy("vader", true)));
        assertFalse(RetrieveOffered(Deploy("vigo", false)));
    }

    private boolean RetrieveOffered(VirtualTableScenario scn) {
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rystall"), "Retrieve", scn::AwaitingLSDeployPhaseActions);
    }

    private boolean MayBattle(String card, boolean here) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("rystall"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        LSReady(scn, 10);
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        Settle(scn);
        scn.SkipToPhase(Phase.BATTLE);
        return scn.LSCanInitiateBattle(scn.GetDSStartingLocation());
    }

    @Test
    public void RystallKeepsOpponentsMaintenanceCardJustDeployedHereFromBattlingThisTurn() {
        //test1: [Maintenance] here; test2: another card; test3: [Maintenance] elsewhere
        assertFalse(MayBattle("chewie", true)); //test1
        assertTrue(MayBattle("obiwan", true)); //test2
        assertTrue(MayBattle("chewie", false)); //test3
    }

    @Test
    public void RystallKeepsMaintenancePilotDeployedTogetherWithStarshipFromBattling() {
        //test1: the pilot may not battle; test2: the starship is no [Maintenance] card
        var scn = Start();
        var dantooine = scn.GetDSCard("dantooine");
        var lando = scn.GetLSCard("lando");
        var falcon = scn.GetLSCard("falcon");
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("rystall"));
        scn.MoveCardsToLSHand(lando, falcon);
        LSReady(scn, 12);
        scn.LSDeployCard(falcon);
        scn.LSChooseCard(lando);
        scn.LSChooseCard(dantooine);
        Settle(scn);
        assertAtLocation(dantooine, falcon);
        assertTrue(scn.IsAboardAsPilot(falcon, lando));
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromParticipatingInBattle(scn.gameState(), lando, VirtualTableScenario.LS)); //test1
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromParticipatingInBattle(scn.gameState(), falcon, VirtualTableScenario.LS)); //test2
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
