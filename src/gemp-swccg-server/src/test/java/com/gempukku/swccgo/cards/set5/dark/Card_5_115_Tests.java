package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_115_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plaza", "5_84");
                    put("incinerator", "5_81");
                    put("corridor", "5_82");
                    put("luke", "1_19");
                    put("alter", "1_70");
                }},
                new HashMap<>() {{
                    put("deal", "5_115");
                    put("cloudcity", "5_165");
                    put("bespin", "5_164");
                    put("chamber", "5_166");
                    put("tower", "5_172");
                    put("dining", "5_168");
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
    public void DarkDealStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("deal").getBlueprint();

        assertEquals("Dark Deal", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario DSAtCloudCity(String... sites) {
        var scn = GetScenario();
        int trooper = 1;
        scn.StartGame();
        for (String name : new String[]{"bespin", "cloudcity", "chamber", "tower", "dining"})
        scn.MoveLocationToTable(scn.GetDSCard(name));
        for (String name : sites)
        scn.MoveCardsToLocation(scn.GetDSCard(name), scn.GetDSFiller(trooper++));
        return scn;
    }

    @Test
    public void DarkDealDeploysOnCloudCitySectorIfYouControlItAndThreeRelatedSites() {
        var scn = DSAtCloudCity("cloudcity", "chamber", "tower", "dining");
        var deal = scn.GetDSCard("deal");
        scn.MoveCardsToDSHand(deal);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(deal);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(scn.GetDSCard("cloudcity"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("cloudcity"), deal));
    }

    @Test
    public void DarkDealDoesNotDeployIfYouControlOnlyTwoRelatedSitesOrNotTheSector() {
        //test1: sector and two sites
        //test2: three sites without the sector
        for (String[] controlled : new String[][]{{"cloudcity", "chamber", "tower"}, {"chamber", "tower", "dining"}}) {
            var scn = DSAtCloudCity(controlled);
            scn.MoveCardsToDSHand(scn.GetDSCard("deal"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.AwaitingDSDeployPhaseActions());
            assertFalse(scn.DSDeployAvailable(scn.GetDSCard("deal")));
        }
    }

    @Test
    public void DarkDealAddsTwoToYourForceDrainsAtCloudCitySites() {
        var scn = DSAtCloudCity("chamber");
        //test1: one light icon + 2
        var chamber = scn.GetDSCard("chamber");
        scn.AttachCardsTo(scn.GetDSCard("cloudcity"), scn.GetDSCard("deal"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(chamber);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1 + 2, scn.GetForceDrainTotal()); //test1
    }

    @Test
    public void DarkDealAddsFourToYourTotalPowerAtCloudCitySitesOnly() {
        var scn = DSAtCloudCity("chamber");
        //test1: Stormtrooper 1 + 4; Luke gets nothing
        var chamber = scn.GetDSCard("chamber");
        scn.AttachCardsTo(scn.GetDSCard("cloudcity"), scn.GetDSCard("deal"));
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(1);
        scn.DSInitiateBattle(chamber);
        assertEquals(1 + 4, scn.GetDSTotalPower()); //test1
        assertEquals(3, scn.GetLSTotalPower());
    }

    @Test
    public void DarkDealIsCanceledIfOpponentOccupiesFourBespinLocationsButNotThree() {
        var scn = DSAtCloudCity("cloudcity", "chamber");
        //test1: three
        //test2: four
        var deal = scn.GetDSCard("deal");
        scn.AttachCardsTo(scn.GetDSCard("cloudcity"), deal);
        for (String name : new String[]{"plaza", "incinerator", "corridor"})
        scn.MoveLocationToTable(scn.GetLSCard(name));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetLSFiller(2));
        var third = scn.GetLSFiller(3);
        var fourth = scn.GetLSFiller(4);
        scn.MoveCardsToLSHand(third, fourth);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(third, scn.GetLSCard("incinerator"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("cloudcity"), deal)); //test1
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(fourth, scn.GetLSCard("corridor"));
        assertInZone(Zone.TOP_OF_LOST_PILE, deal); //test2
    }
}
