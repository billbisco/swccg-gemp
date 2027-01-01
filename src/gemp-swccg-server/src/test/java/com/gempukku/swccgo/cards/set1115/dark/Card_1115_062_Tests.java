package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_062_Tests {
    /** Agents Of Black Sun starting with Shada and No Bargain, or with Xizor. */
    private static StartingSetup agentsOfBlackSun(boolean shada) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("agents", "10_29");
                    put("imperialcity", "7_277");
                    put("coruscant", "7_275");
                    put("xizor", "10_45");
                    put("shada", "1115_62");
                    put("bargain", "1115_56");
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("xizor"), scn.GetDSCard("shada")));
                scn.DSChooseCard(scn.GetDSCard(shada ? "shada" : "xizor"));
                scn.PassAllResponses();
            }
        };
    }

    private VirtualTableScenario GetScenario() {
        return GetScenario(true);
    }

    private VirtualTableScenario GetScenario(boolean shada) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                agentsOfBlackSun(shada),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ShadaVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("shada").getBlueprint();
        assertEquals("Shada", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(2, bp.getDestiny(), scn.epsilon);
        assertEquals(4, bp.getPower(), scn.epsilon);
        assertEquals(4, bp.getAbility(), scn.epsilon);
        assertEquals(4, bp.getDeployCost(), scn.epsilon);
        assertEquals(6, bp.getForfeit(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("shada"), Icon.WARRIOR));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>() {{
            add(Keyword.FEMALE);
            add(Keyword.SPY);
            add(Keyword.THIEF);
        }});
    }

    private static final String ADD_DESTINY = "Add battle destiny";

    @Test
    public void ShadaVAndNoBargainMayDeployInsteadOfXizorWithReflectionsIIObjective() {
        var scn = GetScenario(true);
        scn.StartGame();
        assertAtLocation(scn.GetDSCard("imperialcity"), scn.GetDSCard("shada"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("agents"), scn.GetDSCard("bargain")));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("xizor"));
    }

    @Test
    public void ShadaVStaysInReserveDeckWhenXizorIsChosen() {
        var scn = GetScenario(false);
        scn.StartGame();
        assertAtLocation(scn.GetDSCard("imperialcity"), scn.GetDSCard("xizor"));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("shada"), scn.GetDSCard("bargain"));
    }

    @Test
    public void ShadaVIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("shada")), scn.epsilon);
    }

    /** Dark Side battles at the Light Side's site, where Shada is not. */
    private VirtualTableScenario battleElsewhere(boolean withNoBargain) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        if (!withNoBargain) {
            scn.MoveOutOfPlay(scn.GetDSCard("bargain"));
        }
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ShadaVLosesOneForceToAddBattleDestinyAnywhereOncePerTurn() {
        var scn = battleElsewhere(true);
        var shada = scn.GetDSCard("shada");
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSUseCardAction(shada, ADD_DESTINY);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(shada, ADD_DESTINY));
    }

    @Test
    public void ShadaVMayNotAddBattleDestinyWithoutNoBargainOnTable() {
        var scn = battleElsewhere(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("shada"), ADD_DESTINY));
    }

    /** The flipped objective makes Light Side lose 1 Force for the one battleground occupied by Shada (or, without No Bargain, by Xizor). */
    private int forceLostToObjective(boolean withNoBargain) {
        var scn = GetScenario();
        scn.StartGame();
        if (!withNoBargain) {
            scn.MoveOutOfPlay(scn.GetDSCard("bargain"));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(withNoBargain ? "shada" : "xizor"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("agents").isFlipped());
        int before = scn.GetLSLostPileCount();
        scn.PassControlActions();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetLSLostPileCount() - before;
    }

    @Test
    public void ShadaVIncreasesForceLossFromReflectionsIIObjectiveByOneWhileNoBargainOnTable() {
        assertEquals(2, forceLostToObjective(true));
        assertEquals(1, forceLostToObjective(false));
    }
}
