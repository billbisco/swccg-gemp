package com.gempukku.swccgo.cards.set111.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Set Your Course For Alderaan / The Ultimate Power In The Universe */
public class Card_111_006_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "111_6"); // Set Your Course For Alderaan
                put("deathStar", "2_143"); // Death Star
                put("alderaan", "1_281"); // Alderaan
                put("bay", "1_285"); // Death Star: Docking Bay 327
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            while (scn.DSDecisionAvailable("On which side"))
                scn.DSChoose("Left");
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62"); // Revolution
                    put("dantooine", "1_122"); // Dantooine
                    put("hoth", "3_55"); // Hoth
                    put("yavin", "1_135"); // Yavin 4
                    put("yavinBay", "1_136"); // Yavin 4: Docking Bay
                    put("warRoom", "1_139"); // Yavin 4: Massassi War Room
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("attack", "2_42"); // Attack Run
                    put("trench", "2_62"); // Death Star: Trench
                }},
                new HashMap<>() {{
                    put("laser", "2_161"); // Superlaser
                    put("ignition", "2_130"); // Commence Primary Ignition
                    put("ignition2", "2_130"); // Commence Primary Ignition
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("core", "1_283"); // Death Star: Central Core
                    put("level4", "1_286"); // Death Star: Level 4 Military Corridor
                    put("warRoom2", "1_287"); // Death Star: War Room
                    put("dsTrooper", "1_170"); // Death Star Trooper
                    put("deathStarII", "9_142"); // Death Star II
                    put("vader", "1_168"); // Darth Vader
                    put("tatooine", "1_289"); // Tatooine
                    put("coruscant", "7_275"); // Coruscant
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("tie", "1_304"); // TIE Fighter
                    put("victory", "2_155"); // Victory-Class Star Destroyer
                    put("imperial", "1_302"); // Imperial-Class Star Destroyer
                    put("executor", "4_167"); // Executor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, OBJECTIVE,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SetYourCourseForAlderaanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("Set Your Course For Alderaan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** The armed Death Star with its sites, orbiting the given system. */
    private void Arm(VirtualTableScenario scn, String orbited) {
        for (String site : new String[]{"corridor", "core", "level4", "warRoom2"})
            scn.MoveLocationToTable(scn.GetDSCard(site));
        scn.AttachCardsTo(scn.GetDSCard("deathStar"), scn.GetDSCard("laser"));
        scn.GetDSCard("deathStar").setSystemOrbited(orbited);
    }

    private void Fire(VirtualTableScenario scn, String ignition) {
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard(ignition));
        scn.PassAllResponses();
    }

    /** Alderaan is blown away in Dark's first control phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        Arm(scn, "Alderaan");
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToPhase(Phase.CONTROL);
        Fire(scn, "ignition");
        assertTrue(scn.GetDSCard("alderaan").isBlownAway());
        assertTrue(scn.GetDSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void SetYourCourseForAlderaanDeploysItsLocations() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("deathStar"), scn.GetDSCard("alderaan"), scn.GetDSCard("bay"));
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void SetYourCourseForAlderaanCancelsRevolutionOnBothSides() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetScenario();
            if (!flipped)
                scn.StartGame();
            var revolution = scn.GetLSCard("revolution");
            scn.MoveCardsToLSHand(revolution);
            scn.SkipToLSTurn();
            scn.LSActivateForceCheat(3);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.LSDeployCard(revolution);
            scn.LSChooseCard(scn.GetDSCard("bay"));
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, revolution);
        }
    }

    @Test
    public void SetYourCourseForAlderaanLimitsTargetsOfCommencePrimaryIgnition() {
        for (String name : new String[]{"dantooine", "hoth", "yavin"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard(name));
            Arm(scn, scn.GetLSCard(name).getTitle());
            scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
            scn.SkipToPhase(Phase.CONTROL);
            assertTrue(scn.AwaitingDSControlPhaseActions());
            assertEquals(!name.equals("dantooine"), scn.DSCardPlayAvailable(scn.GetDSCard("ignition")));
        }
    }

    @Test
    public void TheUltimatePowerInTheUniverseStillLimitsTargetsOfCommencePrimaryIgnition() {
        var scn = GetFlippedScenario();
        scn.MoveLocationToTable(scn.GetLSCard("dantooine"));
        scn.GetDSCard("deathStar").setSystemOrbited("Dantooine");
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition2"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ignition2")));
    }

    @Test
    public void SetYourCourseForAlderaanTakesCardWithDeathStarInTitleIntoHandOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetDSCard("objective");
        var trooper = scn.GetDSCard("dsTrooper");
        scn.StartGame();
        // not among the cards that are activated
        scn.MoveCardsToBottomOfDSReserveDeck(trooper, scn.GetDSCard("corridor"), scn.GetDSCard("deathStarII"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Take card into hand");
        assertTrue(DSMayChoose(scn, trooper));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("corridor")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("deathStarII")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("laser")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("vader")));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertInHand(trooper);

        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    @Test
    public void SetYourCourseForAlderaanStopsYouFromForceDrainingAtAlderaan() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("alderaan"), scn.GetDSCard("imperial"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(scn.GetDSCard("alderaan")));
        assertTrue(scn.DSForceDrainAvailable(scn.GetDSCard("tatooine")));
    }

    @Test
    public void SetYourCourseForAlderaanCancelsYourForceDrainsAtDeathStarSitesUntilItFlips() {
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = flipped ? GetFlippedScenario() : GetScenario();
            if (!flipped)
                scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSFiller(1));
            scn.SkipToLSTurn();
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetDSCard("bay"));
            scn.PassAllResponses();
            assertEquals(flipped, scn.AwaitingLSForceLossPayment());
        }
    }

    @Test
    public void SetYourCourseForAlderaanCancelsOnlyBattleDamageAgainstYouAtDeathStarSites() {
        //test1: Dark loses the battle at a Death Star site
        //test2: Dark loses the battle at another site
        //test3: Light loses the battle at a Death Star site
        for (int test = 1; test <= 3; ++test) {
            var scn = GetScenario();
            scn.StartGame();
            var site = test == 2 ? scn.GetLSStartingLocation() : scn.GetDSCard("bay");
            scn.MoveCardsToLocation(site, test == 3 ? scn.GetLSFiller(1) : scn.GetLSCard("luke"),
                    test == 3 ? scn.GetDSCard("vader") : scn.GetDSFiller(1));
            scn.EnsureDSForcePile(2);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.SkipToDamageSegment(false);
            // without damage to pay the battle is over
            assertEquals(test != 1, scn.IsActiveBattle());
            if (test == 2)
                assertEquals(2, scn.GetUnpaidDSBattleDamage());
            if (test == 3)
                assertEquals(5, scn.GetUnpaidLSBattleDamage());
        }
    }

    @Test
    public void TheUltimatePowerInTheUniverseDeploysBattlegroundSystemFromReserveDeckOncePerDeployPhase() {
        var scn = GetFlippedScenario();
        var objective = scn.GetDSCard("objective");
        var tatooine = scn.GetDSCard("tatooine");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(objective, "Deploy battleground system");
        assertTrue(DSMayChoose(scn, tatooine));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("coruscant"))); // Dark Side icons only
        assertFalse(DSMayChoose(scn, scn.GetDSCard("camp"))); // a battleground, but a site
        scn.DSChooseCard(tatooine);
        while (scn.DSDecisionAvailable("side"))
            scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, tatooine);

        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(objective));
    }

    /** What the Star Destroyer costs to deploy to the given system. */
    private int GetPaidDeployCost(boolean flipped, String starship, String system) {
        var scn = flipped ? GetFlippedScenario() : GetScenario();
        if (!flipped)
            scn.StartGame();
        if (system.equals("tatooine"))
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard(starship));
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(starship), scn.GetDSCard(system));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void TheUltimatePowerInTheUniverseMakesStarDestroyersDeployForLessToDeathStar() {
        // Imperial-Class Star Destroyer prints deploy 8, Victory-Class Star Destroyer 6
        assertEquals(8, GetPaidDeployCost(false, "imperial", "deathStar"));
        assertEquals(8 - 2, GetPaidDeployCost(true, "imperial", "deathStar"));
        assertEquals(6 - 1, GetPaidDeployCost(true, "victory", "deathStar"));
        assertEquals(8, GetPaidDeployCost(true, "imperial", "tatooine"));
    }

    private int GetForceDrain(String starship) {
        var scn = GetFlippedScenario();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard(starship));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("tatooine"));
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void TheUltimatePowerInTheUniverseAddsToForceDrainsAtBattlegroundSystemsWithStarDestroyer() {
        // Tatooine has one Light Side icon
        assertEquals(1, GetForceDrain("tie"));
        assertEquals(1 + 1, GetForceDrain("victory"));
        assertEquals(1 + 2, GetForceDrain("imperial"));
        assertEquals(1 + 2, GetForceDrain("executor"));
    }

    @Test
    public void TheUltimatePowerInTheUniverseAddsThreeForEachOpponentsYavin4SiteWhenYavin4IsBlownAway() {
        var scn = GetFlippedScenario();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("yavinBay"));
        scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
        scn.GetDSCard("deathStar").setSystemOrbited("Yavin 4");
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition2"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn();
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        int reserve = scn.GetLSReserveDeckCount();
        Fire(scn, "ignition2");
        // Light's choice of Z does not matter here: both are 2
        scn.LSExpectDecision("Choose value for Z");
        scn.LSDecided(0);
        scn.PassAllResponses();
        while (scn.LSDecisionAvailable("Lost Pile")) {
            scn.LSDecided(scn.LSGetADParamAsList("cardId").getFirst());
            scn.PassAllResponses();
        }
        scn.LSPayRemainingForceLossFromReserveDeck();
        // 2 for each of the 5 Light Side icons at Yavin 4 locations, and 3 for each of the 2 sites
        assertEquals(2 * 5 + 3 * 2, reserve - scn.GetLSReserveDeckCount());
    }

    @Test
    public void TheUltimatePowerInTheUniverseIsPlacedOutOfPlayWhenDeathStarIsBlownAway() {
        var scn = GetFlippedScenario();
        var deathStar = scn.GetDSCard("deathStar");
        var trench = scn.GetLSCard("trench");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, scn.GetLSCard("attack"));
        scn.MoveCardsToLocation(deathStar, xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("luke"));
        scn.AttachCardsTo(xwing, scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(6), scn.GetLSDestiny(7));
        scn.LSUseCardAction(scn.GetLSCard("attack"), "Attempt to 'blow away' Death Star");
        scn.PassAllResponses();
        scn.LSExpectDecision("provide cover");
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        while (scn.GetCurrentDecision().getText().contains("Lost Pile")) {
            String player = scn.GetDecidingPlayer();
            scn.PlayerDecided(player, scn.GetADParam(player, "cardId")[0]);
            scn.PassAllResponses();
        }

        assertTrue(deathStar.isBlownAway());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("objective"));
    }
}
