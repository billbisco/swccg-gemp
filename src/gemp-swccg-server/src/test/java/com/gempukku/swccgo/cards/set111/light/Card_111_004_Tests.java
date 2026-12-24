package com.gempukku.swccgo.cards.set111.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_111_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("warroom", "1_139");
                    put("throne", "1_138");
                    put("jungle", "1_137");
                    put("ruins", "2_68");
                    put("briefing", "2_67");
                    put("revolution", "1_62");
                    put("tech", "2_19");
                    put("run", "2_42");
                    put("torpedoes", "1_158");
                    put("deathstar", "7_117");
                    put("trench", "2_62");
                    put("xwing", "1_146");
                    put("red1", "9_81");
                    put("wedge", "9_31");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("war", "1_287");
                    put("corridor", "1_286");
                    put("djungle", "1_298");
                    put("tie", "1_304");
                    put("vader", "1_168");
                    put("watto", "11_65");
                }},
                30, 30,
                new StartingSetup() { public HashMap<String, String> Cards() { return new HashMap<>() {{ put("objective", "111_4"); put("yavin", "1_135"); put("bay", "1_136"); }}; } public void Setup(VirtualTableScenario scn) { } },
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MassassiBaseOperationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.THIRD_ANTHOLOGY, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MassassiBaseOperationsStatsOfOneInAMillionAreCorrect() {
        var scn = GetScenario();
        var back = scn.GetLSCard("objective").getOtherSideBlueprint();

        assertEquals("One In A Million", back.getTitle());
        assertEquals(Side.LIGHT, back.getSide());
        assertEquals(7, back.getDestiny(), scn.epsilon);
    }

    @Test
    public void MassassiBaseOperationsDeploysYavin4SystemAndDockingBayAtStartOfGame() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var bay = scn.GetLSCard("bay");
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        assertInZone(Zone.LOCATIONS, yavin, bay);
        assertInZone(Zone.SIDE_OF_TABLE, objective);
        assertFalse(objective.isFlipped());
    }

        private void Flip(VirtualTableScenario scn) {
            scn.MoveLocationToTable(scn.GetLSCard("ruins"));
            scn.MoveLocationToTable(scn.GetLSCard("throne"));
            scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSFiller(1));
            scn.MoveCardsToLocation(scn.GetLSCard("ruins"), scn.GetLSFiller(2));
            scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSFiller(3));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertTrue(scn.GetLSCard("objective").isFlipped());
        }

    @Test
    public void MassassiBaseOperationsForbidsForceDrainsAtYavin4SitesAndRevolution() {
        var scn = GetScenario();
        //test1: Light Side controls Yavin 4: Docking Bay and the War Room but may not Force drain there
        //test2: Light Side may still Force drain elsewhere
        //test3: Light Side may not play Revolution
        var bay = scn.GetLSCard("bay");
        var jungle = scn.GetLSCard("jungle");
        var revolution = scn.GetLSCard("revolution");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(bay, scn.GetLSFiller(2));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(3));
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(jungle)); //test1
        assertFalse(scn.LSForceDrainAvailable(bay));
        assertTrue(scn.LSForceDrainAvailable(site)); //test2
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        assertFalse(scn.LSDeployAvailable(revolution)); //test3
    }

    @Test
    public void MassassiBaseOperationsRestrictionsLastForRemainderOfGameAfterFlipping() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        var throne = scn.GetLSCard("throne");
        var revolution = scn.GetLSCard("revolution");

        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLSHand(revolution);
        assertFalse(scn.LSForceDrainAvailable(throne));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(revolution));
    }

    @Test
    public void MassassiBaseOperationsLimitsYourForceGenerationToOneFromEachYavin4Site() {
        var scn = GetScenario();
        //test1: a Yavin 4 site with two Light Side icons gives you 1 Force
        //test2: not after flipping
        var warroom = scn.GetLSCard("warroom");

        scn.StartGame();
        var query = scn.game().getModifiersQuerying();
        scn.MoveLocationToTable(warroom);
        int icons = scn.GetLSIconsOnLocation(warroom);
        assertTrue(icons > 1);
        assertEquals(1, query.getForceGenerationFromLocation(scn.gameState(), warroom, scn.LS), scn.epsilon); //test1
        Flip(scn);
        assertEquals(icons, query.getForceGenerationFromLocation(scn.gameState(), warroom, scn.LS), scn.epsilon); //test2
    }

    @Test
    public void MassassiBaseOperationsDeploysOneYavin4SiteFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var jungle = scn.GetLSCard("jungle");
        var ruins = scn.GetLSCard("ruins");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(jungle, ruins, xwing);
        scn.LSUseCardAction(objective, "Deploy Yavin 4 site");
        scn.LSChooseCard(jungle);
        scn.LSChoose("Right");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, jungle);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy Yavin 4 site"));
    }

    @Test
    public void MassassiBaseOperationsMakesEachImperialDeployPlusTwoToYavin4() {
        var scn = GetScenario();
        //test1: Vader (6) costs 8 at a Yavin 4 site
        //test2: Watto (2), not an Imperial, costs 2
        var vader = scn.GetDSCard("vader");
        var watto = scn.GetDSCard("watto");
        var djungle = scn.GetDSCard("djungle");

        scn.StartGame();
        scn.MoveLocationToTable(djungle);
        scn.MoveCardsToLocation(djungle, scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(vader, watto);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(vader, djungle);
        assertEquals(force - 8, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(watto, djungle);
        assertEquals(force - 10, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void MassassiBaseOperationsDoesNotChangeImperialDeployCostElsewhere() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSHand(vader);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(vader, scn.GetDSStartingLocation());

        assertEquals(force - 6, scn.GetDSForcePileCount());
    }

    @Test
    public void MassassiBaseOperationsFlipsWhenYouControlThreeYavin4SitesAndOpponentDoesNot() {
        var scn = GetScenario();
        //test1: two sites are not enough
        //test2: three are
        var objective = scn.GetLSCard("objective");
        var warroom = scn.GetLSCard("warroom");
        var throne = scn.GetLSCard("throne");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(bay, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(warroom, scn.GetLSFiller(2));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(objective.isFlipped()); //test1
        scn.MoveCardsToLocation(throne, scn.GetLSFiller(3));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped()); //test2
    }

    @Test
    public void MassassiBaseOperationsDoesNotFlipWhileOpponentAlsoControlsThreeYavin4Sites() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var warroom = scn.GetLSCard("warroom");
        var throne = scn.GetLSCard("throne");
        var bay = scn.GetLSCard("bay");
        var jungle = scn.GetLSCard("jungle");
        var ruins = scn.GetLSCard("ruins");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(ruins);
        scn.MoveLocationToTable(scn.GetLSCard("briefing"));
        scn.MoveCardsToLocation(bay, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(warroom, scn.GetLSFiller(2));
        scn.MoveCardsToLocation(throne, scn.GetLSFiller(3));
        scn.MoveCardsToLocation(jungle, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(ruins, scn.GetDSFiller(2));
        scn.MoveCardsToLocation(scn.GetLSCard("briefing"), vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(objective.isFlipped());

        scn.MoveCardsToDSHand(vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void MassassiBaseOperationsTakesRebelTechDeathStarAttackRunOrProtonTorpedoesIntoHandOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var tech = scn.GetLSCard("tech");
        var run = scn.GetLSCard("run");
        var torpedoes = scn.GetLSCard("torpedoes");
        var deathstar = scn.GetLSCard("deathstar");
        var xwing = scn.GetLSCard("xwing");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        Flip(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(tech, run, torpedoes, deathstar, xwing, blaster);
        scn.LSUseCardAction(objective, "Take card into hand");
        assertEquals(4, scn.LSGetSelectableCount());
        scn.LSChooseCard(deathstar);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, deathstar);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Take card into hand"));
    }

    @Test
    public void MassassiBaseOperationsLetsDeathStarDeployWithoutCompletingDeathStarPlansOnlyWhenFlipped() {
        var scn = GetScenario();
        var deathstar = scn.GetLSCard("deathstar");

        scn.StartGame();
        scn.MoveCardsToLSHand(deathstar);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(deathstar));

        scn.SkipToDSTurn();
        Flip(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(deathstar));
    }

    @Test
    public void MassassiBaseOperationsAddsThreeToYourTotalPowerInBattlesAtSystemsOnly() {
        var scn = GetScenario();
        var yavin = scn.GetLSCard("yavin");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(yavin, xwing, tie);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(yavin);
        scn.PassAllResponses();
        assertEquals(scn.GetPower(xwing) + 3, scn.GetLSTotalPower());
        assertEquals(scn.GetPower(tie), scn.GetDSTotalPower());
    }

    @Test
    public void MassassiBaseOperationsDoesNotAddToYourTotalPowerInBattlesAtSites() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        Flip(scn);
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();

        assertEquals(3, scn.GetLSTotalPower());
    }


        /** Wedge's Attack Run (7 + 7 + 3 + Yavin 4 sites) blows the Death Star away; returns the Force Dark Side must lose. */
        private int BlowAwayDeathStar(VirtualTableScenario scn) {
            var deathstar = scn.GetLSCard("deathstar");
            var trench = scn.GetLSCard("trench");
            var red1 = scn.GetLSCard("red1");
            scn.MoveLocationToTable(deathstar);
            scn.MoveLocationToTable(trench);
            scn.MoveLocationToTable(scn.GetDSCard("war"));
            scn.MoveLocationToTable(scn.GetDSCard("corridor"));
            scn.AttachCardsTo(trench, scn.GetLSCard("run"));
            scn.MoveCardsToLSHand(scn.GetLSCard("wedge"));
            scn.MoveCardsToLocation(deathstar, red1);
            scn.BoardAsPilot(red1, scn.GetLSCard("wedge"));
            scn.AttachCardsTo(red1, scn.GetLSCard("torpedoes"));
            scn.SkipToPhase(Phase.MOVE);
            scn.PrepareLSDestiny(7);
            scn.PrepareLSDestiny(6);
            scn.LSUseCardAction(scn.GetLSCard("run"));
            scn.PassAllResponses();
            scn.LSExpectDecision("Choose provide cover action");
            scn.PassResponses("Choose provide cover action");
            scn.PassAllResponses();
            int lost = scn.GetDSLostPileCount();
            scn.DSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertTrue(scn.game().getModifiersQuerying().isBlownAway(scn.gameState(), com.gempukku.swccgo.filters.Filters.title(Title.Death_Star, true)));
            return scn.GetDSLostPileCount() - lost;
        }

    @Test
    public void MassassiBaseOperationsAddsThreeToForceLostForEachOfOpponentsDeathStarSitesWhenBlownAway() {
        var scn = GetScenario();
        //test1: with two Dark Side Death Star sites, 6 more Force is lost than while the front side is up

        scn.StartGame();
        Flip(scn);
        int flipped = BlowAwayDeathStar(scn);

        var front = GetScenario();
        front.StartGame();
        front.SkipToLSTurn(Phase.CONTROL);
        assertFalse(front.GetLSCard("objective").isFlipped());
        int notFlipped = BlowAwayDeathStar(front);

        assertEquals(notFlipped + 6, flipped); //test1
    }

    @Test
    public void MassassiBaseOperationsAddsTwoToForceDrainsAtBattlegroundSystemsAfterDeathStarIsBlownAway() {
        var scn = GetScenario();
        //test1: no bonus before the Death Star is 'blown away'
        //test2: +2 afterwards with a pilot character aboard your starfighter
        //test3: nothing without a pilot character aboard
        var yavin = scn.GetLSCard("yavin");
        var red1 = scn.GetLSCard("red1");
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        var query = scn.game().getModifiersQuerying();
        Flip(scn);
        scn.MoveCardsToLSHand(wedge);
        scn.MoveCardsToLocation(yavin, red1);
        scn.BoardAsPilot(red1, wedge);
        float before = query.getForceDrainAmount(scn.gameState(), yavin, scn.LS);
        assertEquals(scn.GetDSIconsOnLocation(yavin), before, scn.epsilon); //test1
        BlowAwayDeathStar(scn);

        scn.MoveCardsToLSHand(wedge);
        scn.MoveCardsToLocation(yavin, red1);
        assertEquals(before, query.getForceDrainAmount(scn.gameState(), yavin, scn.LS), scn.epsilon); //test3
        scn.BoardAsPilot(red1, wedge);
        assertEquals(before + 2, query.getForceDrainAmount(scn.gameState(), yavin, scn.LS), scn.epsilon); //test2
    }
}
