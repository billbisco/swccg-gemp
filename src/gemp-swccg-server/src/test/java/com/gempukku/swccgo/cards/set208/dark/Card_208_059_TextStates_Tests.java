package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.DS;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.offered;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Darth Vader's Lightsaber (V) as first printed (208_59o): Vader is power +1, and instead of firing the lightsaber
 * may cancel a present Jedi's immunity to attrition. No 'throw'.
 */
public class Card_208_059_TextStates_Tests {
    private static VirtualTableScenario battle(String saber) {
        var scn = start("luke=210_20 trooper=1_28", "vader=1_168 saber=" + saber);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        return scn;
    }

    @Test
    public void DarthVadersLightsaberPrintedTextState() {
        var scn = battle("208_59o");
        assertState(scn.GetDSCard("saber").getBlueprint(), "208_59", "Printed", LocalDate.of(2018, 7, 8), "Deploy on Vader. While on Vader, may not be stolen and he is power +1. Instead of firing, may cancel the immunity to attrition of a Jedi present. May target a character for free. Draw two destiny. Target hit, and its forfeit = 0, if total destiny > defense value.");
        assertEquals(1, scn.GetDSCard("saber").getBlueprint().getDestiny(), scn.epsilon);
    }

    @Test
    public void DarthVadersLightsaberPrintedTextMakesVaderPowerPlusOne() {
        assertEquals(battle("208_59").GetPower(battle("208_59").GetDSCard("vader")) + 1, power("208_59o"));
    }

    private static int power(String saber) {
        var scn = battle(saber);
        return scn.GetPower(scn.GetDSCard("vader"));
    }

    @Test
    public void DarthVadersLightsaberPrintedTextCancelsAJedisImmunityInsteadOfFiring() {
        //test1: the choice is offered to this text only; test2: Luke, not the trooper; test3: no longer immune; test4: the lightsaber may not fire any more
        var scn = battle("208_59");
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("saber"), "immunity to attrition")); //test1
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("saber"), "'Throw'"));

        scn = battle("208_59o");
        var saber = scn.GetDSCard("saber");
        var luke = scn.GetLSCard("luke");
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardActionAvailable(saber, "'Throw'"));
        assertTrue(scn.DSCardActionAvailable(saber, "Fire"));
        assertTrue(scn.IsImmuneToAttrition(luke));
        scn.DSUseCardAction(saber, "immunity to attrition");
        if (scn.DSDecisionAvailable("Choose Jedi")) {
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooper"))); //test2
            scn.DSChooseCard(luke);
        }
        scn.PassAllResponses();
        assertFalse(scn.IsImmuneToAttrition(luke)); //test3
        if (scn.AwaitingLSWeaponsSegmentActions())
            scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(saber, "Fire")); //test4
        assertFalse(scn.DSCardActionAvailable(saber, "immunity to attrition"));
    }

    @Test
    public void DarthVadersLightsaberPrintedTextMayStillFire() {
        var scn = battle("208_59o");
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("trooper").isHit());
        if (scn.AwaitingLSWeaponsSegmentActions())
            scn.LSPass();
        assertFalse(offered(scn, DS, scn.GetDSCard("saber"), "immunity to attrition"));
    }
}
