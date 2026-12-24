package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("walkway", "5_80"); // Cloud City: Guest Quarters
                    put("wolfman", "1_30"); // Shistavanen Wolfman (may move to an adjacent site as a 'react')
                    put("luke", "1_19");
                    put("alternatives", "2_44"); // Alternatives To Fighting
                    put("hit", "7_92"); // Hit And Run
                    put("xwing", "1_146");
                    put("yavin4", "1_135");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("canady", "225_13");
                    put("finalizer", "204_54"); // Finalizer ([First Order] starship)
                    put("fulminatrix", "225_20"); // Fulminatrix
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CaptainModenCanadyStatsAreCorrect() {
        /**
         * Title: Captain Moden Canady
         * Side: Dark
         * Type: First Order
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: First Order, Episode Vii, Pilot, Virtual Set 25
         * Keywords: Captain, Leader
         * Set: Virtual Set 25
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("canady").getBlueprint();

        assertEquals("Captain Moden Canady", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin4"));
        return scn;
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void Piloting(String ship, int armorBonus, float immunityBonus, Float immunity) {
        var scn = Start();
        var starship = scn.GetDSCard(ship);
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), starship);
        int power = scn.GetPower(starship);
        int armor = scn.GetArmor(starship);
        float before = ImmunityOf(scn, starship);
        scn.BoardAsPilot(starship, scn.GetDSCard("canady"));
        assertEquals(power + 2, scn.GetPower(starship));
        assertEquals(armor + armorBonus, scn.GetArmor(starship));
        assertEquals(immunity != null ? immunity : before + immunityBonus, ImmunityOf(scn, starship), scn.epsilon);
    }

    @Test
    public void CaptainModenCanadyPilotingFirstOrderStarshipAddsArmorAndImmunity() {
        Piloting("finalizer", 1, 1, null);
    }

    @Test
    public void CaptainModenCanadyPilotingFulminatrixAddsTwoArmorAndImmunityLessThanSix() {
        Piloting("fulminatrix", 2, 0, 6f);
    }

    @Test
    public void CaptainModenCanadyPilotingOtherStarshipAddsOnlyPower() {
        Piloting("destroyer", 0, 0, null);
    }

    @Test
    public void CaptainModenCanadyAboardAsPassengerAddsNothing() {
        var scn = Start();
        var starship = scn.GetDSCard("finalizer");
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), starship);
        int power = scn.GetPower(starship);
        int armor = scn.GetArmor(starship);
        scn.BoardAsPassenger(starship, scn.GetDSCard("canady"));
        assertEquals(power, scn.GetPower(starship));
        assertEquals(armor, scn.GetArmor(starship));
    }

    private boolean ReactOffered(boolean canadyInBattle, boolean forceDrain) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(scn.GetLSCard("walkway"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("st1"));
        if (!forceDrain) scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(canadyInBattle ? site : scn.GetDSStartingLocation(), scn.GetDSCard("canady"));
        scn.MoveCardsToLocation(scn.GetLSCard("walkway"), scn.GetLSCard("wolfman"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(forceDrain ? Phase.CONTROL : Phase.BATTLE);
        if (forceDrain) scn.DSForceDrainAt(site);
        else scn.DSInitiateBattle(site);
        boolean offered = false;
        for (int i = 0; i < 4 && !scn.AwaitingDSWeaponsSegmentActions() && !scn.AwaitingLSForceLossPayment(); i++) {
            offered |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("wolfman"), "react");
            Step(scn);
        }
        return offered;
    }

    @Test
    public void CaptainModenCanadyStopsOpponentsReactsToHisBattle() {
        assertFalse(ReactOffered(true, false));
        assertTrue(ReactOffered(false, false));
    }

    @Test
    public void CaptainModenCanadyDoesNotStopReactToForceDrain() {
        assertTrue(ReactOffered(false, true));
        assertTrue(ReactOffered(true, true));
    }

    private boolean InterruptIsCanceled(String interrupt, boolean canadyInBattle) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("finalizer"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        if (canadyInBattle) scn.BoardAsPilot(scn.GetDSCard("finalizer"), scn.GetDSCard("canady"));
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("canady"));
        scn.MoveCardsToLSHand(scn.GetLSCard(interrupt));
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tibrin"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard(interrupt), "");
        scn.LSPlayCard(scn.GetLSCard(interrupt));
        scn.PassAllResponses();
        if (interrupt.equals("alternatives")) return scn.IsActiveBattle();
        return scn.CardsAtLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
    }

    @Test
    public void CaptainModenCanadyCancelsAlternativesToFightingDuringHisBattle() {
        assertTrue(InterruptIsCanceled("alternatives", true));
        assertFalse(InterruptIsCanceled("alternatives", false));
    }

    @Test
    public void CaptainModenCanadyCancelsHitAndRunDuringHisBattle() {
        assertTrue(InterruptIsCanceled("hit", true));
        assertFalse(InterruptIsCanceled("hit", false));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
