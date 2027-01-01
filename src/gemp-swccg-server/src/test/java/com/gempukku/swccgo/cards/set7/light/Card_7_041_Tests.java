package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("edian", "7_41");
                    put("lando", "5_5");
                    put("trooper1", "5_3");
                    put("trooper2", "5_3");
                    put("trooper3", "5_3");
                    put("bespin", "5_76");
                    put("chamber", "5_78");
                    put("luke", "1_19");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("dstrooper", "5_95");
                    put("vader", "1_168");
                    put("dslando", "5_99");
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
    public void SergeantEdianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("edian").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_TROOPER);
        }});
    }

    /** Deploys Edian to the site and returns the Force used. */
    private int ForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl site) {
        var edian = scn.GetLSCard("edian");
        scn.MoveCardsToLSHand(edian);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(edian, site);
        assertAtLocation(site, edian);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SergeantEdianDeploysFreeToCloudCityWhenYourLandoIsAtRelatedSite() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, lando);
        assertEquals(0, ForceUsedToDeploy(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void SergeantEdianDeploysFreeToCloudCityWhenYourLandoIsAtBespinSystem() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var bespin = scn.GetLSCard("bespin");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, falcon);
        scn.BoardAsPilot(falcon, lando);
        assertEquals(0, ForceUsedToDeploy(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void SergeantEdianIsNotFreeWithoutLandoOnRelatedLocation() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lando);
        assertEquals(2, ForceUsedToDeploy(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void SergeantEdianIsNotFreeForOpponentsLando() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var dslando = scn.GetDSCard("dslando");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, dslando);
        assertEquals(2, ForceUsedToDeploy(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void SergeantEdianIsNotFreeAwayFromCloudCity() {
        var scn = GetScenario();
        var lando = scn.GetLSCard("lando");
        var chamber = scn.GetLSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, lando);
        assertEquals(2, ForceUsedToDeploy(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void SergeantEdianIsPowerPlusTwoOnCloudCityOnly() {
        var scn = GetScenario();
        var edian = scn.GetLSCard("edian");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), edian);
        assertEquals(4, scn.GetPower(edian));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), edian);
        assertEquals(2, scn.GetPower(edian));
    }

    /** Light Side draws a 3; returns the total. */
    private int TotalDestinyInBattleWithDestinyOf3(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void SergeantEdianAddsOneToTotalBattleDestinyForEachOfYourOtherCloudCityTroopersInBattle() {
        var scn = GetScenario();
        //test1: two other troopers in the battle add 2; Edian, a trooper elsewhere and the opponent's trooper add nothing
        var edian = scn.GetLSCard("edian");
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetLSCard("chamber");
        var dstrooper = scn.GetDSCard("dstrooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, trooper3);
        scn.MoveCardsToLocation(site, edian, trooper1, trooper2, luke, dstrooper, vader);
        assertEquals(3 + 2, TotalDestinyInBattleWithDestinyOf3(scn, site)); //test1
    }

    @Test
    public void SergeantEdianAddsNothingToBattleDestinyAwayFromCloudCity() {
        var scn = GetScenario();
        var edian = scn.GetLSCard("edian");
        var trooper1 = scn.GetLSCard("trooper1");
        var trooper2 = scn.GetLSCard("trooper2");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, edian, trooper1, trooper2, luke, vader);
        assertEquals(3, TotalDestinyInBattleWithDestinyOf3(scn, site));
    }
}
