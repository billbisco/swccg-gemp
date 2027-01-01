package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_3_018o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_18o");
                    put("falcon", "1_143");
                    put("kessel", "1_126");
                    put("corridor", "5_82");
                    put("rebel", "1_28");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("zuckuss", "4_107");
                    put("trooper", "1_194");
                }},
                60, 60,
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
    public void RomasLockNavanderStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Romas \"Lock\" Navander", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
    }

    @Test
    public void RomasLockNavanderAddsOneToPowerAndManeuverOfAStarshipHePilots() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var falcon = scn.GetLSCard("falcon");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(4, scn.GetPower(falcon));
        assertEquals(5, scn.GetManeuver(falcon));
    }

    private void battleAtCloudCity(VirtualTableScenario scn, boolean lockAtBattle, boolean lockWithZuckuss) {
        var corridor = scn.GetLSCard("corridor");
        var lsite = scn.GetLSStartingLocation();
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var zuckuss = scn.GetDSCard("zuckuss");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(lsite, rebel, trooper);
        scn.MoveCardsToLocation(corridor, zuckuss);
        if (lockAtBattle) scn.MoveCardsToLocation(lsite, scn.GetLSCard("card"));
        if (lockWithZuckuss) scn.MoveCardsToLocation(corridor, scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(lsite);
    }

    @Test
    public void RomasLockNavanderOpponentMayNotReactToHisLocation() {
        var scn = GetScenario();

        battleAtCloudCity(scn, true, false);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void RomasLockNavanderOpponentMayNotReactFromHisLocation() {
        var scn = GetScenario();

        battleAtCloudCity(scn, false, true);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void RomasLockNavanderOpponentMayReactElsewhere() {
        var scn = GetScenario();
        var zuckuss = scn.GetDSCard("zuckuss");

        battleAtCloudCity(scn, false, false);
        assertTrue(scn.DSCardActionAvailable(zuckuss));
    }
}
