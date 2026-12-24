package com.gempukku.swccgo.cards.set1113.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1113_001_OtherTests {
    /** Set Your Course For Alderaan with its Death Star, Alderaan and Docking Bay 327. */
    private static final StartingSetup SetYourCourse = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "111_6");
                put("deathstar", "2_143");
                put("alderaan", "1_281");
                put("db327", "1_285");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.PassAllResponses();
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blownAway", "1113_1");
                    put("cruiser", "9_79");
                    put("alderaanSite", "7_119");
                }},
                new HashMap<>() {{
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                SetYourCourse,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AlderaanBlownAwayVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("blownAway").getBlueprint();
        assertEquals("Alderaan (Blown Away)", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(0, bp.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("blownAway"), Icon.LIGHT_FORCE));
        assertEquals(0, scn.GetIconCount(scn.GetLSCard("blownAway"), Icon.DARK_FORCE));
        assertEquals(2, bp.getParsec());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.SPACE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private VirtualTableScenario deployBlownAwayAlderaan() {
        var scn = GetScenario();
        var blownAway = scn.GetLSCard("blownAway");
        scn.StartGame();
        scn.MoveCardsToLSHand(blownAway);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(blownAway));
        scn.LSPlayCard(blownAway);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, blownAway);
        scn.DSExpectDecision("Flip Set Your Course For Alderaan");
        return scn;
    }

    @Test
    public void AlderaanBlownAwayVMayFlipSetYourCourseForAlderaanImmediately() {
        var scn = deployBlownAwayAlderaan();
        assertFalse(scn.GetDSCard("objective").isFlipped());
        scn.DSChoose("Immediately");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void AlderaanBlownAwayVMayFlipSetYourCourseForAlderaanAtEndOfDarkSidesNextTurn() {
        var scn = deployBlownAwayAlderaan();
        var objective = scn.GetDSCard("objective");
        scn.DSChoose("At the end of your next turn");
        scn.PassAllResponses();
        assertFalse(objective.isFlipped());
        scn.SkipToDSTurn(Phase.DRAW);
        assertFalse(objective.isFlipped());
        scn.PassDrawActions();
        assertTrue(objective.isFlipped());
    }

    @Test
    public void AlderaanBlownAwayVLetsStarCruisersIgnoreLocationDeploymentRestrictions() {
        for (boolean withBlownAway : new boolean[]{false, true}) {
            var scn = GetScenario();
            var cruiser = scn.GetLSCard("cruiser");
            scn.StartGame();
            if (withBlownAway) {
                scn.MoveLocationToTable(scn.GetLSCard("blownAway"));
            }
            scn.MoveCardsToLSHand(cruiser);
            scn.LSActivateForceCheat(12);
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals(withBlownAway, scn.LSCardPlayAvailable(cruiser));
        }
    }

    @Test
    public void AlderaanBlownAwayVMayNotDeployWithAlderaanSiteOnTable() {
        var scn = GetScenario();
        var blownAway = scn.GetLSCard("blownAway");
        var site = scn.GetLSCard("alderaanSite");
        scn.StartGame();
        scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Alderaan", null).getFirst());
        scn.MoveCardsToLSHand(blownAway);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(blownAway));
    }
}
