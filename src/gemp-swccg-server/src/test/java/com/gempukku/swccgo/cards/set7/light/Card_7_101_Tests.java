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

/** Rebel Ambush */
public class Card_7_101_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebelAmbush", "7_101");
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                    put("away", "1_28"); // Rebel Trooper
                    put("warroom", "1_139"); // Yavin 4 War Room
                    put("echo", "1_138"); // Massassi Throne Room
                }},
                new HashMap<>() {{
                    put("vader", "1_164"); // Admiral Motti
                    put("storm", "1_194"); // Stormtrooper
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
    public void RebelAmbushStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rebelAmbush").getBlueprint();
        
        assertEquals("Rebel Ambush", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void BattleAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var rebelAmbush = scn.GetLSCard("rebelAmbush");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var away = scn.GetLSCard("away");
        var vader = scn.GetDSCard("vader");
        var storm = scn.GetDSCard("storm");
        var lstart = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(rebelAmbush);
        scn.MoveCardsToLocation(site, trooper, trooper2, vader, storm);
        scn.MoveCardsToLocation(lstart, away);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.LSPlayCard(rebelAmbush);
        scn.PassAllResponses();
    }

    private boolean IsImmuneToAttritionCompletely(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }

    @Test
    public void RebelAmbushEachOfYourTroopersPresentIsPowerPlusOneAndImmuneToAttritionForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: both troopers
        //test2: not Luke, not opponent's trooper, not a trooper elsewhere
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var luke = scn.GetLSCard("luke");
        var away = scn.GetLSCard("away");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, luke);
        BattleAt(scn, dstart);
        assertEquals(1 + 1, scn.GetPower(trooper)); //test1
        assertEquals(1 + 1, scn.GetPower(trooper2));
        assertTrue(IsImmuneToAttritionCompletely(scn, trooper));
        assertTrue(IsImmuneToAttritionCompletely(scn, trooper2));
        assertEquals(3, scn.GetPower(luke)); //test2
        assertEquals(1, scn.GetPower(storm));
        assertFalse(IsImmuneToAttritionCompletely(scn, storm));
        assertEquals(1, scn.GetPower(away));
        assertFalse(IsImmuneToAttritionCompletely(scn, away));
    }

    @Test
    public void RebelAmbushLastsUntilEndOfTurn() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        BattleAt(scn, dstart);
        scn.SkipToDamageSegment(false);
        assertEquals(1 + 1, scn.GetPower(trooper));
        assertTrue(IsImmuneToAttritionCompletely(scn, trooper));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(1, scn.GetPower(trooper));
        assertFalse(IsImmuneToAttritionCompletely(scn, trooper));
    }

    @Test
    public void RebelAmbushPowerPlusTwoAtARebelBaseSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var warroom = scn.GetLSCard("warroom");
        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        BattleAt(scn, warroom);
        assertEquals(1 + 2, scn.GetPower(trooper));
        assertTrue(IsImmuneToAttritionCompletely(scn, trooper));
    }
}
