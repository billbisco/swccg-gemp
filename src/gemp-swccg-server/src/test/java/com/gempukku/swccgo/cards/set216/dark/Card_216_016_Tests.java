package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scarif", "209_24"); // Scarif: Beach
                    put("ben", "15_9"); // Old Ben Kenobi
                }},
                new HashMap<>() {{
                    put("center", "216_16");
                    put("krennic", "207_20"); // Director Orson Krennic
                    put("beach", "216_14"); // Scarif: Beach
                    put("other", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ScarifCommandCenterStatsAreCorrect() {
        /**
         * Title: Scarif: Command Center
         * Side: Dark
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Icons: Dark Force x2, Light Force x1, Interior Site, Planet, Scomp Link, Virtual Set 16
         * Set: Virtual Set 16
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("center").getBlueprint();

        assertEquals("Scarif: Command Center", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("center"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("center"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("center"));
        return scn;
    }

    @Test
    public void ScarifCommandCenterDarkSideDeploysKrennicHereFromReserveDeck() {
        var scn = Table();
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("center"), "Deploy Krennic"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("krennic"), scn.GetDSCard("other"));
        scn.DSUseCardAction(scn.GetDSCard("center"), "Deploy Krennic");
        assertTrue(DSMayChoose(scn, "krennic"));
        assertTrue(DSOnlySees(scn, "other"));
        scn.DSChooseCard(scn.GetDSCard("krennic"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("center"), scn.GetDSCard("krennic"));
    }

    private VirtualTableScenario AfterDrain(boolean light, boolean here, boolean converted) {
        var scn = Table();
        scn.MoveLocationToTable(scn.GetDSCard("beach"));
        if (converted) scn.MoveLocationToTable(scn.GetLSCard("scarif"));
        scn.MoveCardsToLocation(here ? scn.GetDSCard("center") : scn.GetDSStartingLocation(), light ? scn.GetLSCard("ben") : scn.GetDSCard("vader"));
        if (light) scn.SkipToLSTurn(Phase.CONTROL);
        else scn.SkipToPhase(Phase.CONTROL);
        if (light) scn.LSForceDrainAt(here ? scn.GetDSCard("center") : scn.GetDSStartingLocation());
        else scn.DSForceDrainAt(here ? scn.GetDSCard("center") : scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !Offered(scn, light ? VirtualTableScenario.LS : VirtualTableScenario.DS, scn.GetDSCard("center"), "Raise"); i++) {
            if (scn.GetCurrentPhase() == Phase.CONTROL && scn.DecisionAvailable(light ? VirtualTableScenario.DS : VirtualTableScenario.LS, "Choose Control action")) break;
            Step(scn);
        }
        return scn;
    }

    @Test
    public void ScarifCommandCenterPlayerWhoJustDrainedHereMayRaiseConvertedScarifLocation() {
        for (boolean light : new boolean[]{true, false}) {
            var scn = AfterDrain(light, true, true);
            assertTrue(scn.GetLSCard("scarif").getZone().isInPlay());
            assertFalse(scn.GetDSCard("beach").getZone() == Zone.LOCATIONS);
            if (light) scn.LSUseCardAction(scn.GetDSCard("center"), "Raise");
            else scn.DSUseCardAction(scn.GetDSCard("center"), "Raise");
            if (light) scn.LSChooseCard(scn.GetLSCard("scarif"));
            else scn.DSChooseCard(scn.GetLSCard("scarif"));
            scn.PassAllResponses();
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("beach"));
            assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetLSCard("scarif"));
        }
    }

    @Test
    public void ScarifCommandCenterRaisesNothingAfterDrainElsewhereOrWithoutConvertedLocation() {
        var scn = AfterDrain(true, false, true);
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetDSCard("center"), "Raise"));
        scn = AfterDrain(true, true, false);
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetDSCard("center"), "Raise"));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
}
