package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "7_126");
                    put("other", "1_129");
                    put("xwing", "1_146");
                    put("falcon", "1_143");
                    put("freighter", "7_144");
                    put("han", "1_11");
                    put("rebel", "1_28");
                    put("bespin", "5_76");
                    put("hoth", "3_55");
                    put("yavin", "1_135");
                    put("endor", "8_68");
                    put("kessel", "1_126");
                    put("dagobah", "4_84");
                }},
                new HashMap<>() {{
                    put("pilot", "1_180");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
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
        var card = scn.GetLSCard("bay").getBlueprint();

        assertEquals("Spaceport Docking Bay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertArrayEquals(new int[]{1, 1}, new int[]{card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPACEPORT_SITE);
            add(Keyword.DOCKING_BAY);
        }});
    }

    private VirtualTableScenario BayOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("other"));
        return scn;
    }

    private int LSForceUsedToDeploy(String card, String site) {
        var scn = BayOnTable();
        var ship = scn.GetLSCard(card);
        scn.MoveCardsToLSHand(ship);
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(ship, scn.GetLSCard(site));
        assertAtLocation(scn.GetLSCard(site), ship);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SpaceportDockingBayYourStarfightersDeployMinusOneOrMinusTwoIfFreighter() {
        //test1: starfighter; test2: freighter; test3: other cards; test4: other docking bays
        assertEquals(2 - 1, LSForceUsedToDeploy("xwing", "bay")); //test1
        assertEquals(3 - 2, LSForceUsedToDeploy("freighter", "bay")); //test2
        assertEquals(1, LSForceUsedToDeploy("rebel", "bay")); //test3
        assertEquals(2, LSForceUsedToDeploy("xwing", "other")); //test4
    }

    private int DSForceUsedToDeploy(String card, String site) {
        var scn = BayOnTable();
        var character = scn.GetDSCard(card);
        scn.MoveCardsToDSHand(character);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(4);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(character, scn.GetLSCard(site));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void SpaceportDockingBayDarkSidePilotsDeployPlusOne() {
        //test1: pilot; test2: not a pilot; test3: other docking bays
        assertEquals(2 + 1, DSForceUsedToDeploy("pilot", "bay")); //test1
        assertEquals(1, DSForceUsedToDeploy("trooper", "bay")); //test2
        assertEquals(2, DSForceUsedToDeploy("pilot", "other")); //test3
    }

    @Test
    public void SpaceportDockingBayDockingBayTransitFromHereRequiresTwoForceForLightAndThreeForDark() {
        //test1: Light Side; test2: Dark Side
        var scn = BayOnTable();
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), rebel);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("bay"), "Docking bay transit");
        scn.LSChooseCard(scn.GetLSCard("other"));
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("other"), rebel);
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
        scn = BayOnTable();
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), trooper);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSActivateForceCheat(3);
        force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetLSCard("bay"), "Docking bay transit");
        scn.DSChooseCard(scn.GetLSCard("other"));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("other"), trooper);
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void SpaceportDockingBayMayNotDeployToBespinDagobahEndorHothOrYavin4() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        var kessel = scn.GetLSCard("kessel");
        scn.StartGame();
        for (String system : new String[]{"bespin", "dagobah", "endor", "hoth", "yavin", "kessel"})
        scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveCardsToLSHand(bay);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(bay);
        for (String system : new String[]{"bespin", "dagobah", "endor", "hoth", "yavin"})
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard(system)));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertEquals(Title.Kessel, bay.getPartOfSystem());
    }
}
