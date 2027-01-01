package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_15 against the current card. */
public class Card_216_015_TextStates_Tests {
    @Test
    public void ScarifCitadelTowerPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "216_15o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "216_15", "Printed", LocalDate.of(2021, 9, 3),
                null);
        assertEquals("Unless your spy here, total ability of 6 or more required for you to draw battle destiny here.", card.getLocationLightSideGameText());
        assertEquals("If a player just Force drained here, they may raise a converted Scarif location to the top.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertTrue(card.hasIcon(Icon.SCOMP_LINK));
    }

    @Test
    public void ScarifCitadelTowerPrintedHasNoForceDrainBonusForKrennic() {
        for (String id : new String[]{"216_15o", "216_15"}) {
            var scn = started(cards(), cards("tower", id, "krennic", "209_36"));
            scn.MoveLocationToTable(scn.GetDSCard("tower"));
            scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetDSCard("krennic"));
            stepTo(scn, DS, Phase.CONTROL);
            assertEquals(id.equals("216_15o") ? 1 : 2, drain(scn, DS, scn.GetDSCard("tower")));
        }
    }

    @Test
    public void ScarifCitadelTowerPrintedLetsThePlayerWhoDrainedRaiseAConvertedScarifLocation() {
        for (String id : new String[]{"216_15o", "216_15"}) {
            for (boolean dark : new boolean[]{true, false}) {
                var scn = started(cards("beach", "209_24", "rebel", "1_28"), cards("tower", id, "trooper", "1_194", "beach", "216_14"));
                var tower = scn.GetDSCard("tower");
                var darkBeach = scn.GetDSCard("beach");
                scn.MoveLocationToTable(tower);
                scn.MoveLocationToTable(darkBeach);
                // Light Side's Beach converts it
                scn.MoveCardsToHand(scn.GetLSCard("beach"));
                stepTo(scn, LS, Phase.DEPLOY);
                scn.LSDeployLocation(scn.GetLSCard("beach"));
                settle(scn);
                assertTrue(darkBeach.getZone() == Zone.CONVERTED_LOCATIONS);
                String player = dark ? DS : LS;
                scn.MoveCardsToLocation(tower, dark ? scn.GetDSCard("trooper") : scn.GetLSCard("rebel"));
                stepTo(scn, dark ? LS : DS, Phase.DRAW);
                stepTo(scn, player, Phase.CONTROL);
                if (dark) scn.DSForceDrainAt(tower);
                else scn.LSForceDrainAt(tower);
                boolean offered = offeredUntil(scn, player, tower, "Raise", () -> !scn.IsActiveForceDrain() && scn.DecisionAvailable(dark ? LS : DS, "Control action or Pass"));
                assertEquals(id.equals("216_15o"), offered);
                if (offered) {
                    if (dark) scn.DSUseCardAction(tower, "Raise");
                    else scn.LSUseCardAction(tower, "Raise");
                    if (mayChoose(scn, player, scn.GetLSCard("beach"))) {
                        if (dark) scn.DSChooseCard(scn.GetLSCard("beach"));
                        else scn.LSChooseCard(scn.GetLSCard("beach"));
                    }
                    settle(scn);
                    assertEquals(Zone.LOCATIONS, darkBeach.getZone());
                }
            }
        }
    }

    @Test
    public void ScarifCitadelTowerPrintedNeedsAbilitySixForLightBattleDestinyUnlessASpyHere() {
        for (String id : new String[]{"216_15o", "216_15"}) {
            for (boolean spy : new boolean[]{false, true}) {
                var scn = started(cards("luke", "1_19", "spy", "3_26"), cards("tower", id, "trooper", "1_194"));
                var tower = scn.GetDSCard("tower");
                scn.MoveLocationToTable(tower);
                scn.MoveCardsToLocation(tower, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
                if (spy)
                    scn.MoveCardsToLocation(tower, scn.GetLSCard("spy"));
                battle(scn, LS, tower);
                scn.SkipToPowerSegment();
                assertEquals(spy || id.equals("216_15") ? 1 : 0, scn.GetLSBattleDestinyCount());
            }
        }
    }
}
