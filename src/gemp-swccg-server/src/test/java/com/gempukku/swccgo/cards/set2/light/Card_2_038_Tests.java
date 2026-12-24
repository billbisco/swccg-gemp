package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solomahal", "2_38");
                    put("solomahal2", "2_38");
                    put("luke", "1_19");
                    put("scout", "8_10");
                    put("threepio", "1_5");
                    put("ewok", "8_11");
                    put("camp", "1_131");
                    put("leia", "1_17");
                    put("siesta", "1_51");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void SolomahalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("solomahal").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Light Side deploys Solomahal for free on this character, as the given one of its two options. */
    private void LSDeploysOn(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl bearer, String option) {
        scn.LSUseCardAction(card, option);
        scn.LSChooseCard(bearer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bearer, card));
    }

    private void LSDeployPhase(VirtualTableScenario scn) {
        var solomahal = scn.GetLSCard("solomahal");
        var solomahal2 = scn.GetLSCard("solomahal2");
        scn.MoveCardsToLSHand(solomahal, solomahal2);
        scn.SkipToLSTurn(Phase.DEPLOY);
    }

    @Test
    public void SolomahalDeploysOnYourWarrior() {
        var scn = GetScenario();
        //test1: the Ewok Sentry is a scout without a weapon
        var solomahal = scn.GetLSCard("solomahal");
        var luke = scn.GetLSCard("luke");
        var threepio = scn.GetLSCard("threepio");
        var ewok = scn.GetLSCard("ewok");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, ewok, threepio, vader);
        LSDeployPhase(scn);
        scn.LSUseCardAction(solomahal, "warrior");
        assertTrue(scn.LSHasCardChoiceAvailable(luke));
        assertTrue(scn.LSHasCardChoicesNotAvailable(ewok, threepio, vader)); //test1
    }

    @Test
    public void SolomahalDeploysOnYourScout() {
        var scn = GetScenario();
        var solomahal = scn.GetLSCard("solomahal");
        var luke = scn.GetLSCard("luke");
        var threepio = scn.GetLSCard("threepio");
        var ewok = scn.GetLSCard("ewok");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, ewok, threepio, vader);
        LSDeployPhase(scn);
        scn.LSUseCardAction(solomahal, "scout");
        assertTrue(scn.LSHasCardChoiceAvailable(ewok));
        assertTrue(scn.LSHasCardChoicesNotAvailable(luke, threepio, vader));
    }

    @Test
    public void SolomahalGivesWarriorScoutSkill() {
        var scn = GetScenario();
        var solomahal = scn.GetLSCard("solomahal");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, luke);
        LSDeployPhase(scn);
        assertFalse(q.hasKeyword(scn.gameState(), luke, Keyword.SCOUT));
        LSDeploysOn(scn, solomahal, luke, "warrior");
        assertTrue(q.hasKeyword(scn.gameState(), luke, Keyword.SCOUT));
    }

    /** Vader attacks Leia at the Jawa Camp and the bearer moves there from the Marketplace as a 'react'. */
    private void BearerReactsToBattle(VirtualTableScenario scn, PhysicalCardImpl bearer) {
        var solomahal = scn.GetLSCard("solomahal");
        var camp = scn.GetLSCard("camp");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(camp, leia, vader);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.DSUseCardAction(camp, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSUseCardAction(solomahal);
        scn.LSChooseCard(bearer);
        scn.PassAllResponses();
        assertAtLocation(camp, bearer);
    }

    @Test
    public void SolomahalLetsWarriorMoveAsAReact() {
        var scn = GetScenario();
        //test1: he gets no power for that; that is the other option
        var solomahal = scn.GetLSCard("solomahal");
        var luke = scn.GetLSCard("luke");
        var camp = scn.GetLSCard("camp");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, luke);
        LSDeployPhase(scn);
        LSDeploysOn(scn, solomahal, luke, "warrior");
        int power = scn.GetPower(luke);
        BearerReactsToBattle(scn, luke);
        assertEquals(power, scn.GetPower(luke)); //test1
    }

    @Test
    public void SolomahalMakesScoutPowerPlusTwoForRemainderOfTurnWhenItReacts() {
        var scn = GetScenario();
        //test1: one Solomahal lets the scout 'react', the other one adds 2
        //test2: gone next turn
        var solomahal = scn.GetLSCard("solomahal");
        var solomahal2 = scn.GetLSCard("solomahal2");
        var scout = scn.GetLSCard("scout");
        var camp = scn.GetLSCard("camp");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, scout);
        LSDeployPhase(scn);
        LSDeploysOn(scn, solomahal, scout, "warrior");
        scn.DSPass();
        LSDeploysOn(scn, solomahal2, scout, "scout");
        assertEquals(1, scn.GetPower(scout));
        scn.PrepareDSDestiny(0);
        scn.PrepareLSDestiny(0);
        BearerReactsToBattle(scn, scout);
        assertEquals(3, scn.GetPower(scout)); //test1
        scn.SkipToEndOfPowerSegment(false);
        scn.PassAllResponsesUntil("");
        assertEquals(3, scn.GetPower(scout));
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("Choose Activate action"); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertAtLocation(camp, scout);
        assertEquals(1, scn.GetPower(scout)); //test2
    }

    @Test
    public void SolomahalIsImmuneToAlter() {
        var scn = GetScenario();
        //test1: Our other Effect could be targeted
        var solomahal = scn.GetLSCard("solomahal");
        var luke = scn.GetLSCard("luke");
        var siesta = scn.GetLSCard("siesta");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, vader);
        scn.AttachCardsTo(luke, solomahal);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLSSideOfTable(siesta);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(alter);
        assertTrue(scn.DSHasCardChoiceAvailable(siesta)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(solomahal));
    }
}
