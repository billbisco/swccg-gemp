package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "200_5"); // Chewie (V)
                    put("falcon", "1_143"); // Millennium Falcon
                    put("ship", "9_68"); // Gold Squadron 1, also the Falcon
                    put("gunboat", "9_83"); // Red Squadron 7
                    put("leader", "1_29"); // Red Leader
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("avenger", "4_166"); // Avenger
                    put("nemet", "203_25"); // Commander Nemet (V), may cancel destiny
                    put("maul", "213_10"); // Maul, may add or subtract 1 from battle destiny
                    put("imperial", "15_161"); // Emperor's Royal Guard
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ChewieStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chewie").getBlueprint();
        assertEquals("Chewie", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ChewieAddsThreeToPowerAndTwoToManeuverOnlyOfFalcon() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var falcon = scn.GetLSCard("falcon");
        var leader = scn.GetLSCard("leader");
        var gunboat = scn.GetLSCard("gunboat");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), falcon, gunboat);
        scn.BoardAsPilot(falcon, leader);
        scn.BoardAsPassenger(falcon, chewie);
        int maneuver = falcon.getBlueprint().getManeuver().intValue();
        assertEquals(maneuver, scn.GetManeuver(falcon));
        scn.MoveCardsToLSHand(chewie);
        scn.BoardAsPilot(falcon, chewie);
        assertEquals(3 + 2 + 3, scn.GetPower(falcon));
        assertEquals(maneuver + 2, scn.GetManeuver(falcon));
        scn.MoveCardsToLSHand(chewie);
        scn.BoardAsPilot(gunboat, chewie);
        assertEquals(gunboat.getBlueprint().getPower() + 3, scn.GetPower(gunboat), scn.epsilon);
        assertEquals(gunboat.getBlueprint().getManeuver().intValue(), scn.GetManeuver(gunboat));
        assertEquals(maneuver, scn.GetManeuver(falcon));
    }

    /** Dark Side battles at Yavin 4 against Chewie piloting this starship. */
    private VirtualTableScenario BattleChewiePiloting(String starship) {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scn.GetLSCard(starship), scn.GetDSCard("avenger"));
        scn.BoardAsPilot(scn.GetLSCard(starship), scn.GetLSCard("chewie"));
        scn.BoardAsPilot(scn.GetDSCard("avenger"), scn.GetDSCard("nemet"));
        scn.MoveCardsToDSHand(scn.GetDSCard("imperial"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(yavin);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ChewieDrawsOneBattleDestinyIfUnableToOtherwiseWhilePilotingFalcon() {
        assertEquals(1, BattleChewiePiloting("falcon").GetLSBattleDestinyCount());
        assertEquals(1, BattleChewiePiloting("ship").GetLSBattleDestinyCount());
        assertEquals(0, BattleChewiePiloting("gunboat").GetLSBattleDestinyCount());
    }

    @Test
    public void ChewieProtectsYourBattleDestinyAtSameSystemFromOpponentOnlyWhilePilotingFalcon() {
        for (String starship : new String[] {"falcon", "gunboat"}) {
            var scn = BattleChewiePiloting(starship);
            var query = scn.game().getModifiersQuerying();
            boolean protects = starship.equals("falcon");
            assertEquals(protects, query.mayNotModifyBattleDestinyDraws(scn.gameState(), scn.LS, scn.DS));
            assertEquals(protects, query.mayNotCancelBattleDestinyDraws(scn.gameState(), scn.LS, scn.DS, false));
            assertEquals(protects, query.mayNotResetBattleDestinyDraws(scn.gameState(), scn.LS, scn.DS));
            assertEquals(protects, query.mayNotModifyTotalBattleDestiny(scn.gameState(), scn.LS, scn.DS));
            assertEquals(protects, query.mayNotResetTotalBattleDestiny(scn.gameState(), scn.LS, scn.DS));
            assertFalse(query.mayNotModifyBattleDestinyDraws(scn.gameState(), scn.LS, scn.LS));
            assertFalse(query.mayNotModifyBattleDestinyDraws(scn.gameState(), scn.DS, scn.LS));
            assertFalse(query.mayNotCancelBattleDestinyDraws(scn.gameState(), scn.DS, scn.LS, false));
            assertFalse(query.mayNotResetBattleDestinyDraws(scn.gameState(), scn.DS, scn.LS));
            assertFalse(query.mayNotModifyTotalBattleDestiny(scn.gameState(), scn.DS, scn.LS));
            assertFalse(query.mayNotResetTotalBattleDestiny(scn.gameState(), scn.DS, scn.LS));
        }
    }

    @Test
    public void ChewieKeepsOpponentFromCancelingOrModifyingHisBattleDestiny() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, scn.GetLSCard("falcon"), scn.GetDSCard("avenger"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("chewie"));
        scn.BoardAsPilot(scn.GetDSCard("avenger"), scn.GetDSCard("nemet"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        scn.MoveCardsToDSHand(scn.GetDSCard("imperial"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(yavin);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        boolean drawn = false;
        for (int i = 0; i < 40 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); ++i) {
            if (scn.LSDecisionAvailable("battle destiny?")) {
                scn.LSChooseYes();
            } else if (scn.DSDecisionAvailable("battle destiny?")) {
                scn.DSChooseNo();
            } else {
                if (scn.DSDecisionAvailable("Just drew")) {
                    drawn = true;
                    assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("nemet")));
                    scn.DSUseCardAction(scn.GetDSCard("maul"), "Subtract 1 from destiny draw"); // has no effect
                } else {
                    scn.PlayerPass(scn.GetDecidingPlayer());
                }
            }
        }
        assertTrue(drawn);
        assertEquals(3, scn.GetLSTotalDestiny());
    }
}
