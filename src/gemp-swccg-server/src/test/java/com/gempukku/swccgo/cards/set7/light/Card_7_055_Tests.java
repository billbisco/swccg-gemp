package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cloud City Celebration */
public class Card_7_055_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_55"); // Cloud City Celebration
                    put("bespin", "5_76"); // Bespin
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                    put("incinerator", "5_81"); // Cloud City: Incinerator
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("motti", "1_164"); // Admiral Motti
                    put("alter", "1_234"); // Alter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityCelebrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cloud City Celebration", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    /** Rebel Troopers occupy the given number of Cloud City battleground sites, and Upper Plaza Corridor, which is not a battleground. */
    private VirtualTableScenario GetSitesOccupied(int sites) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveLocationToTable(scn.GetLSCard("incinerator"));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetLSFiller(3));
        if (sites > 0) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        if (sites > 1) scn.MoveCardsToLocation(scn.GetLSCard("incinerator"), scn.GetLSFiller(2));
        return scn;
    }

    private VirtualTableScenario GetEffectOnBespin(int sites) {
        var scn = GetSitesOccupied(sites);
        scn.AttachCardsTo(scn.GetLSCard("bespin"), scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(4), scn.GetLSFiller(5), scn.GetLSFiller(6));
        return scn;
    }
    @Test
    public void CloudCityCelebrationDeploysOnBespinWhenOccupyingTwoCloudCityBattlegroundSites() {
        var scn = GetSitesOccupied(2);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("Choose where")) scn.LSChooseCard(scn.GetLSCard("bespin"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bespin"), scn.GetLSCard("card")));
    }
    @Test
    public void CloudCityCelebrationMayNotDeployWhenOccupyingOnlyOneCloudCityBattlegroundSite() {
        var scn = GetSitesOccupied(1);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }
    @Test
    public void CloudCityCelebrationRetrievesOneForceForEachCloudCityBattlegroundSiteOccupiedOncePerControlPhase() {
        var scn = GetEffectOnBespin(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Retrieve");
        scn.PassAllResponses();
        assertEquals(lost - 2, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Retrieve"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost - 2, scn.GetLSLostPileCount());
    }
    @Test
    public void CloudCityCelebrationRetrievesOneForceWhenOnlyOneSiteIsStillOccupied() {
        var scn = GetEffectOnBespin(1);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost - 1, scn.GetLSLostPileCount());
    }
    @Test
    public void CloudCityCelebrationDoesNotRetrieveDuringOpponentsControlPhase() {
        var scn = GetEffectOnBespin(2);
        int lost = scn.GetLSLostPileCount();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost, scn.GetLSLostPileCount());
    }
    @Test
    public void CloudCityCelebrationCanceledWhenOpponentControlsTheSystem() {
        var scn = GetEffectOnBespin(2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bespin"), scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.MOVE);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void CloudCityCelebrationIsImmuneToAlter() {
        var scn = GetEffectOnBespin(2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }
}
