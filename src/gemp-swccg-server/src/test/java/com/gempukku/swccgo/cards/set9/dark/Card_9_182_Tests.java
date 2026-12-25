package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_9_182_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("laser", "9_182");
                    put("deathStar", "9_142");
                    put("tie", "1_304");
                    put("operational", "9_135");
                    put("endor", "8_157");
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
    public void SuperlaserMarkIIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("laser").getBlueprint();

        assertEquals("Superlaser Mark II", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.DEATH_STAR_II, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANNON);
        }});
    }

    /** The Death Star II's superlaser with That Thing's Operational on table if asked. */
    private VirtualTableScenario Ready(boolean operational) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        scn.AttachCardsTo(scn.GetDSCard("deathStar"), scn.GetDSCard("laser"));
        if (operational)
            scn.MoveCardsToSideOfTable(scn.GetDSCard("operational"));
        scn.MoveCardsToLocation(scn.GetDSCard("deathStar"), scn.GetDSCard("tie"), scn.GetLSCard("corvette"), scn.GetLSCard("xwing"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("deathStar"));
        return scn;
    }

    @Test
    public void SuperlaserMarkIIHitsCapitalStarshipForFreeWhenTotalOfThreeDestinyIsGreater() {
        for (int last : new int[]{1, 2}) {
            var scn = Ready(true);
            scn.PrepareDSDestiny(last);
            scn.PrepareDSDestiny(1);
            scn.PrepareDSDestiny(2);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(scn.GetDSCard("laser"));
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("xwing")));
            scn.DSChooseCard(scn.GetLSCard("corvette"));
            scn.PassAllResponses();
            assertEquals(last == 2, scn.GetLSCard("corvette").isHit());
            assertEquals(force, scn.GetDSForcePileCount());
        }
    }

    @Test
    public void SuperlaserMarkIIMayFireOnlyWhenThatThingsOperationalOnTable() {
        var scn = Ready(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("laser")));
    }
}
