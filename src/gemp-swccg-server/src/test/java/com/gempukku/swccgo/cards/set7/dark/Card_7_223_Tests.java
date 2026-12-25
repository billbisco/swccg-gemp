package com.gempukku.swccgo.cards.set7.dark;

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

/** Cloud City Occupation */
public class Card_7_223_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "7_223"); // Cloud City Occupation
                    put("bespin", "5_164"); // Bespin
                    put("site", "5_170"); // Cloud City: Incinerator
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityOccupationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cloud City Occupation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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

    /** Stormtroopers occupy the given number of the planet's battleground sites. */
    private VirtualTableScenario GetSitesOccupied(int sites) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(3));
        if (sites > 0) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
        if (sites > 1) scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetDSFiller(2));
        return scn;
    }

    private VirtualTableScenario GetEffectInPlay(int sites) {
        var scn = GetSitesOccupied(sites);
        scn.AttachCardsTo(scn.GetDSCard("bespin"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }
    @Test
    public void CloudCityOccupationDeploysOnSystemWhenOccupyingTwoBattlegroundSites() {
        var scn = GetSitesOccupied(2);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("bespin"))) scn.DSChooseCard(scn.GetDSCard("bespin"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bespin"), scn.GetDSCard("card")));
    }
    @Test
    public void CloudCityOccupationMayNotDeployWhenOccupyingOnlyOneBattlegroundSite() {
        var scn = GetSitesOccupied(1);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
    }
    @Test
    public void CloudCityOccupationMakesOpponentLoseOneForceForEachBattlegroundSiteOccupiedOncePerControlPhase() {
        var scn = GetEffectInPlay(2);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "lose 2 Force");
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost + 2, scn.GetLSLostPileCount());
    }
    @Test
    public void CloudCityOccupationIsAppliedAutomaticallyAtEndOfYourControlPhase() {
        var scn = GetEffectInPlay(1);
        int lost = scn.GetLSLostPileCount();
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }
    @Test
    public void CloudCityOccupationDoesNothingDuringOpponentsControlPhase() {
        var scn = GetSitesOccupied(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.AttachCardsTo(scn.GetDSCard("bespin"), scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost, scn.GetLSLostPileCount());
    }
    @Test
    public void CloudCityOccupationCanceledWhenOpponentControlsTheSystem() {
        var scn = GetSitesOccupied(2);
        scn.AttachCardsTo(scn.GetDSCard("bespin"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("bespin"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }
    @Test
    public void CloudCityOccupationIsImmuneToAlter() {
        var scn = GetScenario();
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), "Alter"));
    }
}
