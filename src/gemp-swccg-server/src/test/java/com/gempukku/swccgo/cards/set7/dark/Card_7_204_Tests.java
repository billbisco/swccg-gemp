package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_204_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lslando", "5_5");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("merril", "7_204");
                    put("lando", "5_99");
                    put("trooper", "5_95");
                    put("guard", "5_95");
                    put("stormtrooper", "1_194");
                    put("casino", "5_168");
                    put("bespin", "5_164");
                    put("ship", "1_302");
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
    public void SergeantMerrilStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("merril").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.CLOUD_CITY_TROOPER);
        }});
    }

    /** Dark Side deploys Merril to the site and it costs exactly this much Force. */
    private void DSDeploysMerril(VirtualTableScenario scn, PhysicalCardImpl site, int cost) {
        var merril = scn.GetDSCard("merril");
        scn.MoveCardsToDSHand(merril);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(merril, site);
        assertAtLocation(site, merril);
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void SergeantMerrilDeploysFreeToCloudCityWhenYourLandoAtRelatedSite() {
        var scn = GetScenario();
        var lando = scn.GetDSCard("lando");
        var casino = scn.GetDSCard("casino");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(casino, lando);
        DSDeploysMerril(scn, chasm, 0);
    }

    @Test
    public void SergeantMerrilDeploysFreeToCloudCityWhenYourLandoAtRelatedSystem() {
        var scn = GetScenario();
        var lando = scn.GetDSCard("lando");
        var bespin = scn.GetDSCard("bespin");
        var ship = scn.GetDSCard("ship");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, ship);
        scn.BoardAsPassenger(ship, lando);
        DSDeploysMerril(scn, chasm, 0);
    }

    @Test
    public void SergeantMerrilDeploysForFullCostWithoutYourLandoAtRelatedLocation() {
        var scn = GetScenario();
        //test1: Light Side's Lando does not count
        var lslando = scn.GetLSCard("lslando");
        var casino = scn.GetDSCard("casino");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(casino, lslando);
        DSDeploysMerril(scn, chasm, 2); //test1
    }

    @Test
    public void SergeantMerrilDeploysForFullCostAwayFromCloudCity() {
        var scn = GetScenario();
        var lando = scn.GetDSCard("lando");
        var casino = scn.GetDSCard("casino");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(casino, lando);
        DSDeploysMerril(scn, site, 2);
    }

    @Test
    public void SergeantMerrilPowerPlusTwoOnCloudCity() {
        var scn = GetScenario();
        var merril = scn.GetDSCard("merril");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, merril);
        assertEquals(2, scn.GetPower(merril));
        scn.MoveCardsToLocation(chasm, merril);
        assertEquals(4, scn.GetPower(merril));
    }

    /** Dark Side starts a battle at the site, draws this destiny and gets this total. */
    private void DSBattlesAndDraws(VirtualTableScenario scn, PhysicalCardImpl site, int drawn, int total) {
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(drawn);
        scn.SkipToDamageSegment(true);
        assertEquals(total, scn.GetDSTotalDestiny());
    }

    @Test
    public void SergeantMerrilAddsOneToTotalBattleDestinyForEachOtherCloudCityTrooperInBattle() {
        var scn = GetScenario();
        //test1: two other Cloud City troopers; the stormtrooper and Merril himself do not count
        var luke = scn.GetLSCard("luke");
        var merril = scn.GetDSCard("merril");
        var lando = scn.GetDSCard("lando");
        var trooper = scn.GetDSCard("trooper");
        var guard = scn.GetDSCard("guard");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, merril, trooper, guard, stormtrooper, lando, luke);
        DSBattlesAndDraws(scn, chasm, 3, 3 + 2); //test1
    }

    @Test
    public void SergeantMerrilAddsNothingForCloudCityTroopersElsewhere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var merril = scn.GetDSCard("merril");
        var lando = scn.GetDSCard("lando");
        var trooper = scn.GetDSCard("trooper");
        var casino = scn.GetDSCard("casino");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(casino, trooper);
        scn.MoveCardsToLocation(chasm, merril, lando, luke);
        DSBattlesAndDraws(scn, chasm, 3, 3);
    }

    @Test
    public void SergeantMerrilAddsNothingToBattleDestinyAwayFromCloudCity() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var merril = scn.GetDSCard("merril");
        var lando = scn.GetDSCard("lando");
        var trooper = scn.GetDSCard("trooper");
        var guard = scn.GetDSCard("guard");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, merril, trooper, guard, lando, luke);
        DSBattlesAndDraws(scn, site, 3, 3);
    }
}
