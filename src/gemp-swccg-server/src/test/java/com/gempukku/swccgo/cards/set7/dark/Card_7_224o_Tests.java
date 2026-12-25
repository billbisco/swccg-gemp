package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Come Here You Big Coward */
public class Card_7_224o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("corridor", "1_123");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("card", "7_224o");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ComeHereYouBigCowardPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Come Here You Big Coward", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Come Here You Big Coward!", card.getDisplayTitle());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Luke drains at the Detention Block Control Room; Light Side occupies one or two battlegrounds. */
    private VirtualTableScenario GetForceDrain(boolean occupiesTwoBattlegrounds) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("luke"));
        if (occupiesTwoBattlegrounds) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("corridor"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ComeHereYouBigCowardPrintedCancelsForceDrainAtNonBattlegroundUnlessOpponentOccupiesTwoBattlegrounds() {
        assertFalse(GetForceDrain(false).AwaitingDSForceLossPayment());
        assertTrue(GetForceDrain(true).AwaitingDSForceLossPayment());
    }

    @Test
    public void ComeHereYouBigCowardPrintedIsImmuneToAlterOnlyIfYouOccupyBattleground() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertFalse(Filters.immune_to_Alter.accepts(scn.game(), scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertTrue(Filters.immune_to_Alter.accepts(scn.game(), scn.GetDSCard("card")));
    }
}
