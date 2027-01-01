package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_095_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("engage", "4_30");
                    put("wilderness", "8_57");
                    put("scramble", "4_37");
                    put("staging", "9_40");
                    put("xwing", "1_146");
                    put("rebel", "1_28");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("card", "200_95");
                    put("immediate", "6_142");
                    put("other", "1_194");
                    put("fett", "5_91");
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
    public void FanfareVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Fanfare", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void FanfareVCancelsOrderToEngageAndScramble() {
        for (String name : new String[]{"engage", "scramble"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.GetDSCard("card"), scn.GetLSCard(name));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"));
            scn.SkipToPhase(Phase.CONTROL);
            assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard(name));
        }
    }

    @Test
    public void FanfareVTakesImmediateEffectIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("immediate"), scn.GetDSCard("other"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("immediate"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("immediate"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void FanfareVSuspendsStagingAreasUnlessOpponentOccupiesBattlegroundSystem() {
        for (boolean occupy : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.GetDSCard("card"), scn.GetLSCard("staging"));
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            if (occupy)
                scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!occupy, scn.GetLSCard("staging").isSuspended());
        }
    }
}
