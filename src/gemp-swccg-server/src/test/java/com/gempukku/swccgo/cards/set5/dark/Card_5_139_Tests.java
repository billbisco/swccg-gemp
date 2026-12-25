package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_139_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("endThisDestructiveConflict", "5_139");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("blaster", "1_317");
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
    public void EndThisDestructiveConflictStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("endThisDestructiveConflict").getBlueprint();

        assertEquals("End This Destructive Conflict", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void StartBattle(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("endThisDestructiveConflict"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
    }

    @Test
    public void EndThisDestructiveConflictMakesAnOpponentsCharacterPowerMinusFourInsteadOfFiringAWeapon() {
        //test1: only opponent's characters present may be chosen
        //test2: power -4 until end of turn
        //test3: the weapon may not be fired as well
        //test4: Used
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var endThisDestructiveConflict = scn.GetDSCard("endThisDestructiveConflict");
        var blaster = scn.GetDSCard("blaster");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");

        StartBattle(scn);
        int power = scn.GetPower(luke);
        scn.DSPlayUsedInterrupt(endThisDestructiveConflict);
        scn.DSChooseCard(blaster);
        assertTrue(scn.DSHasCardChoicesAvailable(luke, trooper)); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(vader));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(Math.max(0, power - 4), scn.GetPower(luke)); //test2
        assertInZone(Zone.USED_PILE, endThisDestructiveConflict); //test4
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(blaster, "Fire")); //test3
    }

    @Test
    public void EndThisDestructiveConflictNeedsACharacterWeaponThatMayStillBeFired() {
        var scn = GetScenario();
        var blaster = scn.GetDSCard("blaster");
        var luke = scn.GetLSCard("luke");
        var endThisDestructiveConflict = scn.GetDSCard("endThisDestructiveConflict");

        StartBattle(scn);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSPlayUsedInterruptAvailable(endThisDestructiveConflict));
    }

    @Test
    public void EndThisDestructiveConflictCancelsABattleDestinyJustDrawnForThreeForce() {
        //test1: 3 Force and Lost
        //test2: opponent has no battle destiny
        var scn = GetScenario();
        var endThisDestructiveConflict = scn.GetDSCard("endThisDestructiveConflict");

        StartBattle(scn);
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        for (int i = 0; i < 40 && !(scn.LSDecisionAvailable("battle destiny") && !scn.GetCurrentDecision().getText().contains("esponse")); i++) {
            if (scn.DSDecisionAvailable("Do you want to draw")) {
                scn.DSChooseNo();
            } else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        scn.LSChooseYes();
        int force = scn.GetDSForcePileCount();
        for (int i = 0; i < 20 && !scn.GetDSAvailableActions().toString().contains("Cancel battle destiny"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(endThisDestructiveConflict, "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test1
        assertInZone(Zone.LOST_PILE, endThisDestructiveConflict); //test1
        assertEquals(0, scn.GetLSTotalDestiny()); //test2
    }
}
