package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pod", "201_12");
                    put("savrip", "1_55"); // Mantellian Savrip (a dejarik)
                    put("board", "2_63"); // Dejarik Hologameboard (a holosite)
                    put("other", "1_146");
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (power 5)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("duel", "1_271");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EscapePodStatsAreCorrect() {
        /**
         * Title: Escape Pod
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNRESTRICTED
         * Destiny: 6
         * Icons: Interrupt, Virtual Set 1
         * Set: Virtual Set 1
         * Lore: Capital starships have emergency escape pods. Equipped with food, water, flares, medpacs, hunting blaster and tracking beacon (R2-D2 deactivated this one's beacon).
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("pod").getBlueprint();

        assertEquals("Escape Pod", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("Capital starships have emergency escape pods. Equipped with food, water, flares, medpacs, hunting blaster and tracking beacon (R2-D2 deactivated this one's beacon).", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario UploadPhase(int force) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("pod"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("savrip"), scn.GetLSCard("other"));
        return scn;
    }

    @Test
    public void EscapePodUsesOneForceToTakeDejarikIntoHand() {
        var scn = UploadPhase(1);
        scn.LSPlayCard(scn.GetLSCard("pod"), "Take dejarik");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "savrip"));
        assertTrue(LSOnlySees(scn, "other"));
        scn.LSChooseCard(scn.GetLSCard("savrip"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("savrip"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("pod"));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void EscapePodMayNotTakeDejarikWithoutForce() {
        var scn = UploadPhase(0);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("pod"), "Take dejarik"));
    }

    private VirtualTableScenario AfterDuel(boolean play) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("duel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pod"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DSPlayCard(scn.GetDSCard("duel"));
        scn.DSChooseCard(scn.GetLSCard("obiwan"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        for (int i = 0; i < 30 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("pod"), "Lost Pile"); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("pod"), "Lost Pile"));
        if (play) scn.LSPlayCard(scn.GetLSCard("pod"), "Lost Pile");
        else scn.LSPass();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void EscapePodPlacesCharacterAboutToBePlacedOutOfPlayByOpponentInLostPileInstead() {
        var scn = AfterDuel(true);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("obiwan"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("pod"));
        scn = AfterDuel(false);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obiwan"));
        assertInHand(scn.GetLSCard("pod"));
    }

    private VirtualTableScenario DrainAt(boolean holosite) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("board"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pod"));
        scn.MoveCardsToLocation(holosite ? scn.GetLSCard("board") : scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(holosite ? scn.GetLSCard("board") : scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void EscapePodCancelsForceDrainAtHolositeOnly() {
        var scn = DrainAt(true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("pod"), "Cancel Force drain");
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("pod"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost, scn.GetLSLostPileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("pod"));
        scn = DrainAt(false);
        for (int i = 0; i < 20 && scn.IsActiveForceDrain(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("pod"), "Cancel Force drain"));
            Step(scn);
        }
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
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
