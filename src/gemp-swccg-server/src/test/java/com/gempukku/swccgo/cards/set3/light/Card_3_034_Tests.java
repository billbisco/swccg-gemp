package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_34");
                    put("gen", "3_61");
                    put("corridor", "3_58");
                    put("lab", "3_60");
                    put("command", "3_57");
                    put("t1", "1_28");
                    put("t2", "1_28");
                    put("t3", "1_28");
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("d1", "1_194");
                    put("d2", "1_194");
                    put("d3", "1_194");
                    put("d4", "1_194");
                    put("d5", "1_194");
                    put("tyrant", "3_153");
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("perimeter", "3_144");
                }},
                15, 15,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EchoBaseOperationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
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

    private void EchoSites(VirtualTableScenario scn) {
        scn.MoveLocationToTable(scn.GetLSCard("gen"));
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("lab"));
        scn.MoveLocationToTable(scn.GetLSCard("command"));
    }

    @Test
    public void EchoBaseOperationsDeploysOnMainPowerGeneratorsIfYouOccupyThreeEchoSites() {
        var scn = GetScenario();
        //test1: not with two
        //test2: with three
        var operations = scn.GetLSCard("card");
        var gen = scn.GetLSCard("gen");

        scn.StartGame();
        EchoSites(scn);
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("t1"));
        scn.MoveCardsToLocation(scn.GetLSCard("lab"), scn.GetLSCard("t2"));
        scn.MoveCardsToLSHand(operations);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(operations)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetLSCard("command"), scn.GetLSCard("t3"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(operations);
        scn.LSChooseCard(gen);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(gen, operations)); //test2
    }

    @Test
    public void EchoBaseOperationsHelpsYouAtEverySystem() {
        var scn = GetScenario();
        //test1: deploy -1 to a system (X-wing 2)
        //test2: Force drain +2 at a system
        //test3: total power +3 in battle at a system
        var operations = scn.GetLSCard("card");
        var gen = scn.GetLSCard("gen");
        var xwing = scn.GetLSCard("xwing");
        var tyrant = scn.GetDSCard("tyrant");

        scn.StartGame();
        var tibrin = scn.GetLSStartingLocation();
        EchoSites(scn);
        scn.AttachCardsTo(gen, operations);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        assertEquals(1, LSForceSpentToDeploy(scn, xwing, tibrin)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(tibrin);
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetDSIconsOnLocation(tibrin) + 2, scn.GetForceDrainTotal()); //test2
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.MoveCardsToLocation(tibrin, tyrant);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(tibrin);
        scn.PassBattleStartResponses();
        assertEquals(3 + 3, scn.GetLSTotalPower()); //test3
    }

    @Test
    public void EchoBaseOperationsIsCanceledWhenOpponentOccupiesFiveHothSites() {
        var scn = GetScenario();
        //test1: stays with four
        //test2: canceled with five
        var operations = scn.GetLSCard("card");
        var gen = scn.GetLSCard("gen");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        EchoSites(scn);
        scn.MoveLocationToTable(perimeter);
        scn.AttachCardsTo(gen, operations);
        scn.MoveCardsToLocation(gen, scn.GetDSCard("d1"));
        scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetDSCard("d2"));
        scn.MoveCardsToLocation(scn.GetLSCard("lab"), scn.GetDSCard("d3"));
        scn.MoveCardsToLocation(scn.GetLSCard("command"), scn.GetDSCard("d4"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(gen, operations)); //test1
        scn.MoveCardsToLocation(perimeter, scn.GetDSCard("d5"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, operations); //test2
    }

    @Test
    public void EchoBaseOperationsIsImmuneToAlter() {
        var scn = GetScenario();
        //test1: control: Alter is playable when another Effect is there
        var gen = scn.GetLSCard("gen");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        EchoSites(scn);
        scn.AttachCardsTo(gen, scn.GetLSCard("card"));
        scn.MoveCardsToLocation(gen, scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
