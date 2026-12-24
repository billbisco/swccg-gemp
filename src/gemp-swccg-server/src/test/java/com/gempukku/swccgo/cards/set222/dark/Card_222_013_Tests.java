package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generators", "3_61"); // Hoth: Main Power Generators (1st Marker)
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("trooper1", "1_28");
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("target", "222_13");
                    put("blizzard2", "3_155"); // Blizzard 2
                    put("cannon", "3_158"); // AT-AT Cannon (same or adjacent site)
                    put("rangefinder", "3_95"); // Electro-Rangefinder
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("plains", "3_148"); // Hoth: Ice Plains (5th Marker)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TargetTheMainGeneratorStatsAreCorrect() {
        /**
         * Title: Target The Main Generator
         * Side: Dark
         * Type: Epic Event
         * Uniqueness: UNRESTRICTED
         * Destiny: 0
         * Icons: Epic Event, Hoth, Virtual Set 22
         * Set: Virtual Set 22
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("target").getBlueprint();

        assertEquals("Target The Main Generator", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (var site : new PhysicalCardImpl[]{scn.GetLSCard("generators"), scn.GetLSCard("trench"), scn.GetLSCard("perimeter"), scn.GetLSCard("ridge"), scn.GetDSCard("plains")})
            scn.MoveLocationToTable(site);
        return scn;
    }

    @Test
    public void TargetTheMainGeneratorDeploysOnIcePlains() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("target"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("target"));
        scn.DSChooseCard(scn.GetDSCard("plains"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("plains"), scn.GetDSCard("target")));
    }

    private VirtualTableScenario MoveBlizzardFromPlains(boolean opponentThere) {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSCard("plains"), scn.GetDSCard("target"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("blizzard2"));
        if (opponentThere) scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("trooper1"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSCard("blizzard2"), scn.GetLSCard("ridge"));
        return scn;
    }

    @Test
    public void TargetTheMainGeneratorMayFollowYourVehicleToAdjacentMarkerSite() {
        var scn = MoveBlizzardFromPlains(false);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("target"), "Follow");
        scn.DSUseCardAction(scn.GetDSCard("target"), "Follow");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("ridge"), scn.GetDSCard("target")));
    }

    @Test
    public void TargetTheMainGeneratorMayStayBehind() {
        var scn = MoveBlizzardFromPlains(false);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("target"), "Follow");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("plains"), scn.GetDSCard("target")));
    }

    @Test
    public void TargetTheMainGeneratorDoesNotFollowFromSiteYouDoNotControl() {
        var scn = MoveBlizzardFromPlains(true);
        for (int i = 0; i < 12 && !scn.AwaitingLSMovePhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("target"), "Follow"));
            Step(scn);
        }
        assertAtLocation(scn.GetLSCard("ridge"), scn.GetDSCard("blizzard2"));
    }

    @Test
    public void TargetTheMainGeneratorMayFollowOpponentsVehicleAway() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetLSCard("perimeter"), scn.GetDSCard("target"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("speeder"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard("speeder"), scn.GetLSCard("ridge"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetDSCard("target"), "Follow");
        scn.LSUseCardAction(scn.GetDSCard("target"), "Follow");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("ridge"), scn.GetDSCard("target")));
    }

    private VirtualTableScenario AtStartOfDeployPhase(PhysicalCardImpl site, VirtualTableScenario scn, String... equipment) {
        scn.AttachCardsTo(site, scn.GetDSCard("target"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("blizzard2"));
        scn.AttachCardsTo(scn.GetDSCard("blizzard2"), scn.GetDSCard(equipment[0]));
        if (equipment.length > 1) scn.AttachCardsTo(scn.GetDSCard(equipment[0]), scn.GetDSCard(equipment[1]));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private boolean AttemptOffered(PhysicalCardImpl site, VirtualTableScenario scn, String... equipment) {
        AtStartOfDeployPhase(site, scn, equipment);
        boolean offered = false;
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            offered |= Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("target"), "blow away");
            Step(scn);
        }
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("target"), "blow away"));
        return offered;
    }

    @Test
    public void TargetTheMainGeneratorMayFireAtThirdMarkerOrLowerWithinRange() {
        //test1: at the 2nd marker, next to the 1st; test2: not at the 3rd marker, out of range; test3: at the 3rd marker with a longer range
        //test4: not at the 4th marker
        var scn = Start();
        assertTrue(AttemptOffered(scn.GetLSCard("trench"), scn, "cannon")); //test1
        scn = Start();
        assertFalse(AttemptOffered(scn.GetLSCard("perimeter"), scn, "cannon")); //test2
        scn = Start();
        assertTrue(AttemptOffered(scn.GetLSCard("perimeter"), scn, "cannon", "rangefinder")); //test3
        scn = Start();
        assertFalse(AttemptOffered(scn.GetLSCard("ridge"), scn, "cannon", "rangefinder")); //test4
    }

    private boolean GeneratorsBlownAway(int destiny, boolean opponentAtTrench) {
        //controls the 2nd, 4th and 5th markers: 6 (one of them only occupied: 5)
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("st2"));
        if (opponentAtTrench) scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("trooper1"));
        AtStartOfDeployPhase(scn.GetLSCard("trench"), scn, "cannon");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("target"), "blow away");
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("target"), "blow away");
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        for (int i = 0; i < 40 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        return scn.GetLSCard("generators").isBlownAway();
    }

    @Test
    public void TargetTheMainGeneratorBlowsAwayGeneratorsWhenTotalIsMoreThanEight() {
        //test1: 3 + 6 = 9; test2: 2 + 6 = 8 is not enough; test3: occupied but not controlled counts 1: 3 + 5 = 8
        assertTrue(GeneratorsBlownAway(3, false)); //test1
        assertFalse(GeneratorsBlownAway(2, false)); //test2
        assertFalse(GeneratorsBlownAway(3, true)); //test3
        assertTrue(GeneratorsBlownAway(4, true));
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
