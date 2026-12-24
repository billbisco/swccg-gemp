package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_7_289_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("bay", "7_289");
                    put("kashyyyk", "2_146");
                    put("bespin", "5_164");
                    put("dagobah", "7_279");
                    put("endor", "8_157");
                    put("hoth", "3_143");
                    put("yavin", "1_296");
                    put("tatooine", "1_289");
                    put("bay94", "1_291");
                    put("tie", "1_304");
                    put("freighter", "7_307");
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
    public void SpaceportDockingBayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bay").getBlueprint();

        assertEquals("Spaceport Docking Bay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.F, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.SPECIAL_EDITION);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPACEPORT_SITE);
            add(Keyword.DOCKING_BAY);
        }});
    }

    @Test
    public void SpaceportDockingBayMayNotDeployToBespinDagobahEndorHothOrYavinFour() {
        var scn = GetScenario();
        var bay = scn.GetDSCard("bay");
        scn.MoveCardsToDSHand(bay);
        scn.StartGame();
        for (var system : new String[]{"kashyyyk", "bespin", "dagobah", "endor", "hoth", "yavin", "tatooine"}) {
            scn.MoveLocationToTable(scn.GetDSCard(system));
        }
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bay);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("kashyyyk"), scn.GetDSCard("tatooine")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("bespin"), scn.GetDSCard("dagobah"), scn.GetDSCard("endor"),
                scn.GetDSCard("hoth"), scn.GetDSCard("yavin")));
        scn.DSChooseCard(scn.GetDSCard("kashyyyk"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bay);
        assertEquals("Kashyyyk", bay.getPartOfSystem());
    }

    /** The docking bay is on Kashyyyk and Docking Bay 94 is on Tatooine. */
    private VirtualTableScenario bayOnKashyyyk() {
        var scn = GetScenario();
        var bay = scn.GetDSCard("bay");
        scn.MoveCardsToDSHand(bay);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("kashyyyk"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("bay94"));
        scn.DSActivateForceCheat(15);
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bay);
        scn.DSChooseCard(scn.GetDSCard("kashyyyk"));
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        return scn;
    }

    private int darkDeployCost(VirtualTableScenario scn, String card) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(card), scn.GetDSCard("bay"));
        scn.LSPass();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SpaceportDockingBayDarkSideStarfightersDeployMinusOneOrMinusTwoIfFreighter() {
        var scn = bayOnKashyyyk();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"), scn.GetDSCard("freighter"), scn.GetDSCard("tarkin"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(0, darkDeployCost(scn, "tie"));
        assertEquals(1, darkDeployCost(scn, "freighter"));
        //not a starfighter; the pilot penalty is for Light Side only
        assertEquals(4, darkDeployCost(scn, "tarkin"));
    }

    private int lightDeployCost(VirtualTableScenario scn, String card) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard(card), scn.GetDSCard("bay"));
        scn.DSPass();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SpaceportDockingBayLightSidePilotsDeployPlusOne() {
        var scn = bayOnKashyyyk();
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("rebel"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(1, lightDeployCost(scn, "rebel"));
        assertEquals(3 + 1, lightDeployCost(scn, "luke"));
        assertEquals(2, lightDeployCost(scn, "xwing"));
    }

    @Test
    public void SpaceportDockingBayTransitFromHereCostsDarkSideTwoForce() {
        var scn = bayOnKashyyyk();
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), trooper);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("bay"), "Docking bay transit");
        scn.DSChooseCard(scn.GetDSCard("bay94"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay94"), trooper);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void SpaceportDockingBayTransitFromHereCostsLightSideThreeForce() {
        var scn = bayOnKashyyyk();
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), rebel);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("bay"), "Docking bay transit");
        scn.LSChooseCard(scn.GetDSCard("bay94"));
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bay94"), rebel);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
}
