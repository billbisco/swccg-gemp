package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_94_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("incinerator", "5_81");
                    put("dune", "1_130");
                }},
                new HashMap<>() {{
                    put("engineer", "5_94");
                    put("dsincinerator", "5_170");
                    put("ugnaught", "5_105");
                    put("warrior", "1_194");
                    put("chamber", "5_166");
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
    public void CloudCityEngineerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("engineer").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CloudCityEngineerRaisesYourConvertedSiteToTheTopForTwoForce() {
        var scn = GetScenario();
        //test1: the opponent's Incinerator lies on top of yours before, under it afterwards
        var incinerator = scn.GetLSCard("incinerator");
        var engineer = scn.GetDSCard("engineer");
        var dsincinerator = scn.GetDSCard("dsincinerator");

        scn.StartGame();
        scn.MoveLocationToTable(dsincinerator);
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(incinerator, engineer);
        assertEquals(Zone.CONVERTED_LOCATIONS, dsincinerator.getZone()); //test1
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(engineer, "Raise converted site to the top");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(Zone.LOCATIONS, dsincinerator.getZone());
        assertEquals(Zone.CONVERTED_LOCATIONS, incinerator.getZone());
        assertAtLocation(dsincinerator, engineer);
    }

    @Test
    public void CloudCityEngineerCannotRaiseSiteThatIsNotConvertedOrWithoutTwoForce() {
        var scn = GetScenario();
        //test1: his site is not converted
        //test2: only 1 Force
        var incinerator = scn.GetLSCard("incinerator");
        var engineer = scn.GetDSCard("engineer");
        var dsincinerator = scn.GetDSCard("dsincinerator");

        scn.StartGame();
        scn.MoveLocationToTable(dsincinerator);
        scn.MoveLocationToTable(incinerator);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), engineer);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(engineer)); //test1
        scn.MoveCardsToLocation(incinerator, engineer);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(engineer)); //test2
    }

    private void CheckForceDrain(VirtualTableScenario scn, PhysicalCardImpl site, int amount) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        assertEquals(amount, scn.GetForceDrainTotal());
    }

    @Test
    public void CloudCityEngineerAddsOneToYourForceDrainAtOpponentsSiteWithScompLink() {
        var scn = GetScenario();
        var engineer = scn.GetDSCard("engineer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), engineer);
        CheckForceDrain(scn, scn.GetLSStartingLocation(), 1 + 1);
    }

    @Test
    public void CloudCityEngineerDoesNotAddToForceDrainAtOpponentsSiteWithoutScompLink() {
        var scn = GetScenario();
        var dune = scn.GetLSCard("dune");
        var engineer = scn.GetDSCard("engineer");

        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, engineer);
        CheckForceDrain(scn, dune, 1);
    }

    @Test
    public void CloudCityEngineerDoesNotAddToForceDrainAtYourOwnSiteWithScompLink() {
        var scn = GetScenario();
        var engineer = scn.GetDSCard("engineer");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, engineer);
        CheckForceDrain(scn, chamber, 1);
    }

    @Test
    public void CloudCityEngineerDoesNotAddToForceDrainAtOpponentsSiteWhereHeIsNotPresent() {
        var scn = GetScenario();
        var engineer = scn.GetDSCard("engineer");
        var warrior = scn.GetDSCard("warrior");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), warrior);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), engineer);
        CheckForceDrain(scn, scn.GetLSStartingLocation(), 1);
    }

    private void CheckUgnaughtDeployCost(VirtualTableScenario scn, PhysicalCardImpl to, int cost) {
        var ugnaught = scn.GetDSCard("ugnaught");
        scn.MoveCardsToDSHand(ugnaught);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(ugnaught);
        scn.DSChooseCard(to);
        scn.PassAllResponses();
        assertAtLocation(to, ugnaught);
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void CloudCityEngineerMakesUgnaughtsDeployMinusOneToSameCloudCitySite() {
        var scn = GetScenario();
        var engineer = scn.GetDSCard("engineer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), engineer);
        CheckUgnaughtDeployCost(scn, scn.GetLSStartingLocation(), 2 - 1);
    }

    @Test
    public void CloudCityEngineerDoesNotChangeUgnaughtDeployCostToSiteAwayFromCloudCity() {
        var scn = GetScenario();
        var engineer = scn.GetDSCard("engineer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), engineer);
        CheckUgnaughtDeployCost(scn, scn.GetDSStartingLocation(), 2);
    }

    @Test
    public void CloudCityEngineerDoesNotChangeUgnaughtDeployCostToOtherCloudCitySite() {
        var scn = GetScenario();
        var engineer = scn.GetDSCard("engineer");
        var warrior = scn.GetDSCard("warrior");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, warrior);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), engineer);
        CheckUgnaughtDeployCost(scn, chamber, 2);
    }
}
