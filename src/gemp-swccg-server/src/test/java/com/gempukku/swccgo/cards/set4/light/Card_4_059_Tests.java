package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r2", "2_15");
                    put("rebel", "1_28");
                    put("jungle", "1_137");
                    put("dune", "1_130");
                    put("hut", "1_134");
                    put("shoo", "4_59");
                }},
                new HashMap<>() {{
                    put("bubo", "6_138");
                    put("mosEisley", "1_295");
                    put("stormtrooper", "1_194");
                    put("snake", "4_113");
                }},
                30, 30,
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
    public void ShooShooStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("shoo").getBlueprint();

        assertEquals("Shoo! Shoo!", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(6, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, bp.getCardSubtype());
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
    }

    @Test
    public void ShooShooMovesOpponentsCreatureToAdjacentSite() {
        var scn = GetScenario();
        var r2 = scn.GetLSCard("r2");
        var dune = scn.GetLSCard("dune");
        var shoo = scn.GetLSCard("shoo");
        var bubo = scn.GetDSCard("bubo");

        scn.StartGame();
        //test1: only an adjacent site may be chosen; test2: creature moved; test3: Used Interrupt
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bubo);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r2);
        scn.MoveCardsToLSHand(shoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(shoo, "Move");
        scn.LSChooseCard(bubo);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation())); //test1
        scn.LSChooseCard(dune);
        scn.PassAllResponses();
        assertAtLocation(dune, bubo); //test2
        assertInZone(Zone.USED_PILE, shoo); //test3
    }

    @Test
    public void ShooShooNeedsYourDroidOnTable() {
        var scn = GetScenario();
        var dune = scn.GetLSCard("dune");
        var shoo = scn.GetLSCard("shoo");
        var bubo = scn.GetDSCard("bubo");

        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bubo);
        scn.MoveCardsToLSHand(shoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(shoo));
    }

    @Test
    public void ShooShooCannotMoveAttachedCreature() {
        var scn = GetScenario();
        var r2 = scn.GetLSCard("r2");
        var rebel = scn.GetLSCard("rebel");
        var dune = scn.GetLSCard("dune");
        var shoo = scn.GetLSCard("shoo");
        var snake = scn.GetDSCard("snake");

        scn.StartGame();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, rebel);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r2);
        scn.AttachCardsTo(rebel, snake);
        scn.MoveCardsToLSHand(shoo);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(shoo));
    }

    @Test
    public void ShooShooCancelsAttackJustInitiatedByCreature() {
        var scn = GetScenario();
        var r2 = scn.GetLSCard("r2");
        var rebel = scn.GetLSCard("rebel");
        var shoo = scn.GetLSCard("shoo");
        var snake = scn.GetDSCard("snake");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), snake, rebel);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r2);
        scn.MoveCardsToLSHand(shoo);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(snake, "attack");
        scn.PassResponses("ATTACK_TARGET_SELECTED");
        scn.DSPass();
        scn.LSPlayCard(shoo, "Cancel attack");
        scn.PassAllResponses();
        assertFalse(scn.IsAttachedTo(rebel, snake));
        assertInZone(Zone.USED_PILE, shoo);
    }
}
