package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Prepare The Chamber */
public class Card_5_148_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("prepareTheChamber", "5_148");
                    put("chamber", "5_166"); // Carbonite Chamber
                    put("freezing", "5_114"); // Carbon Freezing
                    put("vader", "1_168"); // Darth Vader
                    put("ugloste", "5_104"); // Ugloste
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
    public void PrepareTheChamberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("prepareTheChamber").getBlueprint();
        
        assertEquals("Prepare The Chamber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Vader controls the Carbonite Chamber (+2) with Luke captive; Carbon-Freezing (more than 10) draws a destiny of 7. Returns whether Luke is frozen. */
    private boolean FreezesLuke(boolean withInterrupt) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var prepareTheChamber = scn.GetDSCard("prepareTheChamber");
        var chamber = scn.GetDSCard("chamber");
        var freezing = scn.GetDSCard("freezing");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, freezing);
        scn.MoveCardsToLocation(chamber, vader, luke);
        scn.CaptureCardWith(vader, luke);
        scn.MoveCardsToDSHand(prepareTheChamber);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(freezing);
        scn.DSChooseCard(luke);
        if (withInterrupt) {
            while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardPlayAvailable(prepareTheChamber)) {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
            scn.DSPlayCard(prepareTheChamber);
            scn.PassAllResponses();
            assertInZone(Zone.USED_PILE, prepareTheChamber);
        }
        else {
            scn.PassAllResponses();
        }
        return luke.isFrozen();
    }

    @Test
    public void PrepareTheChamberAddsTwoToCarbonFreezingDestiny() {
        var scn = GetScenario();
        assertTrue(FreezesLuke(true));
        assertFalse(FreezesLuke(false));
    }

    @Test
    public void PrepareTheChamberAddsOneBattleDestinyIfYourUgnaughtIsDefendingABattle() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var prepareTheChamber = scn.GetDSCard("prepareTheChamber");
        var ugloste = scn.GetDSCard("ugloste");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(prepareTheChamber);
        scn.MoveCardsToLocation(dstart, ugloste, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        while (!(scn.DSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(prepareTheChamber);
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, prepareTheChamber);
    }

    @Test
    public void PrepareTheChamberMayNotAddBattleDestinyWhenTheUgnaughtIsAttacking() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var prepareTheChamber = scn.GetDSCard("prepareTheChamber");
        var ugloste = scn.GetDSCard("ugloste");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(prepareTheChamber);
        scn.MoveCardsToLocation(dstart, ugloste, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        while (!(scn.DSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(scn.DSCardPlayAvailable(prepareTheChamber));
    }
}
