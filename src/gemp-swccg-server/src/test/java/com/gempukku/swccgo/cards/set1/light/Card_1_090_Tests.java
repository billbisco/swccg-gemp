package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_1_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("worse", "1_90");
                }},
                new HashMap<>() {{
                    put("farm", "1_294");
                    put("imperial", "1_194");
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
    public void ItCouldBeWorseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("worse").getBlueprint();

        assertEquals("It Could Be Worse", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side Force drains for 2. */
    private VirtualTableScenario GetForceDrain(int force) {
        var scn = GetScenario();
        var farm = scn.GetDSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetDSCard("imperial"));
        scn.MoveCardsToLSHand(scn.GetLSCard("worse"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(farm);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        scn.DSPass();
        int pile = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("worse"));
        scn.LSDecided(force);
        scn.PassAllResponses();
        assertEquals(pile - force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void ItCouldBeWorseReducesForceLossByForceUsed() {
        var scn = GetForceDrain(1);
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void ItCouldBeWorseMayReduceForceLossToNothing() {
        var scn = GetForceDrain(2);
        assertEquals(0, scn.GetLSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
    }
}
