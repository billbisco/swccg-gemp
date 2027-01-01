package com.gempukku.swccgo.cards.set200.light;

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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_065_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red1", "200_65");
                    put("redLeader", "1_29"); // Red Leader
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("red3", "1_145"); // Red 3
                    put("red5", "2_71"); // Red 5
                    put("xwing", "1_146"); // X-wing (not unique)
                    put("falcon", "1_143"); // Millennium Falcon
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void Red1StatsAreCorrect() {
        /**
         * Title: Red 1
         * Side: Light
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 3
         * Maneuver: 4
         * Hyperspeed: 5
         * Forfeit: 5
         * Icons: Starship, Nav Computer, Scomp Link, Virtual Set 0
         * Keywords: Red Squadron
         * Set: Virtual Set 0
         * Lore: Lead fighter of Red Squadron at Battle of Yavin. Flown by Garven Dreis. Also served at main Rebel base on Dantooine.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("red1").getBlueprint();

        assertEquals("Red 1", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Lead fighter of Red Squadron at Battle of Yavin. Flown by Garven Dreis. Also served at main Rebel base on Dantooine.", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.RED_1);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.X_WING);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean red1) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        if (red1) scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("red1"));
        if (red1) scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("redLeader"));
        return scn;
    }

    @Test
    public void Red1MayAddOnlyRedLeaderAsPilot() {
        for (String pilot : new String[]{"redLeader", "biggs"}) {
            var scn = Table(false);
            scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("red1"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
            scn.MoveCardsToLSHand(scn.GetLSCard(pilot));
            LSReady(scn, 4);
            scn.LSDeployCard(scn.GetLSCard(pilot));
            assertTrue(LSMayChoose(scn, scn.GetDSStartingLocation()));
            assertEquals(pilot.equals("redLeader"), LSMayChoose(scn, scn.GetLSCard("red1")));
        }
        assertEquals(1, GetScenario().GetLSCard("red1").getBlueprint().getPilotCapacity());
    }

    @Test
    public void Red1MakesXWingsImmuneToTallonRoll() {
        //test1: X-wings; test2: another starfighter; test3: without Red 1
        var scn = Table(true);
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"), scn.GetLSCard("falcon"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("xwing"), Title.Tallon_Roll)); //test1
        assertTrue(ImmuneTo(scn, scn.GetLSCard("red1"), Title.Tallon_Roll));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("falcon"), Title.Tallon_Roll)); //test2
        scn = Table(false);
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("xwing"), Title.Tallon_Roll)); //test3
    }

    @Test
    public void Red1TakesUniqueRedSquadronXWingExceptRed5IntoHandForOneForceOncePerTurn() {
        //test1: only such an X-wing; test2: 1 Force; test3: once per turn; test4: again next turn
        var scn = Table(true);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("red3"), scn.GetLSCard("red5"), scn.GetLSCard("xwing"), scn.GetLSCard("falcon"));
        LSReady(scn, 4);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("red1"), "Reserve Deck");
        PassUntil(scn, () -> LSMayChoose(scn, scn.GetLSCard("red3")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("red5"))); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("xwing")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("falcon")));
        scn.LSChooseCard(scn.GetLSCard("red3"));
        Settle(scn);
        assertInZone(Zone.HAND, scn.GetLSCard("red3"));
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("red1"), "Reserve Deck")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        PassUntil(scn, () -> LSOffered(scn, scn.GetLSCard("red1"), "Reserve Deck")); //test4
    }

    @Test
    public void Red1MayNotSearchWithoutForce() {
        for (int left : new int[]{0, 1}) {
            var scn = Table(true);
            LSReady(scn, 4);
            scn.LSUseForceCheat(scn.GetLSForcePileCount() - left);
            scn.LSPass();
            scn.DSPass();
            assertTrue(scn.AwaitingLSBattlePhaseActions());
            assertEquals(left == 1, scn.LSCardActionAvailable(scn.GetLSCard("red1"), "Reserve Deck"));
        }
    }

    @Test
    public void Red1IsImmuneToAttritionLessThanFive() {
        var scn = Table(true);
        assertEquals(5, ImmunityLessThan(scn, scn.GetLSCard("red1")), scn.epsilon);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        return mayChoose(scn, VirtualTableScenario.LS, card);
    }

    private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private boolean LSOffered(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        return VirtualTableScenario.LS.equals(scn.GetDecidingPlayer()) && scn.LSCardActionAvailable(card, text);
    }

    private void PassUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 80 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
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
}
