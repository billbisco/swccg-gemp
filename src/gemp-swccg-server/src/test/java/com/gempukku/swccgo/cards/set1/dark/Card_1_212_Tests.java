package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_212_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("r2", "2_15");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("endor", "8_157");
                    put("forest", "8_162");
                    put("sunsdown", "1_230");
                    put("stormtrooper", "1_194");
                    put("hours", "1_212");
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
    public void DarkHoursStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("hours").getBlueprint();

        assertEquals("Dark Hours", bp.getTitle());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private void Night(VirtualTableScenario scn) {
        var endor = scn.GetDSCard("endor");
        var forest = scn.GetDSCard("forest");
        var sunsdown = scn.GetDSCard("sunsdown");
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(forest);
        scn.AttachCardsTo(endor, sunsdown);
    }

    @Test
    public void DarkHoursDeploysOnlyOnSiteUnderNighttimeConditions() {
        var scn = GetScenario();
        var forest = scn.GetDSCard("forest");
        var hours = scn.GetDSCard("hours");

        scn.StartGame();
        Night(scn);
        scn.MoveCardsToDSHand(hours);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(hours);
        assertTrue(scn.DSHasCardChoiceAvailable(forest));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.DSChooseCard(forest);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(forest, hours));
    }


}
