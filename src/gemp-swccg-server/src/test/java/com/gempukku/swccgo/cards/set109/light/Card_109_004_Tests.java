package com.gempukku.swccgo.cards.set109.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_109_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sector", "5_77");
                    put("bay", "5_83");
                    put("corridor", "5_82");
                    put("cantina", "1_128");
                    put("endorbay", "8_76");
                    put("lando", "5_5");
                    put("luke", "1_19");
                    put("car", "5_88");
                    put("z95", "109_5");
                    put("xwing", "1_146");
                    put("falcon", "2_71");
                    put("tech1", "5_2");
                    put("tech2", "5_2");
                }},
                new HashMap<>() {{
                    put("bsystem", "5_164");
                    put("dcorridor", "5_171");
                    put("dining", "5_168");
                    put("vader", "1_168");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("tie", "1_304");
                    put("control", "4_139");
                    put("deathstar", "2_143");
                    put("superlaser", "2_161");
                    put("ignition", "2_130");
                    put("warroom", "1_287");
                    put("core", "1_283");
                    put("military", "1_286");
                    put("conference", "2_144");
                }},
                30, 30,
                new StartingSetup() { public HashMap<String, String> Cards() { return new HashMap<>() {{ put("objective", "109_4"); put("bespin", "5_76"); put("chamber", "5_78"); }}; } public void Setup(VirtualTableScenario scn) { scn.LSChooseCard(scn.GetLSCard("chamber")); } },
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void QuietMiningColonyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.ENHANCED_CLOUD_CITY, card.getExpansionSet());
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
    public void QuietMiningColonyStatsOfIndependentOperationAreCorrect() {
        var scn = GetScenario();
        var back = scn.GetLSCard("objective").getOtherSideBlueprint();

        assertEquals("Independent Operation", back.getTitle());
        assertEquals(Side.LIGHT, back.getSide());
        assertEquals(7, back.getDestiny(), scn.epsilon);
    }

    @Test
    public void QuietMiningColonyDeploysBespinSystemAndCloudCityBattlegroundSiteAtStartOfGame() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var bespin = scn.GetLSCard("bespin");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        assertInZone(Zone.LOCATIONS, bespin, chamber);
        assertInZone(Zone.SIDE_OF_TABLE, objective);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void QuietMiningColonyDeploysSiteOrCloudSectorToBespinForOneForceOncePerDeployPhase() {
        var scn = GetScenario();
        //test1: the two sites and the cloud sector of Bespin may be chosen, the sites of other planets may not
        //test2: it costs 1 Force
        //test3: only once per deploy phase
        //test4: again in your next deploy phase
        var objective = scn.GetLSCard("objective");
        var sector = scn.GetLSCard("sector");
        var bay = scn.GetLSCard("bay");
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(sector, bay, corridor);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Deploy site or cloud sector");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(sector, bay, corridor)); //test1
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(sector);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, sector);
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective)); //test3
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(objective, "Deploy site or cloud sector")); //test4
    }

    @Test
    public void QuietMiningColonyDoesNotOfferDeployWithoutForceOrOutsideDeployPhase() {
        var scn = GetScenario();
        //test1: not in the control phase
        //test2: not without 1 Force
        var objective = scn.GetLSCard("objective");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(objective)); //test1
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective)); //test2
    }

    /** Light Side Force drains; Dark Side loses all the Force it must. */
    private int DSForceLostToDrain(VirtualTableScenario scn, PhysicalCardImpl site) {
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void QuietMiningColonyOpponentLosesNoMoreThanOneForceFromYourDrainsAtBespinLocations() {
        var scn = GetScenario();
        //test1: a drain of 2 at a Cloud City site costs the opponent 1 Force
        //test2: a drain of 2 elsewhere costs the opponent 2 Force
        var corridor = scn.GetLSCard("corridor");
        var cantina = scn.GetLSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var lando = scn.GetLSCard("lando");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(corridor, luke);
        scn.MoveCardsToLocation(cantina, lando);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, DSForceLostToDrain(scn, corridor)); //test1
        scn.DSPass();
        assertEquals(2, DSForceLostToDrain(scn, cantina)); //test2
    }

    @Test
    public void QuietMiningColonyDoesNotLimitOpponentsDrainsAtBespinLocations() {
        var scn = GetScenario();
        var bespin = scn.GetLSCard("bespin");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToLocation(bespin, tie);
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(bespin);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }

    /** A cloud car controls the sector and Rebels control the sites. */
    private void ControlSectorAndSites(VirtualTableScenario scn, PhysicalCardImpl... sites) {
        var sector = scn.GetLSCard("sector");
        var car = scn.GetLSCard("car");
        scn.MoveLocationToTable(sector);
        scn.MoveCardsToLocation(sector, car);
        int i = 1;
        for (var site : sites) {
            scn.MoveCardsToLocation(site, scn.GetLSFiller(i++));
        }
    }

    @Test
    public void QuietMiningColonyFlipsWhenYouControlTheSectorAndTwoCloudCitySites() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var chamber = scn.GetLSCard("chamber");
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        ControlSectorAndSites(scn, chamber, corridor);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void QuietMiningColonyDoesNotFlipWithOnlyOneSite() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        ControlSectorAndSites(scn, chamber);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void QuietMiningColonyFlipsWithOneSiteWhileLandoIsOnCloudCity() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var chamber = scn.GetLSCard("chamber");
        var lando = scn.GetLSCard("lando");

        scn.StartGame();
        ControlSectorAndSites(scn, chamber);
        scn.MoveCardsToLocation(chamber, lando);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void QuietMiningColonyDoesNotFlipWithoutControlOfTheSector() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var chamber = scn.GetLSCard("chamber");
        var corridor = scn.GetLSCard("corridor");
        var sector = scn.GetLSCard("sector");
        var lando = scn.GetLSCard("lando");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(sector);
        scn.MoveCardsToLocation(chamber, lando);
        scn.MoveCardsToLocation(corridor, scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void QuietMiningColonyDoesNotFlipWhileOpponentControlsABespinLocation() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var chamber = scn.GetLSCard("chamber");
        var corridor = scn.GetLSCard("corridor");
        var dcorridor = scn.GetDSCard("dcorridor");
        var dining = scn.GetDSCard("dining");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(dining, trooper1);
        ControlSectorAndSites(scn, chamber, corridor);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(objective.isFlipped());
    }

    /** Plays to the Light Side control phase with Independent Operation up. */
    private void Flip(VirtualTableScenario scn) {
        var objective = scn.GetLSCard("objective");
        var chamber = scn.GetLSCard("chamber");
        var corridor = scn.GetLSCard("corridor");
        scn.MoveLocationToTable(corridor);
        ControlSectorAndSites(scn, chamber, corridor);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(objective.isFlipped());
    }

    @Test
    public void QuietMiningColonyIndependentOperationGivesImmunityToAliensCloudCarsAndIndependentStarships() {
        var scn = GetScenario();
        //test1: your alien, cloud car and [Independent] starship are immune to attrition < 4
        //test2: your Rebel, your other starship and the opponent's alien are not
        var bespin = scn.GetLSCard("bespin");
        var chamber = scn.GetLSCard("chamber");
        var lando = scn.GetLSCard("lando");
        var car = scn.GetLSCard("car");
        var z95 = scn.GetLSCard("z95");
        var xwing = scn.GetLSCard("xwing");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(chamber, lando);
        scn.MoveCardsToLocation(bespin, z95, xwing);
        var query = scn.game().getModifiersQuerying();
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), lando), scn.epsilon); //test1
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), car), scn.epsilon);
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), z95), scn.epsilon);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSFiller(1)), scn.epsilon); //test2
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), xwing), scn.epsilon);
    }

    @Test
    public void QuietMiningColonyIndependentOperationMakesYourIndependentStarshipsDeployForOneLess() {
        var scn = GetScenario();
        //test1: normal costs before flipping
        //test2: only the [Independent] starship is cheaper afterwards
        var z95 = scn.GetLSCard("z95");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToLSHand(z95, xwing);
        int cost = scn.GetDeployCost(z95);
        int otherCost = scn.GetDeployCost(xwing);
        assertEquals(2, cost); //test1
        Flip(scn);
        assertEquals(cost - 1, scn.GetDeployCost(z95)); //test2
        assertEquals(otherCost, scn.GetDeployCost(xwing));
    }

    @Test
    public void QuietMiningColonyIndependentOperationStopsOpponentCancelingDrainsWhereAnAlienControls() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var lando = scn.GetLSCard("lando");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(chamber, lando);
        scn.MoveCardsToDSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(chamber);
        scn.DSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.DSCardPlayAvailable(control));
    }

    @Test
    public void QuietMiningColonyIndependentOperationLetsOpponentCancelDrainsWithoutAnAlienThere() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var control = scn.GetDSCard("control");

        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToDSHand(control);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(chamber);
        assertTrue(scn.DSCardPlayAvailable(control));
    }

    @Test
    public void QuietMiningColonyIndependentOperationDeploysOneDockingBayFromReserveDeckForFree() {
        var scn = GetScenario();
        //test1: any docking bay may be chosen, another site may not
        //test2: no Force is used
        //test3: only once per deploy phase
        var objective = scn.GetLSCard("objective");
        var bay = scn.GetLSCard("bay");
        var endorbay = scn.GetLSCard("endorbay");

        scn.StartGame();
        Flip(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(bay, endorbay);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(objective, "Deploy docking bay");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(bay, endorbay)); //test1
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(endorbay);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, endorbay);
        assertEquals(force, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective)); //test3
    }

    @Test
    public void QuietMiningColonyIndependentOperationFlipsBackWhenOpponentControlsBespinSystem() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var bespin = scn.GetLSCard("bespin");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        Flip(scn);
        scn.MoveCardsToLocation(bespin, tie);
        scn.SkipToPhase(Phase.DRAW);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(objective.isFlipped());
    }

    /** One stormtrooper takes each site from Light Side. */
    private void DSControlsCloudCitySites(VirtualTableScenario scn, PhysicalCardImpl... sites) {
        int i = 1;
        for (var site : sites) {
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper" + i++));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToDSTurn(Phase.CONTROL);
    }

    @Test
    public void QuietMiningColonyIndependentOperationFlipsBackWhenOpponentControlsThreeCloudCitySites() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var chamber = scn.GetLSCard("chamber");
        var corridor = scn.GetLSCard("corridor");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        Flip(scn);
        scn.MoveLocationToTable(dining);
        DSControlsCloudCitySites(scn, chamber, corridor, dining);
        assertFalse(objective.isFlipped());
    }

    @Test
    public void QuietMiningColonyIndependentOperationStaysWhenOpponentControlsOnlyTwoCloudCitySites() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var chamber = scn.GetLSCard("chamber");
        var corridor = scn.GetLSCard("corridor");

        scn.StartGame();
        Flip(scn);
        DSControlsCloudCitySites(scn, chamber, corridor);
        assertTrue(objective.isFlipped());
    }

    /** Fires the superlaser at Bespin: 7 + 5 Death Star sites - total sites at Bespin. */
    private void BlowAwayBespin(VirtualTableScenario scn) {
        var deathstar = scn.GetDSCard("deathstar");
        var superlaser = scn.GetDSCard("superlaser");
        var ignition = scn.GetDSCard("ignition");
        var warroom = scn.GetDSCard("warroom");
        var core = scn.GetDSCard("core");
        var military = scn.GetDSCard("military");
        var conference = scn.GetDSCard("conference");
        var bespin = scn.GetLSCard("bespin");
        scn.MoveLocationToTable(deathstar);
        for (var site : new PhysicalCardImpl[]{warroom, core, military, conference}) {
            scn.MoveLocationToTable(site);
        }
        scn.AttachCardsTo(deathstar, superlaser);
        deathstar.setSystemOrbited("Bespin");
        scn.MoveCardsToDSHand(ignition);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(ignition);
        scn.PassAllResponses();
        scn.LSChoose("X: ");
        scn.PassAllResponses();
    }

    @Test
    public void QuietMiningColonyIsPlacedOutOfPlayWhenBespinIsBlownAway() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();
        BlowAwayBespin(scn);
        assertTrue(bespin.isBlownAway());
        assertInZone(Zone.OUT_OF_PLAY, objective);
    }

    @Test
    public void QuietMiningColonyIndependentOperationIsPlacedOutOfPlayWhenBespinIsBlownAway() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();
        Flip(scn);
        BlowAwayBespin(scn);
        for (int i = 0; i < 10 && scn.LSDecisionAvailable("Choose card to put on Lost Pile"); i++) {
            scn.LSDecided("    0");
            scn.PassAllResponses();
        }
        assertTrue(bespin.isBlownAway());
        assertInZone(Zone.OUT_OF_PLAY, objective);
    }
}
