package com.gempukku.swccgo.cards.set1111.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertTrue;

public class Card_1111_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("throneroom", "1_138");
                    put("othereffect", "1108_8");
                    put("desperate", "1111_12");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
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
    public void OurMostDesperateHourStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("desperate").getBlueprint();

        assertEquals("Our Most Desperate Hour", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void OurMostDesperateHourSitsOnTableImmuneToAlter() {
        var scn = GetScenario();
        var desperate = scn.GetLSCard("desperate");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(desperate);
        assertInZone(Zone.SIDE_OF_TABLE, desperate);
        assertTrue(desperate.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    /** Our Most Desperate Hour (and maybe another card) was on table when the starting hands of 8 were drawn. */
    private VirtualTableScenario afterStartingHands(String... alsoOnTable) {
        var scn = GetScenario();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("desperate"));
        for (String key : alsoOnTable) {
            if (key.equals("throneroom")) {
                scn.MoveLocationToTable(scn.GetLSCard(key));
            }
            else {
                scn.MoveCardsToLSSideOfTable(scn.GetLSCard(key));
            }
        }
        scn.StartGame(false);
        return scn;
    }

    @Test
    public void OurMostDesperateHourOpponentChoosesFiveCardsOfTheirStartingHandToKeep() {
        var scn = afterStartingHands();
        int reserve = scn.GetDSReserveDeckCount();
        assertEquals(8, scn.GetDSHandCount());
        for (int i = 0; i < 3; i++) {
            scn.DSExpectDecision("put on Used Pile");
            scn.DSChooseCard((PhysicalCardImpl) scn.GetDSHand().getFirst());
            scn.PassAllResponsesUntil("");
        }
        assertEquals(5, scn.GetDSHandCount());
        assertEquals(8, scn.GetLSHandCount());
        // re-circulated
        assertEquals(0, scn.GetDSUsedPileCount());
        assertEquals(reserve + 3, scn.GetDSReserveDeckCount());
        assertTrue(scn.AwaitingDSActivatePhaseActions());
    }

    @Test
    public void OurMostDesperateHourDoesNothingWithMassassiThroneRoomOnTable() {
        var scn = afterStartingHands("throneroom");
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertEquals(8, scn.GetDSHandCount());
    }

    @Test
    public void OurMostDesperateHourDoesNothingWhenYouStartedWithAnotherEffect() {
        var scn = afterStartingHands("othereffect");
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertEquals(8, scn.GetDSHandCount());
    }

    @Test
    public void OurMostDesperateHourDeployedLaterDoesNotTouchOpponentsHand() {
        var scn = GetScenario();
        var desperate = scn.GetLSCard("desperate");
        scn.StartGame(false);
        scn.MoveCardsToLSHand(desperate);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(8, scn.GetDSHandCount());
        scn.LSPlayCard(desperate);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, desperate);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(8, scn.GetDSHandCount());
    }
}
