package com.gempukku.swccgo.cards.set106.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_106_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "106_7");
                    put("yavin", "1_135");
                    put("kessel", "1_126");
                    put("red1", "1_144");
                    put("leader", "1_29");
                    put("torpedoes", "1_158");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }}
        );
    }

    @Test
    public void RedSquadronXwingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("xwing").getBlueprint();

        assertEquals("Red Squadron X-wing", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
    }

    @Test
    public void RedSquadronXwingDeploysForTwoLessAtYavin4() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(kessel);

        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(yavin);
        scn.PassAllResponses();
        assertEquals(force - (5 - 2), scn.GetLSForcePileCount());
    }

    @Test
    public void RedSquadronXwingDeploysForFullCostElsewhere() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(kessel);

        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertEquals(force - 5, scn.GetLSForcePileCount());
    }

    @Test
    public void RedSquadronXwingDeploysForTwoLessToSameLocationAsRedLeader() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var kessel = scn.GetLSCard("kessel");
        var red1 = scn.GetLSCard("red1");
        var leader = scn.GetLSCard("leader");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, red1);
        scn.BoardAsPilot(red1, leader);
        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertEquals(force - (5 - 2), scn.GetLSForcePileCount());
    }

    @Test
    public void RedSquadronXwingPermanentPilotProvidesAbilityOfTwoAndAddsTwoToPower() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing);
        assertEquals(3 + 2, scn.GetPower(xwing));
        assertEquals(2, scn.GetLSAbilityAtLocation(kessel));
    }

    @Test
    public void RedSquadronXwingProtonTorpedoesDeployAndFireFreeAboard() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var torpedoes = scn.GetLSCard("torpedoes");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing, tie);
        scn.MoveCardsToLSHand(torpedoes);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(torpedoes);
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(kessel);
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(torpedoes);
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        assertTrue(tie.isHit());
    }
}
