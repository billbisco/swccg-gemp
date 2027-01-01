package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_171_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("four", "1_19");
                    put("master", "1_21");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("hero", "7_171");
                    put("base", "1_286");
                    put("sentry", "1_213");
                    put("sentry2", "1_213");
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
    public void CorporalGrenwickStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hero").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_STAR_TROOPER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.GRENWICK); }});
    }

        /** Puts the Sentry at the site through the normal deployment, declaring "total power +1". */
        private void DeploySentry(VirtualTableScenario scn, PhysicalCardImpl sentry, PhysicalCardImpl site) {
            scn.DSPlayCard(sentry, "total power");
            scn.DSChooseCard(site);
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(site, sentry));
        }

    @Test
    public void CorporalGrenwickIsPowerMinusOneWhenNotOnDeathStar() {
        var scn = GetScenario();
        var hero = scn.GetDSCard("hero");
        var base = scn.GetDSCard("base");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero);
        assertEquals(2, scn.GetPower(hero));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hero);
        assertEquals(1, scn.GetPower(hero));
    }

    @Test
    public void CorporalGrenwickMakesYourSentryDeployFreeOnlyWhileOnDeathStar() {
        var scn = GetScenario();
        //test1: elsewhere the Sentry costs its printed 2 Force
        //test2: with him there it is free
        var hero = scn.GetDSCard("hero");
        var base = scn.GetDSCard("base");
        var sentry = scn.GetDSCard("sentry");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hero);
        scn.MoveCardsToDSHand(sentry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        DeploySentry(scn, sentry, base);
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1

        scn.MoveCardsToDSHand(sentry);
        scn.MoveCardsToLocation(base, hero);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        force = scn.GetDSForcePileCount();
        DeploySentry(scn, sentry, base);
        assertEquals(force, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void CorporalGrenwickMakesYourSentryNotUnique() {
        var scn = GetScenario();
        //test1: a second Sentry deploys while he is there
        //test2: when he leaves, one of the two goes to your Used Pile
        var hero = scn.GetDSCard("hero");
        var base = scn.GetDSCard("base");
        var sentry = scn.GetDSCard("sentry");
        var sentry2 = scn.GetDSCard("sentry2");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero);
        scn.MoveCardsToDSHand(sentry, sentry2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.LSPass();
        DeploySentry(scn, sentry2, base); //test1

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hero);
        scn.LSPass();
        scn.DSPass();
        scn.DSExpectDecision("Required responses");
        scn.DSChooseAction("Required response");
        scn.PassAllResponses();
        assertEquals(1, scn.GetAttachedCards(base).stream().filter(x -> x == sentry || x == sentry2).count()); //test2
        assertTrue(sentry.getZone() == Zone.TOP_OF_USED_PILE || sentry2.getZone() == Zone.TOP_OF_USED_PILE);
    }

    @Test
    public void CorporalGrenwickDoublesYourSentryAndAppliesAllThreeModifiers() {
        var scn = GetScenario();
        //test1: your total power is +2
        //test2: opponent's ability required for battle destiny is +2 (4 is no longer enough)
        var hero = scn.GetDSCard("hero");
        var base = scn.GetDSCard("base");
        var sentry = scn.GetDSCard("sentry");
        var four = scn.GetLSCard("four");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero, four);
        scn.MoveCardsToDSHand(sentry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(base);
        scn.PassAllResponses();
        assertEquals(scn.GetPower(hero) + 2, scn.GetDSTotalPower()); //test1
        assertEquals(0, scn.GetLSBattleDestinyCount()); //test2
    }

    @Test
    public void CorporalGrenwickMakesOpponentsCardsDeployPlusTwoAtTheSentrysSite() {
        var scn = GetScenario();
        var hero = scn.GetDSCard("hero");
        var base = scn.GetDSCard("base");
        var sentry = scn.GetDSCard("sentry");

        scn.StartGame();
        var friend = scn.GetLSFiller(1);
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero, scn.GetLSFiller(2));
        scn.MoveCardsToDSHand(sentry);
        scn.MoveCardsToLSHand(friend);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(friend);
        scn.LSChooseCard(base);
        scn.PassAllResponses();

        assertAtLocation(base, friend);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void CorporalGrenwickMakesYourSentryImmuneToAlterOnlyWhileOnDeathStar() {
        var scn = GetScenario();
        //test1: immune while he is there
        //test2: Alter may target it once he has left
        var hero = scn.GetDSCard("hero");
        var base = scn.GetDSCard("base");
        var sentry = scn.GetDSCard("sentry");
        var alter = scn.GetLSCard("alter");
        var master = scn.GetLSCard("master");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero);
        scn.MoveCardsToDSHand(sentry);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), master);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter)); //test1

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hero);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(alter)); //test2
    }

    @Test
    public void CorporalGrenwickOpponentWithSixAbilityStillDrawsBattleDestinyAtTheSentrysSite() {
        var scn = GetScenario();
        var hero = scn.GetDSCard("hero");
        var base = scn.GetDSCard("base");
        var sentry = scn.GetDSCard("sentry");
        var four = scn.GetLSCard("four");

        scn.StartGame();
        scn.MoveLocationToTable(base);
        scn.MoveCardsToLocation(base, hero, four, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MoveCardsToDSHand(sentry);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeploySentry(scn, sentry, base);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(base);
        scn.PassAllResponses();

        assertEquals(1, scn.GetLSBattleDestinyCount());
    }
}
