package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Death Star Sentry */
public class Card_1_213_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("far", "2_144"); // Death Star: Conference Room
                    put("near", "1_286"); // Death Star: Level 4 Military Corridor
                    put("middle", "1_283"); // Death Star: Central Core (Dark)
                    put("card", "1_213"); // Death Star Sentry
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarSentryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Death Star Sentry", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    /** The sentry deploys at the middle site for 2 Force with the given option; the opponent's characters are next door. */
    private VirtualTableScenario Deploy(String option) {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : new String[]{"far", "near", "middle"})
            scn.MoveLocationToTable(scn.GetDSCard(site));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), option);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("middle"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("middle"), scn.GetDSCard("card")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("near"), scn.GetDSCard("middle")));
        assertFalse(scn.IsAdjacentTo(scn.GetDSCard("far"), scn.GetDSCard("middle")));
        return scn;
    }

    @Test
    public void DeathStarSentryMayAddOneToYourTotalPowerHereAndNextDoor() {
        var scn = Deploy("total power +1");
        var querying = scn.game().getModifiersQuerying();
        for (String site : new String[]{"near", "middle", "far"}) {
            var place = scn.GetDSCard(site);
            scn.MoveCardsToLocation(place, scn.GetDSFiller(1));
            assertEquals(site, scn.GetPower(scn.GetDSFiller(1)) + (site.equals("far") ? 0 : 1),
                    querying.getTotalPowerAtLocation(scn.gameState(), place, scn.DS, false, false), VirtualTableScenario.epsilon);
        }
    }

    @Test
    public void DeathStarSentryMayAddOneToOpponentsDeployCost() {
        var scn = Deploy("deploy +1");
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToLSHand(trooper, scn.GetLSFiller(2));
        for (String site : new String[]{"near", "far"})
            scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetLSFiller(site.equals("near") ? 3 : 4));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(trooper, scn.GetDSCard("near"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(scn.GetLSFiller(2), scn.GetDSCard("far"));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void DeathStarSentryMayAddOneToTheAbilityOpponentNeedsForBattleDestiny() {
        for (String site : new String[]{"near", "far"}) {
            var scn = Deploy("ability required");
            var place = scn.GetDSCard(site);
            for (int i = 1; i <= 4; ++i)
                scn.MoveCardsToLocation(place, scn.GetLSFiller(i), scn.GetDSFiller(i));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(place);
            scn.PassAllResponses();
            assertEquals(site, site.equals("near") ? 0 : 1, scn.GetLSBattleDestinyCount());
            assertEquals(1, scn.GetDSBattleDestinyCount());
        }
    }
}
