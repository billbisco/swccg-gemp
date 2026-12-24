package com.gempukku.swccgo.cards.set601.light;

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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_601_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hear", "601_45");
                    put("grabber", "12_37"); // A Tragedy Has Occurred ('grabber')
                    put("card1", "1_72");
                    put("effect", "200_35");
                    put("shield", "13_3");
                    put("otherShield", "13_10");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("vader", "1_168");
                    put("fett", "5_91"); // Boba Fett
                    put("counter", "1_238"); // Counter Assault
                    put("fire", "601_198"); // Defensive Fire ([Virtual Block 2])
                    put("fireOld", "4_140"); // Defensive Fire
                    put("hidden", "6_154"); // Hidden Weapons
                    put("wookiee", "3_127"); // I'd Just As Soon Kiss A Wookiee
                    put("overload", "1_263"); // Overload
                    put("cease", "14_101"); // Cease Fire!
                    put("st1", "1_194");
                    put("r3site", "13_76"); // Naboo: Theed Palace Generator ([Reflections III] site)
                    put("rifle", "1_312"); // Blaster Rifle
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HearMeBabyHoldTogetherStatsAreCorrect() {
        /**
         * Title: Hear Me Baby, Hold Together
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, Legacy Block 4
         * Set: Legacy
         * Lore: Smuggler and Rebel starships use black market armor plating and deflector shields to withstand enemy fire. Expensive but life-saving modifications.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("hear").getBlueprint();

        assertEquals("Hear Me Baby, Hold Together", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Smuggler and Rebel starships use black market armor plating and deflector shields to withstand enemy fire. Expensive but life-saving modifications.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("hear"));
        return scn;
    }

    @Test
    public void HearMeBabyHoldTogetherTakesGrabberIntoHand() {
        var scn = Start();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card1"), scn.GetLSCard("grabber"));
        scn.LSPlayCard(scn.GetLSCard("hear"), "grabber");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("grabber")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("card1")));
        scn.LSChooseCard(scn.GetLSCard("grabber"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("grabber"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("hear"));
    }

    private boolean SenseOffered(String mode) {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("effect"), scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("hear"), mode);
        if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("shield"))) scn.LSChooseCard(scn.GetLSCard("shield"));
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sense"), "",
                () -> scn.GetLSCard("hear").getZone() == Zone.USED_PILE || mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("grabber")));
    }

    @Test
    public void HearMeBabyHoldTogetherIsImmuneToSenseOnlyWhenTakingGrabber() {
        assertFalse(SenseOffered("grabber"));
        assertTrue(SenseOffered("Defensive Shield"));
    }

    @Test
    public void HearMeBabyHoldTogetherPlaysDefensiveShieldFromUnderYourStartingEffect() {
        var scn = Start();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("hear"), "Defensive Shield"));
        scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("effect"), scn.GetLSCard("shield"), scn.GetLSCard("otherShield"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("hear"), "Defensive Shield");
        scn.LSChooseCard(scn.GetLSCard("shield"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("shield"));
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetLSCard("otherShield"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("hear"));
    }

    private void ChooseOrStep(VirtualTableScenario scn, PhysicalCardImpl... targets) {
        for (var target : targets) {
            if (mayChoose(scn, VirtualTableScenario.DS, target)) {
                scn.DSChooseCard(target);
                return;
            }
        }
        Step(scn);
    }

    /** Dark Side plays the named Interrupt in a battle that Light Side initiated; returns the scenario at Light Side's response, or null if there is none. */
    private VirtualTableScenario CancelOffered(String interrupt, String siteName) {
        var scn = Start();
        var site = siteName == null ? scn.GetDSStartingLocation() : scn.GetDSCard(siteName);
        if (siteName != null) scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard("st1"), scn.GetDSCard("fett"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard(interrupt));
        scn.SkipToLSTurn();
        scn.DSActivateForceCheat(6);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard(interrupt), "");
        scn.DSPlayCard(scn.GetDSCard(interrupt));
        for (int i = 0; i < 12 && scn.GetDSCard(interrupt).getZone() != Zone.LOST_PILE && scn.GetDSCard(interrupt).getZone() != Zone.USED_PILE; i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("hear"), "Cancel")) return scn;
            ChooseOrStep(scn, scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetLSCard("blaster"), scn.GetDSCard("st1"));
        }
        return null;
    }

    private void IsCanceled(String interrupt) {
        var scn = CancelOffered(interrupt, null);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("hear"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard(interrupt));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("hear"));
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void HearMeBabyHoldTogetherCancelsHiddenWeapons() {
        IsCanceled("hidden");
    }

    @Test
    public void HearMeBabyHoldTogetherCancelsOverload() {
        IsCanceled("overload");
    }

    @Test
    public void HearMeBabyHoldTogetherLosesOneForceToCancelCeaseFire() {
        var scn = CancelOffered("cease", null);
        scn.LSPlayCard(scn.GetLSCard("hear"), "Cancel");
        for (int i = 0; i < 6 && !scn.AwaitingLSForceLossPayment(); i++) Step(scn);
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("cease"));
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void HearMeBabyHoldTogetherMayNotCancelCeaseFireAtReflectionsIIISite() {
        assertNull(CancelOffered("cease", "r3site"));
    }

    @Test
    public void HearMeBabyHoldTogetherCancelsOnlyVirtualBlock2DefensiveFire() {
        //test1: [Virtual Block 2]; test2: the original
        var scn = GetScenario();
        scn.StartGame();
        for (String fire : new String[]{"fire", "fireOld"}) {
            scn = Start();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"), scn.GetDSCard("fett"));
            scn.AttachCardsTo(scn.GetDSCard("fett"), scn.GetDSCard("rifle"));
            scn.MoveCardsToDSHand(scn.GetDSCard(fire));
            scn.MoveCardsToLSHand(scn.GetLSCard("card1"));
            scn.SkipToLSTurn();
            scn.DSActivateForceCheat(6);
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard(fire), "");
            scn.DSPlayCard(scn.GetDSCard(fire));
            boolean offered = false;
            for (int i = 0; i < 8 && scn.GetDSCard(fire).getZone() != Zone.USED_PILE; i++) {
                offered |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("hear"), "Cancel");
                ChooseOrStep(scn, scn.GetDSCard("rifle"), scn.GetLSCard("luke"));
            }
            assertEquals(fire.equals("fire"), offered);
        }
    }

    @Test
    public void HearMeBabyHoldTogetherCancelsIdJustAsSoonKissAWookiee() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wookiee"));
        scn.SkipToLSTurn();
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("trooper2"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("wookiee"), "");
        scn.DSPlayCard(scn.GetDSCard("wookiee"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("hear"), "Cancel");
        scn.LSPlayCard(scn.GetLSCard("hear"), "Cancel");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper2"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("wookiee"));
    }

    @Test
    public void HearMeBabyHoldTogetherCancelsCounterAssault() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("counter"));
        scn.SkipToLSTurn();
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("counter"), "");
        scn.DSPlayCard(scn.GetDSCard("counter"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("hear"), "Cancel");
        scn.LSPlayCard(scn.GetLSCard("hear"), "Cancel");
        PassUntilDrainPaid(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("counter"));
        assertEquals(0, scn.GetLSLostPileCount());
    }

    private void PassUntilDrainPaid(VirtualTableScenario scn) {
        int before = scn.GetDSLostPileCount();
        boolean paid = false;
        for (int i = 0; i < 20 && !paid; i++) {
            paid = scn.AwaitingDSForceLossPayment();
            Step(scn);
        }
        assertTrue(paid);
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
