package com.gempukku.swccgo.cards.set601.light;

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

public class Card_601_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pod", "601_43");
                    put("slug", "1_53"); // K'lor'slug (dejarik)
                    put("help", "1_86"); // Help Me Obi-Wan Kenobi (hologram)
                    put("holosite", "2_63"); // Dejarik Hologameboard (holosite)
                    put("stew", "1_72"); // Beru Stew
                    put("jarjar", "11_4"); // Jar Jar Binks
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("sebulba", "11_62"); // Sebulba (may place Jar Jar out of play)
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
         * Icons: Interrupt, Legacy Block 1
         * Set: Virtual Block 1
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
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void EscapePodTakesDejarikHologramOrHolositeIntoHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("pod"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("slug"), scn.GetLSCard("help"), scn.GetLSCard("holosite"), scn.GetLSCard("stew"));
        scn.LSPlayCard(scn.GetLSCard("pod"), "into hand");
        scn.PassAllResponses();
        for (String name : List.of("slug", "help", "holosite")) assertTrue(LSMayChoose(scn, name));
        assertTrue(LSOnlySees(scn, "stew"));
        scn.LSChooseCard(scn.GetLSCard("help"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("help"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("pod"));
    }

    private VirtualTableScenario Drain(boolean holosite) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("holosite"));
        var site = holosite ? scn.GetLSCard("holosite") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pod"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return scn;
    }

    @Test
    public void EscapePodCancelsForceDrainAtHolosite() {
        var scn = Drain(true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("pod"), "Cancel Force drain");
        scn.LSPlayCard(scn.GetLSCard("pod"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("pod"));
    }

    @Test
    public void EscapePodDoesNotCancelForceDrainElsewhere() {
        var scn = Drain(false);
        for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("pod"), ""));
            Step(scn);
        }
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    private VirtualTableScenario PlacingJarJarOutOfPlay() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sebulba"), scn.GetLSCard("jarjar"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pod"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.DSUseCardAction(scn.GetDSCard("sebulba"), "out of play");
        scn.DSChooseCard(scn.GetLSCard("jarjar"));
        return scn;
    }

    @Test
    public void EscapePodPlacesYourCharacterInLostPileInsteadOfOutOfPlay() {
        var scn = PlacingJarJarOutOfPlay();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("pod"), "in Lost Pile");
        scn.LSPlayCard(scn.GetLSCard("pod"), "in Lost Pile");
        for (int i = 0; i < 12 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("jarjar"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("pod"));
    }

    @Test
    public void EscapePodMayBeKeptAndCharacterGoesOutOfPlay() {
        var scn = PlacingJarJarOutOfPlay();
        for (int i = 0; i < 12 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("jarjar"));
        assertInHand(scn.GetLSCard("pod"));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
