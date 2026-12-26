package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.LS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.passUntil;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.responds;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.step;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Vader's Anger (V): as first printed (211_16o) and PC-E1 (211_16o1).
 */
public class Card_211_016_TextStates_Tests {
    private static VirtualTableScenario withAnger(String anger) {
        var scn = start("luke=1_19 trooper=1_28 blast=2_45 barrier=1_105 rescue=209_22 trap=5_55", "anger=" + anger + " vader=1_168 vader2=200_78 saber=1_324 st1=1_194 st2=1_194 cantina=1_290 corridor=5_171");
        scn.MoveCardsToDSHand(scn.GetDSCard("anger"));
        return scn;
    }

    private static VirtualTableScenario battleAt(String anger, String site, String... dark) {
        var scn = withAnger(anger);
        var location = scn.GetDSCard(site);
        scn.MoveLocationToTable(location);
        scn.MoveCardsToLocation(location, scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        for (String card : dark)
            scn.MoveCardsToLocation(location, scn.GetDSCard(card));
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        return scn;
    }

    @Test
    public void VadersAngerPrintedTextCancelsGameTextOfACharacterHitByVadersLightsaber() {
        for (String anger : new String[]{"211_16o", "211_16o1"}) {
            var scn = battleAt(anger, "cantina", "vader");
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("cantina"));
            scn.PrepareDSDestiny(6);
            scn.PrepareDSDestiny(6);
            scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
            scn.DSChooseCard(scn.GetLSCard("luke"));
            boolean may = false;
            for (int i = 0; i < 40 && !may && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
                may = offered(scn, DS, scn.GetDSCard("anger"), "Cancel game text");
                if (!may)
                    step(scn);
            }
            assertTrue(scn.GetLSCard("luke").isHit());
            assertEquals(anger, anger.equals("211_16o"), may);
            if (may) {
                assertFalse(scn.GetLSCard("luke").isGameTextCanceled());
                scn.DSPlayCard(scn.GetDSCard("anger"), "Cancel game text");
                scn.PassAllResponses();
                assertTrue(scn.GetLSCard("luke").isGameTextCanceled());
                assertInZone(Zone.USED_PILE, scn.GetDSCard("anger"));
            }
        }
    }

