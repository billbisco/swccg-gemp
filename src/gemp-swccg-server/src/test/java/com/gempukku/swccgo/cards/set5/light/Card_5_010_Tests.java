package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("utris", "5_10");
                    put("lando", "5_5");
                    put("cctrooper", "5_3");
                    put("luke", "1_19");
                    put("chamber", "5_81");
                    put("cctrooper2", "5_3");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("moseisley", "1_295");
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
    public void TrooperUtrisMtocStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("utris").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.IMZIG, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_TROOPER);
            add(Keyword.GUARD);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void TrooperUtrisMtocDeploysOnlyOnCloudCityButMayMoveElsewhere() {
        var scn = GetScenario();
        //test1: only the Cloud City site may be chosen
        //test2: costs 3 without Lando
        var utris = scn.GetLSCard("utris");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLSHand(utris);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(utris);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation())); //test1
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), utris);
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void TrooperUtrisMtocMayMoveToSiteOutsideCloudCity() {
        var scn = GetScenario();
        var utris = scn.GetLSCard("utris");
        var moseisley = scn.GetDSCard("moseisley");
        scn.StartGame();
        scn.MoveLocationToTable(moseisley);
        scn.MoveCardsToLocation(moseisley, utris);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(1);
        scn.LSMoveCard(utris, scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), utris);
    }

    @Test
    public void TrooperUtrisMtocDeploysFreeToSameCloudCitySiteAsLando() {
        var scn = GetScenario();
        //test1: with no Force, only Lando's site may be chosen
        var utris = scn.GetLSCard("utris");
        var lando = scn.GetLSCard("lando");
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, lando);
        scn.MoveCardsToLSHand(utris);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(utris);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation())); //test1
        scn.LSChooseCard(chamber);
        scn.PassAllResponses();
        assertAtLocation(chamber, utris);
    }

    @Test
    public void TrooperUtrisMtocIsNotFreeWhileLandoIsNotOnCloudCity() {
        var scn = GetScenario();
        var utris = scn.GetLSCard("utris");
        var lando = scn.GetLSCard("lando");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lando);
        scn.MoveCardsToLSHand(utris);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(utris));
    }

    @Test
    public void TrooperUtrisMtocIsPowerPlusTwoWhenDefendingABattle() {
        var scn = GetScenario();
        var utris = scn.GetLSCard("utris");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, utris, vader);
        assertEquals(2, scn.GetPower(utris));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(2 + 2, scn.GetPower(utris));
    }

    @Test
    public void TrooperUtrisMtocHasNoPowerBonusWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var utris = scn.GetLSCard("utris");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, utris, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(2, scn.GetPower(utris));
    }

    @Test
    public void TrooperUtrisMtocMakesYourOtherCloudCityTroopersForfeitPlusTwoWherePresent() {
        var scn = GetScenario();
        //test1: another Cloud City trooper present
        //test2: not a trooper at another site, not himself, not other characters
        var utris = scn.GetLSCard("utris");
        var cctrooper = scn.GetLSCard("cctrooper");
        var cctrooper2 = scn.GetLSCard("cctrooper2");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, cctrooper, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), cctrooper2);
        assertEquals(3, scn.GetForfeit(cctrooper));
        scn.MoveCardsToLocation(site, utris);
        assertEquals(3 + 2, scn.GetForfeit(cctrooper)); //test1
        assertEquals(3, scn.GetForfeit(cctrooper2)); //test2
        assertEquals(4, scn.GetForfeit(utris));
        assertEquals(7, scn.GetForfeit(luke));
    }
}
