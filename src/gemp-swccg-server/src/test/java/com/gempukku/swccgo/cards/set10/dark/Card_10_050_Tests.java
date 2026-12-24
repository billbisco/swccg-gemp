package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "7_156");
                    put("speeder2", "7_156");
                    put("momaw", "1_20");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("combo", "10_50");
                    put("tatooine", "1_289");
                    put("deathstar", "2_143");
                    put("bantha", "1_307");
                    put("atst", "8_171");
                    put("garindan", "1_177");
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
    public void SunsdownAndTooColdForSpeedersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals("Sunsdown & Too Cold For Speeders", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario comboOnTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.AttachCardsTo(scn.GetDSCard("tatooine"), scn.GetDSCard("combo"));
        return scn;
    }

    @Test
    public void SunsdownAndTooColdForSpeedersHasBothTitles() {
        var scn = GetScenario();
        assertTrue(Filters.title(Title.Sunsdown).accepts(scn.game(), scn.GetDSCard("combo")));
        assertTrue(Filters.title(Title.Too_Cold_For_Speeders).accepts(scn.game(), scn.GetDSCard("combo")));
    }

    @Test
    public void SunsdownAndTooColdForSpeedersDeploysOnAnyPlanetSystemOnly() {
        var scn = GetScenario();
        var combo = scn.GetDSCard("combo");
        var tatooine = scn.GetDSCard("tatooine");
        var deathStar = scn.GetDSCard("deathstar");
        scn.MoveCardsToDSHand(combo);
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(deathStar);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(combo);
        assertTrue(scn.DSHasCardChoiceAvailable(tatooine));
        assertTrue(scn.DSHasCardChoicesNotAvailable(deathStar, scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tatooine, combo));
    }

    @Test
    public void SunsdownAndTooColdForSpeedersCausesNighttimeConditionsAtRelatedSitesOnly() {
        var scn = comboOnTatooine();
        assertTrue(scn.IsNighttimeAt(scn.GetDSStartingLocation()));
        assertFalse(scn.IsNighttimeAt(scn.GetLSStartingLocation()));
    }

    @Test
    public void SunsdownAndTooColdForSpeedersZeroesBothPlayersNonCreatureVehiclesAtRelatedSites() {
        var scn = comboOnTatooine();
        var speeder = scn.GetLSCard("speeder");
        var elsewhere = scn.GetLSCard("speeder2");
        var atst = scn.GetDSCard("atst");
        var bantha = scn.GetDSCard("bantha");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder, atst, bantha, vader);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), elsewhere);

        for (var vehicle : new PhysicalCardImpl[]{speeder, atst}) {
            assertEquals(0, scn.GetPower(vehicle));
            assertEquals(0, scn.GetManeuver(vehicle));
            assertEquals(0, scn.GetLandspeed(vehicle));
        }
        assertEquals(3, scn.GetPower(elsewhere));
        assertEquals(4, scn.GetManeuver(elsewhere));
        assertEquals(4, scn.GetLandspeed(elsewhere));
        assertEquals(1, scn.GetPower(bantha));
        assertEquals(2, scn.GetManeuver(bantha));
        assertEquals(1, scn.GetLandspeed(bantha));
        assertEquals(6, scn.GetPower(vader));
    }

    @Test
    public void SunsdownAndTooColdForSpeedersMakesBothPlayersSpiesDeployMinusOneToRelatedSites() {
        var scn = comboOnTatooine();
        var tatooineSite = scn.GetDSStartingLocation();
        var garindan = scn.GetDSCard("garindan");
        var momaw = scn.GetLSCard("momaw");
        scn.MoveCardsToDSHand(garindan, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(momaw);
        scn.DSActivateForceCheat(10);
        scn.LSActivateForceCheat(10);

        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(garindan, tatooineSite);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("vader"), tatooineSite);
        assertEquals(force - 7, scn.GetDSForcePileCount());

        scn.SkipToLSTurn(Phase.DEPLOY);
        force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(momaw, tatooineSite);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void SunsdownAndTooColdForSpeedersDoesNotReduceSpiesAtUnrelatedSites() {
        var scn = comboOnTatooine();
        var garindan = scn.GetDSCard("garindan");
        scn.MoveCardsToDSHand(garindan);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(garindan, scn.GetLSStartingLocation());
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void SunsdownAndTooColdForSpeedersAddsOneDestinyToPowerOnlyForBothSidesInBattlesAtRelatedSites() {
        var scn = comboOnTatooine();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertEquals(1, scn.GetDSTotalPower());
        assertEquals(1, scn.GetLSTotalPower());
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        com.gempukku.swccgo.framework.ZzD.d(scn,"1");
        scn.PassDestinyDrawResponses();
        com.gempukku.swccgo.framework.ZzD.d(scn,"2");
        scn.PassDestinyDrawResponses();
        com.gempukku.swccgo.framework.ZzD.d(scn,"3");
        assertEquals(6, scn.GetDSTotalPower());
        assertEquals(4, scn.GetLSTotalPower());
        assertEquals(0, scn.GetDSTotalDestiny());
        assertEquals(0, scn.GetLSTotalDestiny());
    }

    @Test
    public void SunsdownAndTooColdForSpeedersAddsNoDestinyToPowerAtUnrelatedSites() {
        var scn = comboOnTatooine();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(1, scn.GetDSTotalPower());
        assertEquals(1, scn.GetLSTotalPower());
    }
}
