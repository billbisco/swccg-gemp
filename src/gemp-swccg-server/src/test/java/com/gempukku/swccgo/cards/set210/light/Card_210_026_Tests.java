package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "210_26");
                    put("poe", "204_8"); // Poe Dameron (Resistance pilot)
                    put("rey", "204_9");
                    put("finn", "204_6"); // Finn (no pilot)
                    put("luke", "1_19"); // (a pilot, not Resistance)
                    put("trooper", "1_28");
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("lightning", "9_136"); // Force Lightning
                    put("blizzard2", "3_155"); // Blizzard 2
                    put("trample", "3_138");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void V4XDSkiSpeederStatsAreCorrect() {
        /**
         * Title: V-4X-D Ski Speeder
         * Side: Light
         * Type: Vehicle
         * Subtype: COMBAT
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Deploy: 2
         * Power: 2
         * Maneuver: 5
         * Forfeit: 4
         * Icons: Vehicle, Episode Vii, Virtual Set 10
         * Keywords: Speeder
         * Set: Virtual Set 10
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("speeder").getBlueprint();

        assertEquals("V-4X-D Ski Speeder", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPEEDER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : new String[]{"trench", "perimeter", "ridge"}) scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("poe"));
        return scn;
    }

    @Test
    public void V4XDSkiSpeederMakesPilotsPowerZero() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("rey"));
        assertEquals(0, scn.GetPower(scn.GetLSCard("poe")), scn.epsilon);
        assertEquals(4, scn.GetPower(scn.GetLSCard("rey")), scn.epsilon);
    }

    @Test
    public void V4XDSkiSpeederHasLandspeedThreeAndRoomForOnePilot() {
        var scn = Start();
        assertEquals(3, scn.GetLSCard("speeder").getBlueprint().getLandspeed(), scn.epsilon);
        assertEquals(1, scn.GetLSCard("speeder").getBlueprint().getPilotCapacity());
        assertEquals(0, scn.GetLSCard("speeder").getBlueprint().getPassengerCapacity());
    }

    @Test
    public void V4XDSkiSpeederMatchesAnyResistancePilot() {
        var scn = Start();
        var matching = Filters.matchingVehicle(scn.GetLSCard("poe"));
        assertTrue(matching.accepts(scn.game(), scn.GetLSCard("speeder")));
        for (String other : new String[]{"finn", "luke"})
            assertFalse(Filters.matchingVehicle(scn.GetLSCard(other)).accepts(scn.game(), scn.GetLSCard("speeder")));
    }

    @Test
    public void V4XDSkiSpeederMayMoveAsReact() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("st1"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.DSInitiateBattle(scn.GetLSCard("ridge"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("speeder"), "react");
        scn.LSUseCardAction(scn.GetLSCard("speeder"), "react");
        scn.LSChooseCard(scn.GetLSCard("ridge"));
        for (int i = 0; i < 12 && !scn.IsParticipatingInBattle(scn.GetLSCard("speeder")); i++) { Step(scn); }
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("speeder")));
    }

    private boolean HitBySaber(int destiny, boolean useSpeeder) {
        //Poe's own defense value is 2, the speeder's 5
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("perimeter"));
        scn.PrepareDSDestiny(destiny);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("poe"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("speeder"), "defense value");
        if (useSpeeder) scn.LSUseCardAction(scn.GetLSCard("speeder"), "defense value");
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        return scn.GetLSCard("poe").isHit();
    }

    @Test
    public void V4XDSkiSpeederLetsPilotUseItsDefenseValueAgainstWeapon() {
        assertTrue(HitBySaber(4, false));
        assertFalse(HitBySaber(4, true));
        assertTrue(HitBySaber(6, true));
    }

    private boolean LostTo(String interrupt, boolean chooseEmperor, int destiny, boolean useSpeeder) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("emperor"), scn.GetDSCard("blizzard2"));
        scn.MoveCardsToDSHand(scn.GetDSCard(interrupt));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard(interrupt), chooseEmperor ? "LOST" : "");
        if (chooseEmperor) scn.DSChooseCard(scn.GetDSCard("emperor"));
        scn.DSChooseCard(scn.GetLSCard("poe"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("speeder"), "defense value");
        if (useSpeeder) scn.LSUseCardAction(scn.GetLSCard("speeder"), "defense value");
        for (int i = 0; i < 30 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        return scn.GetLSLostPileCount() > 0;
    }

    @Test
    public void V4XDSkiSpeederLetsPilotUseItsDefenseValueAgainstForceLightning() {
        //lost if destiny + 1 > defense value
        assertTrue(LostTo("lightning", true, 3, false));
        assertFalse(LostTo("lightning", true, 3, true));
        assertTrue(LostTo("lightning", true, 5, true));
    }

    @Test
    public void V4XDSkiSpeederLetsPilotUseItsDefenseValueAgainstTrample() {
        //lost if destiny > ability (or the speeder's defense value)
        assertTrue(LostTo("trample", false, 4, false));
        assertFalse(LostTo("trample", false, 4, true));
        assertTrue(LostTo("trample", false, 6, true));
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
