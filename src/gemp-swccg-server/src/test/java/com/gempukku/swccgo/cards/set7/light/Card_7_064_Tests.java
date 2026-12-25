package com.gempukku.swccgo.cards.set7.light;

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

/** Hoth Sentry */
public class Card_7_064_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("far", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("near", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("middle", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("card", "7_64"); // Hoth Sentry
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HothSentryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hoth Sentry", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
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
            scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), option);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("middle"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("middle"), scn.GetLSCard("card")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("near"), scn.GetLSCard("middle")));
        assertFalse(scn.IsAdjacentTo(scn.GetLSCard("far"), scn.GetLSCard("middle")));
        return scn;
    }

    @Test
    public void HothSentryMayAddOneToYourTotalPowerHereAndNextDoor() {
        var scn = Deploy("total power +1");
        var querying = scn.game().getModifiersQuerying();
        for (String site : new String[]{"near", "middle", "far"}) {
            var place = scn.GetLSCard(site);
            scn.MoveCardsToLocation(place, scn.GetLSFiller(1));
            assertEquals(site, scn.GetPower(scn.GetLSFiller(1)) + (site.equals("far") ? 0 : 1),
                    querying.getTotalPowerAtLocation(scn.gameState(), place, scn.LS, false, false), VirtualTableScenario.epsilon);
        }
    }

    @Test
    public void HothSentryMayAddOneToOpponentsDeployCost() {
        var scn = Deploy("deploy +1");
        var trooper = scn.GetDSFiller(1);
        scn.MoveCardsToDSHand(trooper, scn.GetDSFiller(2));
        for (String site : new String[]{"near", "far"})
            scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetDSFiller(site.equals("near") ? 3 : 4));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(trooper, scn.GetLSCard("near"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(scn.GetDSFiller(2), scn.GetLSCard("far"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void HothSentryMayAddOneToTheAbilityOpponentNeedsForBattleDestiny() {
        for (String site : new String[]{"near", "far"}) {
            var scn = Deploy("ability required");
            var place = scn.GetLSCard(site);
            for (int i = 1; i <= 4; ++i)
                scn.MoveCardsToLocation(place, scn.GetDSFiller(i), scn.GetLSFiller(i));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(place);
            scn.PassAllResponses();
            assertEquals(site, site.equals("near") ? 0 : 1, scn.GetDSBattleDestinyCount());
            assertEquals(1, scn.GetLSBattleDestinyCount());
        }
    }
}
