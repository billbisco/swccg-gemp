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

public class Card_7_130_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_130");
                    put("skyhopper", "2_75");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("tusken", "1_196");
                    put("bantha", "1_307");
                    put("rat", "7_215");
                    put("dathcha", "1_194");
                }},
                15, 15,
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
    public void BeggarsCanyonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("card"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("card"), Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANYON);
        }});
    }

    /** Deploys the card, passes the opponent's action, and returns how much Force that used. The target is null for a card that deploys on table. */
    private int LSForceSpentToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        if (target != null) {
            scn.LSChooseCard(target);
        }
        scn.PassAllResponses();
        scn.DSPass();
        return before - scn.GetLSForcePileCount();
    }

    /** Deploys the card, passes the opponent's action, and returns how much Force that used. The target is null for a card that deploys on table. */
    private int DSForceSpentToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        if (target != null) {
            scn.DSChooseCard(target);
        }
        scn.PassAllResponses();
        scn.LSPass();
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void BeggarsCanyonLetsT16sDeployFreeAndAddsTwoToTheirPowerHere() {
        var scn = GetScenario();
        //test1: free here
        //test2: power 1 + 2 here, 1 elsewhere
        var canyon = scn.GetLSCard("card");
        var skyhopper = scn.GetLSCard("skyhopper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLSHand(skyhopper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        assertEquals(0, LSForceSpentToDeploy(scn, skyhopper, canyon)); //test1
        assertAtLocation(canyon, skyhopper);
        assertEquals(3, scn.GetPower(skyhopper)); //test2
        scn.MoveCardsToLocation(site, skyhopper);
        assertEquals(1, scn.GetPower(skyhopper));
    }

    @Test
    public void BeggarsCanyonAddsOneToYourForceDrainWhileControlledWithT16() {
        var scn = GetScenario();
        //test1: 1 icon + 1 with the T-16
        //test2: only 1 with a trooper alone
        var canyon = scn.GetLSCard("card");
        var skyhopper = scn.GetLSCard("skyhopper");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToLocation(canyon, skyhopper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(canyon);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test1
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), skyhopper);
        scn.MoveCardsToLocation(canyon, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(canyon);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void BeggarsCanyonMakesWompRatsBanthasAndTuskenRaidersDeployForOneLess() {
        var scn = GetScenario();
        //test1: Tusken Raider 2 - 1, Bantha 1 - 1, Womp Rat 2 - 1
        //test2: other Dark Side characters pay in full
        var canyon = scn.GetLSCard("card");
        var tusken = scn.GetDSCard("tusken");
        var bantha = scn.GetDSCard("bantha");
        var rat = scn.GetDSCard("rat");
        var stormtrooper = scn.GetDSCard("dathcha");

        scn.StartGame();
        scn.MoveLocationToTable(canyon);
        scn.MoveCardsToDSHand(tusken, bantha, rat, stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        assertEquals(1, DSForceSpentToDeploy(scn, tusken, canyon)); //test1
        assertEquals(0, DSForceSpentToDeploy(scn, bantha, canyon));
        assertEquals(1, DSForceSpentToDeploy(scn, rat, canyon));
        assertEquals(1, DSForceSpentToDeploy(scn, stormtrooper, canyon)); //test2
    }
}
