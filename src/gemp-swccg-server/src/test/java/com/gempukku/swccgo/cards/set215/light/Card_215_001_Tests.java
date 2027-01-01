package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Odd Ball's Torrent Starfighter */
public class Card_215_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "215_1"); // Odd Ball's Torrent Starfighter
                    put("odd", "208_3"); // CC-2237 (Odd Ball)
                    put("clone", "221_55"); // Clone Pilot
                    put("luke", "1_19"); // Luke Skywalker
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OddBallsTorrentStarfighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Odd Ball's Torrent Starfighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.NAV_COMPUTER);
            add(Icon.REPUBLIC);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OddBallsTorrentStarfighterOddBallPilotingAddsOneToPowerAndHyperspeedAndRaisesImmunity() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("clone"));
        int power = scn.GetPower(scn.GetLSCard("card"));
        assertEquals(3, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("odd"));
        assertEquals(4, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertEquals(power - 2 + 2 + 1, scn.GetPower(scn.GetLSCard("card")));
    }

    private int GetTotalPower(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard(pilot));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("tatooine"));
        int power = scn.GetLSTotalPower();
        scn.PrepareLSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        int total = scn.GetLSTotalPower();
        while (scn.GetLSTotalPower() > 0) {
            total = scn.GetLSTotalPower();
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return total - power;
    }

    @Test
    public void OddBallsTorrentStarfighterOddBallPilotingAddsOneDestinyToTotalPower() {
        assertEquals(4, GetTotalPower("odd"));
    }

    @Test
    public void OddBallsTorrentStarfighterOddBallDeploysMinusOneAboardAndOnlyClonePilotsMayBeAdded() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("odd"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("luke"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("odd"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("odd")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }
}
