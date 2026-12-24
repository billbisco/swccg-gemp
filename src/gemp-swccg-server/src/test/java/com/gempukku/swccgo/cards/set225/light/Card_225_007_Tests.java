package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("error", "225_7");
                    put("blount", "9_21"); // Lieutenant Blount
                    put("orrimaarko", "8_23");
                    put("chewie", "8_2"); // Chewbacca Of Kashyyyk ([Endor])
                    put("chewbacca", "2_3");
                    put("corvette", "1_140");
                    put("tibrin", "6_87");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("hunting", "213_15"); // There Are Many Hunting You Now
                    put("rumors", "223_19"); // Ominous Rumors
                    put("motti", "1_164");
                    put("storm", "1_194");
                    put("destroyer", "1_302");
                    put("sense", "1_267");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CriticalErrorRevealedStatsAreCorrect() {
        /**
         * Title: Critical Error Revealed
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Death Star Ii, Virtual Set 25
         * Keywords: Hologram
         * Set: Virtual Set 25
         * Lore: Hologram technology allows efficient communication of complex intelligence during war room briefings.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("error").getBlueprint();

        assertEquals("Critical Error Revealed", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Hologram technology allows efficient communication of complex intelligence during war room briefings.", card.getLore());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void CriticalErrorRevealedSuspendsThereAreManyHuntingYouNowForRemainderOfTurn() {
        //test1: suspended; test2: back next turn; test3: Used Interrupt
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("hunting"));
        scn.MoveCardsToLSHand(scn.GetLSCard("error"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("error"), "Suspend");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("hunting"));
        Settle(scn);
        assertTrue(scn.GetDSCard("hunting").isSuspended()); //test1
        assertInZone(Zone.USED_PILE, scn.GetLSCard("error")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertFalse(scn.GetDSCard("hunting").isSuspended()); //test2
    }

    @Test
    public void CriticalErrorRevealedSuspendsOminousRumors() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("error"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("error"), "Suspend"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("rumors"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("error"), "Suspend"));
    }

    @Test
    public void CriticalErrorRevealedTakesBlountOrrimaarkoOrEndorChewieIntoHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("error"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("blount"), scn.GetLSCard("orrimaarko"), scn.GetLSCard("chewie"), scn.GetLSCard("chewbacca"));
        scn.LSPlayCard(scn.GetLSCard("error"), "Take");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "blount"); i++) Step(scn);
        assertTrue(LSMayChoose(scn, "orrimaarko"));
        assertTrue(LSMayChoose(scn, "chewie"));
        assertTrue(LSOnlySees(scn, "chewbacca"));
        scn.LSChooseCard(scn.GetLSCard("chewie"));
        Settle(scn);
        assertInHand(scn.GetLSCard("chewie"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("error"));
    }

    private VirtualTableScenario Battle(boolean passenger) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"), scn.GetLSCard("corvette"));
        if (passenger) scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("motti"));
        else scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("motti"));
        scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("error"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("error"), "Exclude"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        return scn;
    }

    @Test
    public void CriticalErrorRevealedLosesOneForceToExcludeOpponentsPassengerFromBattle() {
        //test1: only the opponent's passenger; test2: 1 Force; test3: excluded; test4: placed out of play
        var scn = Battle(true);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("error"), "Exclude");
        for (int i = 0; i < 20 && scn.IsParticipatingInBattle(scn.GetDSCard("motti")); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("motti"))) {
                assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke"))); //test1
                scn.LSChooseCard(scn.GetDSCard("motti"));
            } else Step(scn);
        }
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("motti"))); //test3
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("destroyer")));
        Settle(scn);
        assertEquals(lost + 1, scn.GetLSLostPileCount()); //test2
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("error").getZone()); //test4
    }

    @Test
    public void CriticalErrorRevealedMayNotExcludePilot() {
        var scn = Battle(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("error"), "Exclude"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
}
