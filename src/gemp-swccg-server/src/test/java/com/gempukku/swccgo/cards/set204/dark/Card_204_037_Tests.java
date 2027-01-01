package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("bespin", "5_76");
                    put("xwing", "1_146");
                    put("plaza", "5_84");
                    put("quarters", "5_80");
                }},
                new HashMap<>() {{
                    put("bewil", "204_37");
                    put("deal", "5_115");
                    put("cloudCity", "5_165");
                    put("tie", "1_304");
                    put("interrupt", "1_249");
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
    public void CaptainBewilStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bewil").getBlueprint();

        assertEquals("Captain Bewil", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
            add(Keyword.LEADER);
        }});
    }

    /** Dark Deal is on table while Light Side occupies four Bespin locations. */
    private boolean DarkDealIsCanceled(boolean bewilAtCloudCity) {
        var scn = GetScenario();
        var bewil = scn.GetDSCard("bewil");
        var deal = scn.GetDSCard("deal");
        var cloudCity = scn.GetDSCard("cloudCity");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var trooper3 = scn.GetLSCard("trooper3");
        var bespin = scn.GetLSCard("bespin");
        var xwing = scn.GetLSCard("xwing");
        var plaza = scn.GetLSCard("plaza");
        var quarters = scn.GetLSCard("quarters");
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveLocationToTable(plaza);
        scn.MoveLocationToTable(quarters);
        scn.AttachCardsTo(cloudCity, deal);
        scn.MoveCardsToLocation(bewilAtCloudCity ? walkway : scn.GetDSStartingLocation(), bewil);
        scn.MoveCardsToLocation(bespin, xwing);
        scn.MoveCardsToLocation(walkway, trooper);
        scn.MoveCardsToLocation(plaza, trooper2);
        scn.MoveCardsToLocation(quarters, trooper3);
        scn.SkipToPhase(Phase.CONTROL);
        return deal.getZone() == Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void CaptainBewilAddsOneToBespinLocationsRequiredToCancelDarkDealAtCloudCitySite() {
        assertTrue(DarkDealIsCanceled(false));
        assertFalse(DarkDealIsCanceled(true));
    }

    @Test
    public void CaptainBewilTakesInterruptFromForcePileOncePerTurnWithDarkDealOnTable() {
        var scn = GetScenario();
        var bewil = scn.GetDSCard("bewil");
        var deal = scn.GetDSCard("deal");
        var cloudCity = scn.GetDSCard("cloudCity");
        var interrupt = scn.GetDSCard("interrupt");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(site, bewil);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(interrupt, vader);
        assertFalse(scn.DSCardActionAvailable(bewil));

        scn.AttachCardsTo(cloudCity, deal);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(bewil, "Take card into hand from Force Pile");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(interrupt);
        scn.PassAllResponses();
        assertInHand(interrupt);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(bewil));
    }
}
