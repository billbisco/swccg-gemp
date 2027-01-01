package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa (a spy)
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("hobbie", "3_5");
                    put("sense", "1_109");
                    put("dodge", "5_45"); // Dodge
                    put("handle", "207_13"); // I Think I Can Handle Myself
                    put("falcon", "1_143"); // Millennium Falcon
                    put("xwing", "1_146");
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("comscan", "221_13");
                    put("st1", "1_194");
                    put("rifle", "1_312");
                    put("tie", "1_304");
                    put("spyDS", "1_163"); // 5D6-RA-7 (a spy)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ComScanDetectionStatsAreCorrect() {
        /**
         * Title: ComScan Detection
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Interrupt, Hoth, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: The Imperial Navy boasts the best communications network in the galaxy. Sophisticated control technology allows the Empire to dispatch armed forces without delay.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("comscan").getBlueprint();

        assertEquals("ComScan Detection", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("The Imperial Navy boasts the best communications network in the galaxy. Sophisticated control technology allows the Empire to dispatch armed forces without delay.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("comscan"));
        return scn;
    }

    @Test
    public void ComScanDetectionMakesOpponentsSpyLostAtSiteYouControl() {
        //test1: opponent's undercover spy at a site you control is lost
        //test2: your own spy may not be targeted; test3: Sense may not be played against it
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("st1"), scn.GetDSCard("spyDS"));
        scn.MakeCardGoUndercover(scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("comscan"), "Make spy lost");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("spyDS"))); //test2
        scn.DSChooseCard(scn.GetLSCard("leia"));
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("sense"), "")); //test3
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("leia")); //test1
        assertInZone(Zone.USED_PILE, scn.GetDSCard("comscan"));
    }

    @Test
    public void ComScanDetectionMayNotTargetSpyElsewhereOrDuringOpponentsTurn() {
        //test1: spy at a site you only occupy; test2: a character that is no spy; test3: during opponent's turn
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("comscan"), "Make spy lost")); //test1
        scn.MakeCardGoUndercover(scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("comscan"), "Make spy lost")); //test3
        scn.MoveCardsToLSHand(scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("comscan"), "Make spy lost")); //test2
    }

    @Test
    public void ComScanDetectionCancelsForceDrainInitiatedByLoneFalconOnly() {
        for (String ships : new String[]{"falcon", "falcon xwing", "xwing"}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
            for (String ship : ships.split(" ")) scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship));
            scn.BoardAsPilot(scn.GetLSCard(ships.split(" ")[0]), scn.GetLSCard("luke"));
            if (ships.contains(" ")) scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("hobbie"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(scn.GetLSCard("tibrin"));
            boolean offered = Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("comscan"), "Cancel Force drain");
            assertEquals(ships.equals("falcon"), offered);
            if (offered) {
                scn.DSPlayCard(scn.GetDSCard("comscan"), "Cancel Force drain");
                scn.PassAllResponses();
                assertFalse(scn.IsActiveForceDrain());
                assertFalse(scn.AwaitingDSForceLossPayment());
            }
        }
    }

    @Test
    public void ComScanDetectionStopsStarshipWeaponFromFiringThisTurn() {
        //test1: the weapon may not fire this turn; test2: it may next turn; test3: a character weapon may not be targeted
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("comscan"))); //test3
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("comscan"), "starship weapon");
        scn.DSChooseCard(scn.GetLSCard("torpedoes"));
        scn.PassAllResponses();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tibrin"));
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("torpedoes"), "Fire")); //test1
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        scn.LSActivateForceCheat(4);
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("tibrin"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("torpedoes"), "Fire")); //test2
    }

    @Test
    public void ComScanDetectionCancelsDodge() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("dodge"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        scn.DSUseCardAction(scn.GetDSCard("rifle"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("dodge"), "");
        scn.LSPlayCard(scn.GetLSCard("dodge"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("comscan"), "Cancel Dodge");
        scn.DSPlayCard(scn.GetDSCard("comscan"), "Cancel Dodge");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("dodge"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("comscan"));
    }

    @Test
    public void ComScanDetectionCancelsIThinkICanHandleMyself() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("handle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("handle"), "");
        scn.LSPlayCard(scn.GetLSCard("handle"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("comscan"), "Cancel I Think I Can Handle Myself");
        scn.DSPlayCard(scn.GetDSCard("comscan"), "Cancel I Think I Can Handle Myself");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("handle"));
        assertEquals(1, scn.GetForceDrainTotal());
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
