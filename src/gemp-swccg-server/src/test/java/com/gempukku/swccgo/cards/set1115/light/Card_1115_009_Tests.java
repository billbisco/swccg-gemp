package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_009_Tests {
    /** Dantooine Base Operations is kept outside the deck so that the game does not start with it. */
    private static final StartingSetup ObjectiveOutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{ put("objective", "7_135"); }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ops", "1115_9");
                    put("dantooine", "1_122");
                    put("desert", "7_119");
                    put("farm", "7_120");
                    put("forest", "7_121");
                    put("biggs", "1_3");
                    put("leia", "1_17");
                    put("boshek", "1_4");
                    put("trooper", "1_28");
                    put("speeder", "3_69");
                    put("revolution", "1_62");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("st2", "1_194");
                    put("st3", "1_194");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                ObjectiveOutsideDeck,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DantooineOperationsCenterVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("ops").getBlueprint();
        assertEquals("Dantooine: Base - Operations Center", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(0, bp.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("ops"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("ops"), Icon.DARK_FORCE));
        assertTrue(bp.isImmuneToCardTitle(Title.Revolution));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private void placeOnDantooine(VirtualTableScenario scn, String... sites) {
        for (String site : sites) {
            var card = scn.GetLSCard(site);
            scn.MoveLocationToTable(card, scn.gameState().getLocationPlacement(scn.game(), card, "Dantooine", null).getFirst());
        }
    }

    private VirtualTableScenario startedOnDantooine(String... sites) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dantooine"));
        placeOnDantooine(scn, sites);
        return scn;
    }

    private int lightCost(VirtualTableScenario scn, String card, PhysicalCardImpl location) {
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard(card), location);
        scn.DSPass();
        assertAtLocation(location, scn.GetLSCard(card));
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void DantooineOperationsCenterVReducesDeployCostOfRebelsHereAndMoreForLeaders() {
        var scn = startedOnDantooine("ops", "desert");
        var ops = scn.GetLSCard("ops");
        scn.MoveCardsToLSHand(scn.GetLSCard("biggs"), scn.GetLSCard("leia"), scn.GetLSCard("boshek"), scn.GetLSCard("trooper"));
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(1, lightCost(scn, "trooper", scn.GetLSCard("desert"))); // printed 1, another site
        assertEquals(1, lightCost(scn, "biggs", ops)); // printed 2
        assertEquals(1, lightCost(scn, "leia", ops)); // printed 3, leader
        assertEquals(4, lightCost(scn, "boshek", ops)); // printed 4, alien
    }

    @Test
    public void DantooineOperationsCenterVIncreasesDeployCostOfDarkSideCharactersHereOnly() {
        var scn = startedOnDantooine("ops", "desert");
        var ops = scn.GetLSCard("ops");
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("st1"), scn.GetLSCard("desert"));
        assertEquals(before - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("vader"), ops);
        assertEquals(before - 1 - 7, scn.GetDSForcePileCount());
    }

    @Test
    public void DantooineOperationsCenterVIsImmuneToRevolution() {
        var scn = startedOnDantooine("ops", "desert");
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("desert")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("ops")));
    }

    /** Dark Side starts a battle at the desert next to the forest, where the T-47 and Biggs are. */
    private VirtualTableScenario battleAtDesert(VirtualTableScenario scn) {
        var desert = scn.GetLSCard("desert");
        scn.MoveCardsToLocation(desert, scn.GetDSCard("st1"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("speeder"), scn.GetLSCard("biggs"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(desert);
        return scn;
    }

    @Test
    public void DantooineOperationsCenterVLetsOnlyT47sMoveAsReactToDantooineSites() {
        var scn = battleAtDesert(startedOnDantooine("ops", "desert", "forest"));
        var speeder = scn.GetLSCard("speeder");
        scn.LSUseCardAction(scn.GetLSCard("ops"), "Move a T-47 as a react");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("biggs")));
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        scn.LSExpectDecision("Perform a movement before regular move of the 'react'");
        scn.LSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("desert"), speeder);
        assertTrue(scn.IsParticipatingInBattle(speeder));
    }

    @Test
    public void DantooineSitesDoNotLetT47sReactWithoutOperationsCenterV() {
        var scn = battleAtDesert(startedOnDantooine("desert", "forest"));
        assertFalse(scn.LSDecisionAvailable("Battle just initiated"));
    }

    /** Rebels control three Dantooine sites, flipping Dantooine Base Operations. */
    private VirtualTableScenario moreDangerousThanYouRealize(boolean withOperationsCenter) {
        var scn = startedOnDantooine("desert", "farm", "forest");
        if (withOperationsCenter) {
            placeOnDantooine(scn, "ops");
        }
        scn.GetLSCard("objective").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        scn.MoveCardsToLocation(scn.GetLSCard("desert"), scn.GetLSCard("biggs"));
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    private void darkControls(VirtualTableScenario scn, String site, String character) {
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetDSCard(character));
    }

    @Test
    public void DantooineOperationsCenterVMakesOpponentControlThreeLocationsToFlipMoreDangerousThanYouRealizeBack() {
        var scn = moreDangerousThanYouRealize(true);
        var objective = scn.GetLSCard("objective");
        scn.MoveOutOfPlay(scn.GetLSCard("biggs"));
        scn.MoveOutOfPlay(scn.GetLSCard("leia"));
        darkControls(scn, "desert", "st1");
        darkControls(scn, "farm", "st2");
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
        darkControls(scn, "ops", "st3");
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void MoreDangerousThanYouRealizeFlipsBackWithTwoLocationsWithoutOperationsCenterV() {
        var scn = moreDangerousThanYouRealize(false);
        scn.MoveOutOfPlay(scn.GetLSCard("biggs"));
        scn.MoveOutOfPlay(scn.GetLSCard("leia"));
        darkControls(scn, "desert", "st1");
        darkControls(scn, "farm", "st2");
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void DantooineOperationsCenterVAddsDarkSideIconToDantooineOnlyWhileMoreDangerousThanYouRealizeOnTable() {
        var scn = moreDangerousThanYouRealize(true);
        var dantooine = scn.GetLSCard("dantooine");
        assertEquals(1, scn.GetIconCount(dantooine, Icon.DARK_FORCE));
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        assertEquals(0, scn.GetIconCount(dantooine, Icon.DARK_FORCE));
    }
}
