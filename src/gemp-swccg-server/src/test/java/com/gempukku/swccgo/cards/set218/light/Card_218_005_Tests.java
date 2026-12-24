package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leadership", "218_5");
                    put("ackbar", "203_1"); // Admiral Ackbar
                    put("raddus", "209_1"); // Admiral Raddus
                    put("dodonna", "1_10"); // General Dodonna
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("cruiser", "107_1"); // Mon Calamari Star Cruiser
                    put("tibrin", "6_87"); // Tibrin
                    put("cantina", "1_128"); // Tatooine: Cantina
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "200_82"); // Grand Moff Tarkin (may add one battle destiny)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("darkcantina", "1_290"); // Tatooine: Cantina
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RebelLeadershipCriticalErrorRevealedStatsAreCorrect() {
        /**
         * Title: Rebel Leadership & Critical Error Revealed
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 18
         * Set: Virtual Set 18
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("leadership").getBlueprint();

        assertEquals("Rebel Leadership & Critical Error Revealed", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void RebelLeadershipTakesAdmiralOrGeneralIntoHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("ackbar"), scn.GetLSCard("dodonna"), scn.GetLSCard("leia"));
        scn.LSPlayCard(scn.GetLSCard("leadership"), "Take card into hand");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "ackbar"));
        assertTrue(LSMayChoose(scn, "dodonna"));
        assertTrue(LSOnlySees(scn, "leia"));
        scn.LSChooseCard(scn.GetLSCard("dodonna"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("dodonna"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("leadership"));
    }

    private VirtualTableScenario SiteBattle(String... light) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("tarkin"), "Add one battle destiny");
        scn.PassAllResponses();
        return scn;
    }

    private VirtualTableScenario SystemBattle(String pilot) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"), scn.GetLSCard("cruiser"));
        scn.BoardAsPilot(scn.GetLSCard("cruiser"), scn.GetLSCard(pilot));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        scn.DSPass();
        return scn;
    }

    @Test
    public void RebelLeadershipLimitsOpponentToOneBattleDestinyWithYourGeneralAtSiteOrAdmiralAtSystem() {
        //test1: a general at a site; test2: an admiral at a site or a general at a system does not count; test3: an admiral at a system
        var scn = SiteBattle("dodonna", "luke");
        assertEquals(2, scn.GetDSBattleDestinyCount());
        scn.LSPlayCard(scn.GetLSCard("leadership"), "Limit opponent");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyLimit()); //test1
        scn = SiteBattle("ackbar", "luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Limit opponent")); //test2
        scn = SystemBattle("dodonna");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Limit opponent"));
        scn = SystemBattle("ackbar");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Limit opponent")); //test3
        scn = SystemBattle("raddus");
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Limit opponent"));
    }

    private int TotalDestinyAfterDrawing(VirtualTableScenario scn) {
        scn.LSPlayCard(scn.GetLSCard("leadership"), "Limit opponent");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareLSDestiny(3);
        for (int i = 0; i < 40 && scn.GetLSTotalDestiny() == 0; i++) Step(scn);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void RebelLeadershipAddsOneToYourTotalBattleDestinyIfAckbarOrLeiaInBattle() {
        assertEquals(3, TotalDestinyAfterDrawing(SiteBattle("dodonna", "luke")));
        assertEquals(4, TotalDestinyAfterDrawing(SiteBattle("dodonna", "luke", "leia")));
    }

    @Test
    public void RebelLeadershipRaisesYourConvertedLocationToTheTopAsUsedInterrupt() {
        //test1: your location, converted by opponent; test2: it is on top again; test3: the card is only a Used Interrupt
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToDSHand(scn.GetDSCard("darkcantina"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("darkcantina"));
        scn.PassAllResponses();
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetLSCard("cantina"));
        scn.LSPlayCard(scn.GetLSCard("leadership"), "Raise");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetDSCard("darkcantina")); //test1
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("cantina")); //test2
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("darkcantina"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("leadership")); //test3
    }

    @Test
    public void RebelLeadershipRaisesNothingWithoutConvertedLocation() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("leadership"), "Raise"));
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
