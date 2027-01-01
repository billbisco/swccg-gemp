package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boshek", "210_6");
                    put("obiwan", "1_21");
                    put("run", "1_52"); // Kessel Run
                    put("ywing", "1_147");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("closeCall", "200_116"); // Close Call
                    put("igar", "8_94"); // Commander Igar
                    put("tagge", "1_178"); // General Tagge
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BoShekGrittySmugglerStatsAreCorrect() {
        /**
         * Title: BoShek, Gritty Smuggler
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 4
         * Forfeit: 5
         * Icons: Alien, Pilot, Virtual Set 10
         * Keywords: Smuggler
         * Persona: Boshek
         * Set: Virtual Set 10
         * Lore: Rogue pilot. Outlaw starship tech. Has secret lab in Mos Eisley. He bragged about beating Han Solo's Kessel Run record. Left fringe life behind after meeting Obi-Wan Kenobi.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("boshek").getBlueprint();

        assertEquals("BoShek, Gritty Smuggler", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Rogue pilot. Outlaw starship tech. Has secret lab in Mos Eisley. He bragged about beating Han Solo's Kessel Run record. Left fringe life behind after meeting Obi-Wan Kenobi.", card.getLore());
        assertTrue(card.hasPersona(Persona.BOSHEK));
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int TotalPower(boolean completed, boolean boshekHere) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(boshekHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("boshek"));
        if (completed) scn.game().getModifiersQuerying().completedUtinniEffect(VirtualTableScenario.LS, scn.GetLSCard("run"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn.GetLSTotalPower();
    }

    @Test
    public void BoShekGrittySmugglerAddsTwoToTotalPowerHereAfterKesselRun() {
        assertEquals(8, TotalPower(false, true));
        assertEquals(10, TotalPower(true, true));
        assertEquals(5, TotalPower(true, false));
    }

    /** Dark Side draws battle destiny 5 against BoShek (or against Obi-Wan alone). */
    private VirtualTableScenario StartBattle(boolean boshekHere, int force) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("igar"), scn.GetDSCard("tagge"));
        scn.MoveCardsToLocation(boshekHere ? site : scn.GetLSStartingLocation(), scn.GetLSCard("boshek"));
        scn.MoveCardsToDSHand(scn.GetDSCard("closeCall"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        if (force > 0) scn.LSActivateForceCheat(force);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(5);
        return scn;
    }

    private static final String SUBTRACT = "Subtract 1";
    private static final String PROTECT = "cancel and redraw";

    @Test
    public void BoShekGrittySmugglerSubtractsOneFromOpponentsJustDrawnDestiny() {
        //test1: 1 Force; test2: destiny is one lower; test3: only once in the battle, for either choice
        var scn = StartBattle(true, 3);
        var boshek = scn.GetLSCard("boshek");
        PassUntil(scn, VirtualTableScenario.LS, boshek, SUBTRACT);
        int pile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(boshek, SUBTRACT);
        boolean again = false;
        for (int i = 0; i < 30 && scn.GetDSTotalDestiny() == 0 && scn.IsActiveBattle(); i++) {
            again |= i > 0 && Offered(scn, VirtualTableScenario.LS, boshek, SUBTRACT);
            Step(scn);
        }
        assertEquals(pile - 1, scn.GetLSForcePileCount()); //test1
        assertEquals(4, scn.GetDSTotalDestiny()); //test2
        assertFalse(again); //test3
    }

    @Test
    public void BoShekGrittySmugglerNeedsToBeInBattleWithOneForce() {
        //test1: no Force; test2: not in the battle
        var broke = StartBattle(true, 0);
        assertFalse(OfferedUntil(broke, VirtualTableScenario.LS, broke.GetLSCard("boshek"), SUBTRACT, broke::IsReachedDamageSegment)); //test1
        var scn = StartBattle(false, 3);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("boshek"), SUBTRACT, scn::IsReachedDamageSegment)); //test2
    }

    /** Dark Side tries to cancel and redraw its destiny of 5, by the Interrupt or by Igar; BoShek may stop it. */
    private int DarkDestiny(boolean byInterrupt, boolean stop) {
        var scn = StartBattle(true, 3);
        var source = scn.GetDSCard(byInterrupt ? "closeCall" : "igar");
        var boshek = scn.GetLSCard("boshek");
        String text = "re-draw";
        PassUntil(scn, VirtualTableScenario.DS, source, text);
        if (byInterrupt) scn.DSPlayCard(source, text); else scn.DSUseCardAction(source, text);
        PassUntil(scn, VirtualTableScenario.LS, boshek, PROTECT);
        int pile = scn.GetLSForcePileCount();
        if (stop) scn.LSUseCardAction(boshek, PROTECT);
        for (int i = 0; i < 40 && scn.GetDSTotalDestiny() == 0 && scn.IsActiveBattle(); i++) Step(scn);
        assertEquals(stop ? pile - 1 : pile, scn.GetLSForcePileCount());
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void BoShekGrittySmugglerCancelsAttemptByInterruptToCancelAndRedrawDestiny() {
        assertEquals(5, DarkDestiny(true, true));
        assertEquals(3, DarkDestiny(true, false));
    }

    @Test
    public void BoShekGrittySmugglerCancelsAttemptByCardOnTableToCancelAndRedrawDestiny() {
        assertEquals(5, DarkDestiny(false, true));
        assertEquals(3, DarkDestiny(false, false));
    }

    @Test
    public void BoShekGrittySmugglerAddsThreeToPowerAndIsImmuneToAttritionLessThanThree() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("ywing"));
        int power = scn.GetPower(scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("boshek"));
        assertEquals(power + 3, scn.GetPower(scn.GetLSCard("ywing")));
        assertEquals(3, ImmunityOf(scn, scn.GetLSCard("boshek")), scn.epsilon);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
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
