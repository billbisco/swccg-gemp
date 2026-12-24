package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_213_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
                    put("sentry", "1_213");
                    put("here", "1_286");
                    put("next", "1_287");
                    put("four", "1_171");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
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
    public void DeathStarSentryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sentry").getBlueprint();

        assertEquals("Death Star Sentry", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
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

    /** The sentry is deployed on one site with the given choice, for 2 Force. */
    private VirtualTableScenario SentryDeployed(String choice) {
        var scn = GetScenario();
        var sentry = scn.GetDSCard("sentry");
        var here = scn.GetDSCard("here");
        scn.StartGame();
        scn.MoveLocationToTable(here);
        scn.MoveLocationToTable(scn.GetDSCard("next"));
        assertTrue(scn.IsAdjacentTo(here, scn.GetDSCard("next")));
        scn.MoveCardsToDSHand(sentry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(sentry, choice);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(here);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(here, sentry));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn;
    }

    private int ForceUsedByOpponentToDeployAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var rebel = scn.GetLSCard("rebel2");
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(rebel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(rebel, site);
        assertAtLocation(site, rebel);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void DeathStarSentryMakesOpponentsDeployPlusOneAtSameAndAdjacentSitesOnly() {
        //test1: same site; test2: adjacent; test3: elsewhere
        var scn = SentryDeployed("deploy +1");
        assertEquals(1 + 1, ForceUsedByOpponentToDeployAt(scn, scn.GetDSCard("here"))); //test1
        scn = SentryDeployed("deploy +1");
        assertEquals(1 + 1, ForceUsedByOpponentToDeployAt(scn, scn.GetDSCard("next"))); //test2
        scn = SentryDeployed("deploy +1");
        assertEquals(1, ForceUsedByOpponentToDeployAt(scn, scn.GetDSStartingLocation())); //test3
    }

    @Test
    public void DeathStarSentryAddsOneToYourTotalPowerButNotOpponents() {
        //test1: same site and adjacent site; test2: not elsewhere; test3: other choices give no power
        for (String site : new String[]{"here", "next", ""}) {
            var scn = SentryDeployed("total power +1");
            var location = site.isEmpty() ? scn.GetDSStartingLocation() : scn.GetDSCard(site);
            Battle(scn, location);
            assertEquals(scn.GetPower(scn.GetDSCard("four")) + (site.isEmpty() ? 0 : 1), scn.GetDSTotalPower()); //test1 test2
            assertEquals(3, scn.GetLSTotalPower());
        }
        var scn = SentryDeployed("deploy +1");
        Battle(scn, scn.GetDSCard("here"));
        assertEquals(scn.GetPower(scn.GetDSCard("four")), scn.GetDSTotalPower()); //test3
    }

    private void Battle(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("four"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(site);
    }

    @Test
    public void DeathStarSentryAddsOneToAbilityOpponentRequiresForBattleDestiny() {
        //test1: ability of 4 is not enough at that site or the next
        //test2: it is elsewhere
        for (String site : new String[]{"here", "next", ""}) {
            var scn = SentryDeployed("ability required +1");
            var location = site.isEmpty() ? scn.GetDSStartingLocation() : scn.GetDSCard(site);
            Battle(scn, location);
            scn.SkipToPowerSegment();
            assertEquals(site.isEmpty() ? 1 : 0, scn.GetLSBattleDestinyCount()); //test1 test2
            assertEquals(1, scn.GetDSBattleDestinyCount());
        }
    }
}
