package com.gempukku.swccgo.cards.set1117.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1117_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("gift", "1117_16");
                    put("hatred", "1111_17");
                    put("rack", "1_211");
                    put("unleashed", "1117_20");
                    put("saber", "1_324");
                    put("detonator", "6_179");
                    put("boba", "5_91");
                    put("vader", "1_168");
                    put("turbolaser", "1_323");
                    put("shot", "4_131");
                }},
                30, 30,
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
    public void GiftOfTheMasterVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("gift").getBlueprint();
        assertEquals("Gift Of The Master", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        assertTrue(bp.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.DSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.DSGetADParamAsList("selectable").get(index));
    }

    private static final String GET_EFFECT = "Deploy Blaster Rack or The Force Unleashed";
    private static final String GET_WEAPON = "Deploy a weapon from Lost Pile";

    @Test
    public void GiftOfTheMasterVDeploysOnTableUnlessDeepHatredOnTable() {
        for (boolean deepHatred : new boolean[]{false, true}) {
            var scn = GetScenario();
            var gift = scn.GetDSCard("gift");
            scn.StartGame();
            if (deepHatred) {
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("hatred"));
            }
            scn.MoveCardsToDSHand(gift);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(!deepHatred, scn.DSCardPlayAvailable(gift));
            if (!deepHatred) {
                scn.DSPlayCard(gift);
                scn.PassAllResponses();
                assertInZone(Zone.SIDE_OF_TABLE, gift);
            }
        }
    }

    private VirtualTableScenario giftOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("gift"));
        return scn;
    }

    @Test
    public void GiftOfTheMasterVDeploysBlasterRackOrTheForceUnleashedOncePerTurn() {
        var scn = giftOnTable();
        var gift = scn.GetDSCard("gift");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(gift, GET_EFFECT);
        assertTrue(canSelect(scn, scn.GetDSCard("rack")));
        assertTrue(canSelect(scn, scn.GetDSCard("unleashed")));
        assertFalse(canSelect(scn, scn.GetDSCard("shot")));
        scn.DSChooseCard(scn.GetDSCard("unleashed"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("unleashed"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(gift, GET_EFFECT));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(gift, GET_EFFECT));
    }

    @Test
    public void GiftOfTheMasterVLosesOneForceToDeployCharacterWeaponExceptThermalDetonatorFromLostPile() {
        var scn = giftOnTable();
        var gift = scn.GetDSCard("gift");
        var saber = scn.GetDSCard("saber");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("boba"));
        scn.MoveCardsToTopOfDSLostPile(saber, scn.GetDSCard("detonator"), scn.GetDSCard("turbolaser"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(gift, GET_WEAPON);
        scn.PassAllResponses();
        int lost = scn.GetDSLostPileCount();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertTrue(canSelect(scn, saber));
        assertFalse(canSelect(scn, scn.GetDSCard("detonator")));
        assertFalse(canSelect(scn, scn.GetDSCard("turbolaser")));
        scn.DSChooseCard(saber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), saber));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(gift, GET_WEAPON));
    }
}
