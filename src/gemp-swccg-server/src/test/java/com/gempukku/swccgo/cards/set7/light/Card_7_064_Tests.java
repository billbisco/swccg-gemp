package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sentry", "7_64");
                    put("here", "3_56");
                    put("next", "3_63");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                }},
                new HashMap<>() {{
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
    public void HothSentryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sentry").getBlueprint();

        assertEquals("Hoth Sentry", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    /** The sentry is deployed on one site with the given choice, for 2 Force. */
    private VirtualTableScenario SentryDeployed(String choice) {
        var scn = GetScenario();
        var sentry = scn.GetLSCard("sentry");
        var here = scn.GetLSCard("here");
        scn.StartGame();
        scn.MoveLocationToTable(here);
        scn.MoveLocationToTable(scn.GetLSCard("next"));
        assertTrue(scn.IsAdjacentTo(here, scn.GetLSCard("next")));
        scn.MoveCardsToLSHand(sentry);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(sentry, choice);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(here);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(here, sentry));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    private int ForceUsedByOpponentToDeployAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var rebel = scn.GetDSCard("trooper2");
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(rebel);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(rebel, site);
        assertAtLocation(site, rebel);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void HothSentryMakesOpponentsDeployPlusOneAtSameAndAdjacentSitesOnly() {
        //test1: same site; test2: adjacent; test3: elsewhere
        var scn = SentryDeployed("deploy +1");
        assertEquals(1 + 1, ForceUsedByOpponentToDeployAt(scn, scn.GetLSCard("here"))); //test1
        scn = SentryDeployed("deploy +1");
        assertEquals(1 + 1, ForceUsedByOpponentToDeployAt(scn, scn.GetLSCard("next"))); //test2
        scn = SentryDeployed("deploy +1");
        assertEquals(1, ForceUsedByOpponentToDeployAt(scn, scn.GetDSStartingLocation())); //test3
    }

    @Test
    public void HothSentryAddsOneToYourTotalPowerButNotOpponents() {
        //test1: same site and adjacent site; test2: not elsewhere; test3: other choices give no power
        for (String site : new String[]{"here", "next", ""}) {
            var scn = SentryDeployed("total power +1");
            var location = site.isEmpty() ? scn.GetDSStartingLocation() : scn.GetLSCard(site);
            Battle(scn, location);
            assertEquals(site.isEmpty() ? 3 : 3 + 1, scn.GetLSTotalPower()); //test1 test2
            assertEquals(scn.GetPower(scn.GetDSCard("four")), scn.GetDSTotalPower());
        }
        var scn = SentryDeployed("deploy +1");
        Battle(scn, scn.GetLSCard("here"));
        assertEquals(3, scn.GetLSTotalPower()); //test3
    }

    private void Battle(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("four"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSInitiateBattle(site);
    }

    @Test
    public void HothSentryAddsOneToAbilityOpponentRequiresForBattleDestiny() {
        //test1: ability of 4 is not enough at that site or the next
        //test2: it is elsewhere
        for (String site : new String[]{"here", "next", ""}) {
            var scn = SentryDeployed("ability required +1");
            var location = site.isEmpty() ? scn.GetDSStartingLocation() : scn.GetLSCard(site);
            Battle(scn, location);
            scn.SkipToPowerSegment();
            assertEquals(site.isEmpty() ? 1 : 0, scn.GetDSBattleDestinyCount()); //test1 test2
            assertEquals(1, scn.GetLSBattleDestinyCount());
        }
    }
}
