package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corran", "10_5");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("spy", "1_177");
                    put("trooper", "1_194");
                    put("bossk", "4_92");
                    put("vader", "1_168");
                }},
                20, 20,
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
    public void CorranHornStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("corran").getBlueprint();

        assertEquals("Corran Horn", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    private float Maneuver(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getManeuver(scn.gameState(), card);
    }

    @Test
    public void CorranHornAddsTwoToPowerAndManeuverOfWhatHePilots() {
        var scn = GetScenario();
        var corran = scn.GetLSCard("corran");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing);
        int power = scn.GetPower(xwing);
        float maneuver = Maneuver(scn, xwing);
        scn.BoardAsPilot(xwing, corran);
        assertEquals(power + 2, scn.GetPower(xwing));
        assertEquals(maneuver + 2, Maneuver(scn, xwing), scn.epsilon);
    }

    @Test
    public void CorranHornBreaksCoverOfUndercoverSpyAtSameSiteForOneForceDuringYourMovePhase() {
        var scn = GetScenario();
        var corran = scn.GetLSCard("corran");
        var spy = scn.GetDSCard("spy");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, corran, spy);
        scn.MakeCardGoUndercover(spy);
        assertTrue(spy.isUndercover());
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(corran, "Break cover"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(corran, "Break cover");
        scn.LSChooseCard(spy);
        scn.PassAllResponses();
        assertFalse(spy.isUndercover());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void CorranHornIsPowerPlusThreeOnlyInBattleAgainstSpyOrBountyHunter() {
        var scn = GetScenario();
        var corran = scn.GetLSCard("corran");
        var bossk = scn.GetDSCard("bossk");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, corran, bossk);
        assertEquals(2, scn.GetPower(corran));
        scn.StartBattleAndSkipToWeaponsSegment(site);
        assertEquals(5, scn.GetPower(corran));
    }

    @Test
    public void CorranHornGetsNoPowerInBattleAgainstOthers() {
        var scn = GetScenario();
        var corran = scn.GetLSCard("corran");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, corran, trooper);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        assertEquals(2, scn.GetPower(corran));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), corran), scn.epsilon);
    }
}
