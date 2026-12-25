package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_4_129_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "4_129");
                    put("vader", "1_168");
                    put("tk", "1_194");
                    put("rifle", "1_312");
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
    public void PrecisionTargetingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Precision Targeting", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PrecisionTargetingDeploysForThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("card").getZone().isInPlay());
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void PrecisionTargetingPreventsHitCardsFromSatisfyingAttrition() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (onTable)
                scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("rebel"), scn.GetDSCard("vader"), scn.GetDSCard("tk"));
            scn.AttachCardsTo(scn.GetDSCard("tk"), scn.GetDSCard("rifle"));
            scn.EnsureDSForcePile(4);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.PrepareDSDestiny(5);
            scn.DSUseCardAction(scn.GetDSCard("rifle"));
            scn.DSChooseCard(scn.GetLSCard("rebel"));
            scn.PassAllResponses();
            assertTrue(scn.GetLSCard("rebel").isHit());
            scn.PrepareDSDestiny(4);
            scn.PrepareLSDestiny(0);
            scn.SkipToDamageSegment(true);
            int attrition = scn.GetUnpaidLSAttrition();
            assertTrue(attrition > 2);
            scn.LSChooseCard(scn.GetLSCard("rebel"));
            scn.PassAllResponses();
            assertEquals(onTable ? attrition : attrition - 2, scn.GetUnpaidLSAttrition());
        }
    }
}
