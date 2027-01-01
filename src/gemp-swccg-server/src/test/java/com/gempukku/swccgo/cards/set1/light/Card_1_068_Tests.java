package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sentry", "1_68");
                    put("jungle", "1_137");
                    put("near", "1_139");
                    put("far", "1_138");
                }},
                new HashMap<>() {{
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
    public void YavinSentryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sentry").getBlueprint();

        assertEquals("Yavin Sentry", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private static final String DEPLOY_COST = "deploy +1";
    private static final String ABILITY = "ability required +1";
    private static final String POWER = "total power +1";

    /** Yavin Sentry deploys at the Jungle, next to the War Room; the Throne Room is one site further away. */
    private VirtualTableScenario sentryDeployedAtJungle(String option) {
        var scn = GetScenario();
        var sentry = scn.GetLSCard("sentry");
        var jungle = scn.GetLSCard("jungle");
        var near = scn.GetLSCard("near");
        var far = scn.GetLSCard("far");
        scn.MoveCardsToLSHand(sentry);
        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(near);
        scn.MoveLocationToTable(far);
        assertTrue(scn.IsAdjacentTo(jungle, near));
        assertFalse(scn.IsAdjacentTo(jungle, far));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(sentry, option);
        assertTrue(scn.LSHasCardChoicesAvailable(jungle, near, far));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        scn.LSChooseCard(jungle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jungle, sentry));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    private int darkForceUsedToDeployStormtrooper(VirtualTableScenario scn, PhysicalCardImpl trooper, PhysicalCardImpl site) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(trooper, site);
        scn.LSPass();
        return force - scn.GetDSForcePileCount();
    }

    private VirtualTableScenario darkDeployPhaseWithSentry(String option) {
        var scn = sentryDeployedAtJungle(option);
        scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetDSFiller(4));
        scn.MoveCardsToLocation(scn.GetLSCard("near"), scn.GetDSFiller(5));
        scn.MoveCardsToLocation(scn.GetLSCard("far"), scn.GetDSFiller(6));
        scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.DSActivateForceCheat(5);
        scn.SkipToDSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void YavinSentryMakesOpponentsCardsDeployPlusOneToSameAndAdjacentSites() {
        var scn = darkDeployPhaseWithSentry(DEPLOY_COST);
        assertEquals(2, darkForceUsedToDeployStormtrooper(scn, scn.GetDSFiller(1), scn.GetLSCard("jungle")));
        assertEquals(2, darkForceUsedToDeployStormtrooper(scn, scn.GetDSFiller(2), scn.GetLSCard("near")));
        assertEquals(1, darkForceUsedToDeployStormtrooper(scn, scn.GetDSFiller(3), scn.GetLSCard("far")));
    }

    @Test
    public void YavinSentryDoesNotRaiseDeployCostIfAnotherModifierWasDeclared() {
        var scn = darkDeployPhaseWithSentry(POWER);
        assertEquals(1, darkForceUsedToDeployStormtrooper(scn, scn.GetDSFiller(1), scn.GetLSCard("jungle")));
    }

    @Test
    public void YavinSentryDoesNotRaiseYourOwnDeployCost() {
        var scn = sentryDeployedAtJungle(DEPLOY_COST);
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.LSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSFiller(1), scn.GetLSCard("jungle"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    /** Both players have four characters with a total ability of 4 and total power of 4 in battle at the given site. */
    private VirtualTableScenario battleAt(String option, String site) {
        var scn = sentryDeployedAtJungle(option);
        var location = scn.GetLSCard(site);
        for (int i = 1; i <= 4; i++) {
            scn.MoveCardsToLocation(location, scn.GetDSFiller(i), scn.GetLSFiller(i));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(location);
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void YavinSentryRaisesOpponentsAbilityRequiredForBattleDestinyAtSameAndAdjacentSites() {
        for (var site : new String[]{"jungle", "near"}) {
            var scn = battleAt(ABILITY, site);
            assertEquals(0, scn.GetDSBattleDestinyCount());
            assertEquals(1, scn.GetLSBattleDestinyCount());
            assertEquals(4, scn.GetLSTotalPower());
        }
        assertEquals(1, battleAt(ABILITY, "far").GetDSBattleDestinyCount());
        assertEquals(1, battleAt(POWER, "jungle").GetDSBattleDestinyCount());
    }

    @Test
    public void YavinSentryAddsOneToYourTotalPowerAtSameAndAdjacentSites() {
        for (var site : new String[]{"jungle", "near"}) {
            var scn = battleAt(POWER, site);
            assertEquals(5, scn.GetLSTotalPower());
            assertEquals(4, scn.GetDSTotalPower());
        }
        assertEquals(4, battleAt(POWER, "far").GetLSTotalPower());
    }
}
