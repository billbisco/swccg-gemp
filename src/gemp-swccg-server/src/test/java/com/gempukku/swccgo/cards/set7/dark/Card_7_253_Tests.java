package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** I Can't Shake Him! */
public class Card_7_253_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("yavin", "1_135"); // Yavin 4
                }},
                new HashMap<>() {{
                    put("iCantShakeHim", "7_253");
                    put("scout", "1_303"); // TIE Advanced x1
                    put("cannon", "1_313"); // Boosted TIE Cannon
                    put("beam", "2_115"); // Tractor Beam
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("turbo", "1_323"); // Turbolaser Battery
                    put("storm", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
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
    public void ICantShakeHimStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("iCantShakeHim").getBlueprint();
        
        assertEquals("I Can't Shake Him!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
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

    @Test
    public void ICantShakeHimAddsOneBattleDestinyIfYourStarfightersStarshipWeaponWasJustFired() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var iCantShakeHim = scn.GetDSCard("iCantShakeHim");
        var scout = scn.GetDSCard("scout");
        var cannon = scn.GetDSCard("cannon");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToDSHand(iCantShakeHim);
        scn.MoveCardsToLocation(yavin, scout, xwing);
        scn.AttachCardsTo(scout, cannon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(yavin);
        assertFalse(scn.DSCardPlayAvailable(iCantShakeHim));
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSUseCardAction(cannon);
        scn.DSChooseCard(xwing);
        while (scn.DSGetDecision() == null || !scn.DSCardPlayAvailable(iCantShakeHim)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(iCantShakeHim);
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.USED_PILE, iCantShakeHim);
    }

    @Test
    public void ICantShakeHimMayNotAddBattleDestinyWhenACapitalStarshipsWeaponWasFired() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var iCantShakeHim = scn.GetDSCard("iCantShakeHim");
        var destroyer = scn.GetDSCard("destroyer");
        var turbo = scn.GetDSCard("turbo");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToDSHand(iCantShakeHim);
        scn.MoveCardsToLocation(yavin, destroyer, xwing);
        scn.AttachCardsTo(destroyer, turbo);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(yavin);
        scn.DSUseCardAction(turbo);
        scn.DSChooseCard(xwing);
        while (!scn.AwaitingLSWeaponsSegmentActions()) {
            assertFalse(scn.DSGetDecision() != null && scn.DSCardPlayAvailable(iCantShakeHim));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(iCantShakeHim);
    }

    @Test
    public void ICantShakeHimDeploysStarshipWeaponOrTractorBeamFromReserveDeckDuringYourDeployPhase() {
        var scn = GetScenario();
        //test1: not during your control phase
        //test2: the starship weapons and the Tractor Beam only
        var yavin = scn.GetLSCard("yavin");
        var iCantShakeHim = scn.GetDSCard("iCantShakeHim");
        var scout = scn.GetDSCard("scout");
        var cannon = scn.GetDSCard("cannon");
        var beam = scn.GetDSCard("beam");
        var destroyer = scn.GetDSCard("destroyer");
        var turbo = scn.GetDSCard("turbo");
        var storm = scn.GetDSCard("storm");
        var blaster = scn.GetDSCard("blaster");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToDSHand(iCantShakeHim);
        scn.MoveCardsToLocation(yavin, scout, destroyer);
        scn.MoveCardsToLocation(dstart, storm);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(iCantShakeHim)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfDSReserveDeck(cannon, beam, turbo, blaster);
        scn.DSPlayCard(iCantShakeHim);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(cannon, beam, turbo)); //test2
        assertEquals(3, scn.DSGetSelectableCount());
        scn.DSChooseCard(beam);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, beam));
    }
}
