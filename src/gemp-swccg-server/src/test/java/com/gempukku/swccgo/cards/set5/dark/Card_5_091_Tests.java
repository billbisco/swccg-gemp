package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_5_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("falcon", "109_2");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                    put("slaveI", "5_177");
                    put("tatooine", "1_289");
                    put("tie", "1_300");
                    put("marketplace", "1_295");
                    put("cantina", "1_290");
                    put("bay", "1_291");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BobaFettStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("boba").getBlueprint();

        assertEquals("Boba Fett", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    @Test
    public void BobaFettAddsThreeToPowerAndTwoToManeuverOfSlaveI() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var slaveI = scn.GetDSCard("slaveI");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, slaveI);
        scn.BoardAsPilot(slaveI, boba);
        assertEquals(7, scn.GetPower(slaveI));
        assertEquals(6, scn.GetManeuver(slaveI));
    }

    @Test
    public void BobaFettAddsOnlyPowerToOtherStarshipsPiloted() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var tatooine = scn.GetDSCard("tatooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.BoardAsPilot(tie, boba);
        assertEquals(tie.getBlueprint().getPower() + 3, scn.GetPower(tie), scn.epsilon);
        assertEquals(3, scn.GetManeuver(tie));
    }

    @Test
    public void BobaFettMayDrawOneBattleDestinyWhenPilotingSlaveI() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var boba = scn.GetDSCard("boba");
        var slaveI = scn.GetDSCard("slaveI");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, slaveI, falcon);
        scn.BoardAsPilot(slaveI, boba);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void BobaFettMayNotDrawBattleDestinyWhenPilotingAnotherStarship() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var boba = scn.GetDSCard("boba");
        var tatooine = scn.GetDSCard("tatooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, tie, falcon);
        scn.BoardAsPilot(tie, boba);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void BobaFettAddsFiveToForfeitOfEscortedCaptive() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var boba = scn.GetDSCard("boba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, boba, han);
        assertEquals(6, scn.GetForfeit(han));
        scn.CaptureCardWith(boba, han);
        assertEquals(11, scn.GetForfeit(han));
    }

    @Test
    public void BobaFettHasLandspeedThreeAndImmunityToAttritionLessThanThree() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, boba);
        assertEquals(3, scn.GetLandspeed(boba));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), boba), scn.epsilon);
    }
}
