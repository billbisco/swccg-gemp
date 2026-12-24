package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("room", "223_36");
                    put("threepio", "215_3"); // C-3PO ([Set 15])
                    put("oldthreepio", "1_5"); // C-3PO (not [Set 15])
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("bolt", "1_205"); // Restraining Bolt
                    put("ig88", "109_11"); // IG-88 With Riot Gun (captures)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarDockingControlRoom327StatsAreCorrect() {
        /**
         * Title: Death Star: Docking Control Room 327
         * Side: Light
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Icons: Light Force, Dark Force, Interior Site, Mobile, Scomp Link, Virtual Set 23
         * Set: Virtual Set 23
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("room").getBlueprint();

        assertEquals("Death Star: Docking Control Room 327", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_23);
        }});
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table(String... light) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("room"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetLSCard("room"), scn.GetLSCard(name));
        return scn;
    }

    @Test
    public void DockingControlRoom327DeploysSetFifteenThreepioHereFromReserveDeck() {
        //test1: only the [Set 15] one; test2: here
        var scn = Table();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("threepio"), scn.GetLSCard("oldthreepio"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("threepio"), scn.GetLSCard("oldthreepio"));
        scn.LSUseCardAction(scn.GetLSCard("room"), "C-3PO");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "threepio")); //test1
        assertTrue(LSOnlySees(scn, "oldthreepio"));
        scn.LSChooseCard(scn.GetLSCard("threepio"));
        for (int i = 0; i < 10 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetLSCard("room"), scn.GetLSCard("threepio")); //test2
    }

    private VirtualTableScenario CaptureAttempt(String site) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("ig88"), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard(site));
        scn.DSUseCardAction(scn.GetDSCard("ig88"), "Fire");
        return scn;
    }

    @Test
    public void DockingControlRoom327PreventsCaptureOfLukeHere() {
        var scn = CaptureAttempt("room");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
    }

    @Test
    public void DockingControlRoom327LetsLukeBeCapturedElsewhere() {
        var scn = CaptureAttempt("starting-location");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetLSCard("luke")));
    }

    @Test
    public void DockingControlRoom327CancelsRestrainingBoltHereOnly() {
        //test1: on a droid that comes here; test2: a droid elsewhere keeps it
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("threepio"));
        scn.AttachCardsTo(scn.GetLSCard("threepio"), scn.GetDSCard("bolt"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("threepio"), scn.GetDSCard("bolt"))); //test2
        var here = Table("threepio");
        here.AttachCardsTo(here.GetLSCard("threepio"), here.GetDSCard("bolt"));
        for (int i = 0; i < 12 && here.GetCurrentPhase() == Phase.ACTIVATE; i++) Step(here);
        assertInZone(Zone.LOST_PILE, here.GetDSCard("bolt")); //test1
    }

    @Test
    public void DockingControlRoom327CancelsRestrainingBoltBeingDeployedHere() {
        var scn = Table("threepio");
        scn.MoveCardsToDSHand(scn.GetDSCard("bolt"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("bolt"));
        scn.DSChooseCard(scn.GetLSCard("threepio"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("bolt"));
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
}