    @Test
    public void VadersAngerPrintedTextTakesVaderDrawnForDestinyIntoHandAndRedraws() {
        var scn = battleAt("211_16o", "cantina", "vader");
        scn.DSInitiateBattle(scn.GetDSCard("cantina"));
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("st2"), scn.GetDSCard("vader2"));
        assertTrue(passUntil(scn, DS, scn.GetDSCard("anger"), "Take Vader"));
        scn.DSPlayCard(scn.GetDSCard("anger"), "Take Vader");
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++)
            step(scn);
        assertInHand(scn.GetDSCard("vader2"));
        //Darth Vader adds 1 to each battle destiny draw
        assertEquals(scn.GetDSCard("st2").getBlueprint().getDestiny() + 1, scn.GetDSTotalDestiny(), scn.epsilon);
    }

    private static boolean cancelsBlastTheDoor(String anger, boolean vaderThere) {
        var scn = battleAt(anger, "cantina", vaderThere ? new String[]{"vader", "st1"} : new String[]{"st1", "st2"});
        scn.MoveCardsToLSHand(scn.GetLSCard("blast"));
        scn.DSInitiateBattle(scn.GetDSCard("cantina"));
        assertTrue(passUntil(scn, LS, scn.GetLSCard("blast"), ""));
        scn.LSPlayCard(scn.GetLSCard("blast"));
        if (!responds(scn, DS, scn.GetDSCard("anger"), "Cancel"))
            return false;
        scn.DSPlayCard(scn.GetDSCard("anger"), "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
        return true;
    }

    @Test
    public void VadersAngerPrintedTextCancelsBlastTheDoorKidAtVadersSite() {
        assertTrue(cancelsBlastTheDoor("211_16o", true));
        assertFalse(cancelsBlastTheDoor("211_16o", false));
        assertFalse(cancelsBlastTheDoor("211_16o1", true));
    }

    @Test
    public void VadersAngerPrintedTextCancelsRebelBarrierAtVadersSiteOnly() {
        for (boolean vaderThere : new boolean[]{true, false}) {
            var scn = withAnger("211_16o");
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(vaderThere ? site : scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
            scn.MoveCardsToDSHand(scn.GetDSCard("st1"));
            scn.MoveCardsToLSHand(scn.GetLSCard("barrier"));
            scn.LSActivateForceCheat(3);
            scn.DSActivateForceCheat(3);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("st1"));
            scn.DSChooseCard(site);
            assertTrue(passUntil(scn, LS, scn.GetLSCard("barrier"), ""));
            scn.LSPlayCard(scn.GetLSCard("barrier"));
            if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("st1")))
                scn.LSChooseCard(scn.GetDSCard("st1"));
            assertEquals(vaderThere, responds(scn, DS, scn.GetDSCard("anger"), "Cancel"));
        }
    }

    private static boolean lightSideMayCancelLightsaberDestiny(String anger, boolean play) {
        var scn = battleAt(anger, "corridor", "vader");
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        if (play) {
            scn.DSPlayCard(scn.GetDSCard("anger"), "Prevent destinies");
            scn.PassAllResponses();
            scn.LSPass();
        }
        //in the same turn
        scn.DSInitiateBattle(scn.GetDSCard("corridor"));
        scn.PassBattleStartResponses();
        if (scn.AwaitingLSWeaponsSegmentActions())
            scn.LSPass();
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (offered(scn, LS, scn.GetLSCard("rescue"), "Cancel destiny"))
                return true;
            step(scn);
        }
        return false;
    }

    @Test
    public void VadersAngerE1KeepsLightsaberDestinyFromBeingCanceled() {
        assertTrue(lightSideMayCancelLightsaberDestiny("211_16o1", false));
        assertFalse(lightSideMayCancelLightsaberDestiny("211_16o1", true));
    }

    @Test
    public void VadersAngerE1CancelsItsATrapWithoutVader() {
        for (String anger : new String[]{"211_16o1", "211_16"}) {
            var scn = battleAt(anger, "cantina", "st1", "st2");
            scn.MoveCardsToLSHand(scn.GetLSCard("trap"));
            scn.DSInitiateBattle(scn.GetDSCard("cantina"));
            assertTrue(passUntil(scn, LS, scn.GetLSCard("trap"), ""));
            scn.LSPlayCard(scn.GetLSCard("trap"));
            assertEquals(anger, anger.equals("211_16o1"), responds(scn, DS, scn.GetDSCard("anger"), "Cancel"));
            if (anger.equals("211_16o1")) {
                scn.DSPlayCard(scn.GetDSCard("anger"), "Cancel");
                scn.PassAllResponses();
                assertTrue(scn.IsActiveBattle());
            }
        }
    }

    @Test
    public void VadersAngerTextStates() {
        assertState(withAnger("211_16o").GetDSCard("anger").getBlueprint(), "211_16", "Printed", LocalDate.of(2019, 8, 2), "If a lightsaber swung by Vader just 'hit' a character, cancel that character's game text. OR If you just drew Vader for destiny, take him into hand to cancel and redraw that destiny. OR At Vader's site, cancel Blast The Door, Kid!; Dodge; or Rebel Barrier.");
        assertState(withAnger("211_16o1").GetDSCard("anger").getBlueprint(), "211_16", "PC-E1", LocalDate.of(2020, 3, 22), "For remainder of turn, opponent may not cancel your lightsaber weapon (or 'choke') destiny draws. OR If Vader in battle alone, your total battle destiny is +1 for each character in battle. OR Cancel It's A Trap!");
    }
}
