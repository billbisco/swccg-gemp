package com.gempukku.swccgo.cards.set7.dark;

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

public class Card_7_218_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "1_134");
                    put("jundland", "106_8");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("center", "7_218");
                    put("deathstar", "2_143");
                    put("coruscant", "12_165");
                    put("tatooine", "1_289");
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
    public void ABrightCenterToTheUniverseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("center").getBlueprint();

        assertEquals("A Bright Center To The Universe", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario centerInHand() {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("center"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveLocationToTable(scn.GetLSCard("jundland"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    private void deployCenter(VirtualTableScenario scn, String system, PhysicalCardImpl target) {
        scn.DSDeployCard(scn.GetDSCard("center"));
        scn.DSChooseCard(scn.GetDSCard(system));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(system), scn.GetDSCard("center")));
    }

    @Test
    public void ABrightCenterToTheUniverseDeploysOnDeathStarOrCoruscantTargetingAnotherSystem() {
        var scn = centerInHand();
        var deathStar = scn.GetDSCard("deathstar");
        var coruscant = scn.GetDSCard("coruscant");
        var tatooine = scn.GetDSCard("tatooine");
        scn.DSDeployCard(scn.GetDSCard("center"));
        assertTrue(scn.DSHasCardChoicesAvailable(deathStar, coruscant));
        assertTrue(scn.DSHasCardChoicesNotAvailable(tatooine, scn.GetLSCard("kessel"), scn.GetDSStartingLocation()));
        scn.DSChooseCard(coruscant);
        assertTrue(scn.DSHasCardChoicesAvailable(deathStar, tatooine, scn.GetLSCard("kessel")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(coruscant, scn.GetDSStartingLocation()));
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(coruscant, scn.GetDSCard("center")));
    }

    private int lightForceDrain(VirtualTableScenario scn, PhysicalCardImpl location, String card) {
        scn.MoveCardsToLocation(location, scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(location);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ABrightCenterToTheUniverseCancelsOpponentsForceDrainModifiersAtRelatedLocations() {
        //Light Side text of Jundland Wastes adds 1
        var withoutCenter = centerInHand();
        assertEquals(2, lightForceDrain(withoutCenter, withoutCenter.GetLSCard("jundland"), "luke"));

        var scn = centerInHand();
        deployCenter(scn, "coruscant", scn.GetDSCard("tatooine"));
        assertEquals(1, lightForceDrain(scn, scn.GetLSCard("jundland"), "luke"));
    }

    @Test
    public void ABrightCenterToTheUniverseDoesNotAffectLocationsRelatedToOtherSystems() {
        var scn = centerInHand();
        deployCenter(scn, "coruscant", scn.GetLSCard("kessel"));
        assertEquals(2, lightForceDrain(scn, scn.GetLSCard("jundland"), "luke"));
    }

    @Test
    public void ABrightCenterToTheUniverseDoesNotAffectTargetSystemItself() {
        var scn = centerInHand();
        deployCenter(scn, "deathstar", scn.GetLSCard("kessel"));
        assertEquals(3, lightForceDrain(scn, scn.GetLSCard("kessel"), "xwing"));
    }

    @Test
    public void ABrightCenterToTheUniverseDoesNotCancelModifiersOfYourOwnForceDrains() {
        //Dark Side text of Obi-Wan's Hut adds 1
        var scn = centerInHand();
        deployCenter(scn, "coruscant", scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("hut"));
        scn.PassForceDrainStartResponses();
        assertEquals(3, scn.GetForceDrainTotal());
    }

    @Test
    public void ABrightCenterToTheUniverseIsCanceledIfOpponentControlsItsSystem() {
        var scn = centerInHand();
        deployCenter(scn, "coruscant", scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("coruscant"), scn.GetLSCard("xwing"));
        scn.PassDeployActions();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("center"));
    }
}
