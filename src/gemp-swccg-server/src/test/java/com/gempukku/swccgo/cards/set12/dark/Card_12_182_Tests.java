package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_182_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("infiltrator", "12_182");
                    put("maul", "11_54");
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
    public void MaulsSithInfiltratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("infiltrator").getBlueprint();

        assertEquals("Maul's Sith Infiltrator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(6, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.STARSHIP);
            add(Icon.EPISODE_I);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int forceUsedToDeployAboard(VirtualTableScenario scn, String name) {
        var infiltrator = scn.GetDSCard("infiltrator");
        var kessel = scn.GetLSCard("kessel");
        var pilot = scn.GetDSCard(name);

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, infiltrator);
        scn.MoveCardsToDSHand(pilot);
        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(infiltrator);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(infiltrator, pilot));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void MaulsSithInfiltratorLetsOnlyMaulDeployThreeLessAboardAndIsImmuneToAttritionWhileHePilots() {
        var scn = GetScenario();
        var infiltrator = scn.GetDSCard("infiltrator");

        assertEquals(8 - 3, forceUsedToDeployAboard(scn, "maul"));
        assertTrue(scn.IsImmuneToAttrition(infiltrator));

        var scn2 = GetScenario();
        assertEquals(6, forceUsedToDeployAboard(scn2, "vader"));
        assertFalse(scn2.IsImmuneToAttrition(scn2.GetDSCard("infiltrator")));
    }

    @Test
    public void MaulsSithInfiltratorCloaksForTwoLostForceDuringYourMovePhaseWithMaulPiloting() {
        var scn = GetScenario();
        var infiltrator = scn.GetDSCard("infiltrator");
        var maul = scn.GetDSCard("maul");
        var kessel = scn.GetLSCard("kessel");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, infiltrator, xwing);
        scn.BoardAsPilot(infiltrator, maul);
        scn.LSActivateForceCheat(1);
        scn.SkipToDSTurn(Phase.MOVE);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(infiltrator, "Cloak");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        //cloaked: no battle may be initiated against it
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(kessel));
    }
}
