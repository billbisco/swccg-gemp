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

public class Card_7_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hero", "7_18");
                    put("base", "3_58");
                    put("sentry", "7_64");
                    put("sentry2", "7_64");
                }},
                new HashMap<>() {{
                    put("four", "1_171");
                    put("master", "1_168");
                    put("alter", "1_234");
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
    public void GeneralMcQuarrieStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hero").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.COMMANDER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.MCQUARRIE); }});
    }

        /** Puts the Sentry at the site through the normal deployment, declaring "total power +1". */
        private void DeploySentry(VirtualTableScenario scn, PhysicalCardImpl sentry, PhysicalCardImpl site) {
            scn.LSPlayCard(sentry, "total power");
            scn.LSChooseCard(site);
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(site, sentry));
        }

    @Test
    public void GeneralMcQuarrieIsPowerMinusOneWhenNotOnHoth() {
        var scn = GetScenario();
        var hero = scn.GetLSCard("hero");
        var base = scn.GetLSCard("base");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero);
        assertEquals(2, scn.GetPower(hero));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hero);
        assertEquals(1, scn.GetPower(hero));
    }

    @Test
    public void GeneralMcQuarrieMakesYourSentryDeployFreeOnlyWhileOnHoth() {
        var scn = GetScenario();
        //test1: elsewhere the Sentry costs its printed 2 Force
        //test2: with him there it is free
        var hero = scn.GetLSCard("hero");
        var base = scn.GetLSCard("base");
        var sentry = scn.GetLSCard("sentry");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hero);
        scn.MoveCardsToLSHand(sentry);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        DeploySentry(scn, sentry, base);
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1

        scn.MoveCardsToLSHand(sentry);
        scn.MoveCardsToLocation(base, hero);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        force = scn.GetLSForcePileCount();
        DeploySentry(scn, sentry, base);
        assertEquals(force, scn.GetLSForcePileCount()); //test2
    }

    @Test
    public void GeneralMcQuarrieMakesYourSentryNotUnique() {
        var scn = GetScenario();
        //test1: a second Sentry deploys while he is there
        //test2: when he leaves, one of the two goes to your Used Pile
        var hero = scn.GetLSCard("hero");
        var base = scn.GetLSCard("base");
        var sentry = scn.GetLSCard("sentry");
        var sentry2 = scn.GetLSCard("sentry2");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero);
        scn.MoveCardsToLSHand(sentry, sentry2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.DSPass();
        DeploySentry(scn, sentry2, base); //test1

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hero);
        scn.DSPass();
        scn.LSPass();
        scn.LSExpectDecision("Required responses");
        scn.LSChooseAction("Required response");
        scn.PassAllResponses();
        assertEquals(1, scn.GetAttachedCards(base).stream().filter(x -> x == sentry || x == sentry2).count()); //test2
        assertTrue(sentry.getZone() == Zone.TOP_OF_USED_PILE || sentry2.getZone() == Zone.TOP_OF_USED_PILE);
    }

    @Test
    public void GeneralMcQuarrieDoublesYourSentryAndAppliesAllThreeModifiers() {
        var scn = GetScenario();
        //test1: your total power is +2
        //test2: opponent's ability required for battle destiny is +2 (4 is no longer enough)
        var hero = scn.GetLSCard("hero");
        var base = scn.GetLSCard("base");
        var sentry = scn.GetLSCard("sentry");
        var four = scn.GetDSCard("four");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero, four);
        scn.MoveCardsToLSHand(sentry);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(base);
        scn.PassAllResponses();
        assertEquals(scn.GetPower(hero) + 2, scn.GetLSTotalPower()); //test1
        assertEquals(0, scn.GetDSBattleDestinyCount()); //test2
    }

    @Test
    public void GeneralMcQuarrieMakesOpponentsCardsDeployPlusTwoAtTheSentrysSite() {
        var scn = GetScenario();
        var hero = scn.GetLSCard("hero");
        var base = scn.GetLSCard("base");
        var sentry = scn.GetLSCard("sentry");

        scn.StartGame();
        var friend = scn.GetDSFiller(1);
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero, scn.GetDSFiller(2));
        scn.MoveCardsToLSHand(sentry);
        scn.MoveCardsToDSHand(friend);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(friend);
        scn.DSChooseCard(base);
        scn.PassAllResponses();

        assertAtLocation(base, friend);
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void GeneralMcQuarrieMakesYourSentryImmuneToAlterOnlyWhileOnHoth() {
        var scn = GetScenario();
        //test1: immune while he is there
        //test2: Alter may target it once he has left
        var hero = scn.GetLSCard("hero");
        var base = scn.GetLSCard("base");
        var sentry = scn.GetLSCard("sentry");
        var alter = scn.GetDSCard("alter");
        var master = scn.GetDSCard("master");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero);
        scn.MoveCardsToLSHand(sentry);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), master);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter)); //test1

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hero);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(alter)); //test2
    }

    @Test
    public void GeneralMcQuarrieOpponentWithSixAbilityStillDrawsBattleDestinyAtTheSentrysSite() {
        var scn = GetScenario();
        var hero = scn.GetLSCard("hero");
        var base = scn.GetLSCard("base");
        var sentry = scn.GetLSCard("sentry");
        var four = scn.GetDSCard("four");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero, four, scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLSHand(sentry);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(base);
        scn.PassAllResponses();

        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
