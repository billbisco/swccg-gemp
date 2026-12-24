package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Blast Points */
public class Card_7_247_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("blastPoints", "7_247");
                    put("storm", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("blaster", "1_317"); // Imperial Blaster
                    put("rifle", "1_312"); // Blaster Rifle
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("cannon", "1_313"); // Boosted TIE Cannon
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
    public void BlastPointsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("blastPoints").getBlueprint();
        
        assertEquals("Blast Points", card.getTitle());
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

    /** The bearer battles at the Marketplace and fires the blaster. */
    private void Fires(VirtualTableScenario scn, PhysicalCardImpl bearer) {
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var blastPoints = scn.GetDSCard("blastPoints");
        var blaster = scn.GetDSCard("blaster");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(blastPoints);
        scn.MoveCardsToLocation(dstart, bearer, luke, trooper);
        scn.AttachCardsTo(bearer, blaster);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.DSUseCardAction(blaster);
        scn.DSChooseCard(luke);
    }

    @Test
    public void BlastPointsAddsOneBattleDestinyIfYourTrooperJustFiredACharacterWeapon() {
        var scn = GetScenario();
        var blastPoints = scn.GetDSCard("blastPoints");
        var storm = scn.GetDSCard("storm");
        scn.StartGame();
        Fires(scn, storm);
        int draws = scn.GetDSBattleDestinyCount();
        while (scn.DSGetDecision() == null || !scn.DSCardPlayAvailable(blastPoints)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPlayCard(blastPoints);
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.USED_PILE, blastPoints);
    }

    @Test
    public void BlastPointsMayNotAddBattleDestinyWhenACharacterWhoIsNotATrooperFired() {
        var scn = GetScenario();
        var blastPoints = scn.GetDSCard("blastPoints");
        var tarkin = scn.GetDSCard("tarkin");
        scn.StartGame();
        Fires(scn, tarkin);
        while (!(scn.AwaitingLSWeaponsSegmentActions())) {
            assertFalse(scn.DSGetDecision() != null && scn.DSCardPlayAvailable(blastPoints));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInHand(blastPoints);
    }

    @Test
    public void BlastPointsDeploysACharacterWeaponOnYourTrooperFromReserveDeckDuringYourDeployPhase() {
        var scn = GetScenario();
        //test1: not during your control phase
        //test2: character weapons that may deploy on the trooper only
        //test3: on the trooper, not on Tarkin
        var blastPoints = scn.GetDSCard("blastPoints");
        var storm = scn.GetDSCard("storm");
        var tarkin = scn.GetDSCard("tarkin");
        var blaster = scn.GetDSCard("blaster");
        var rifle = scn.GetDSCard("rifle");
        var saber = scn.GetDSCard("saber");
        var cannon = scn.GetDSCard("cannon");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(blastPoints);
        scn.MoveCardsToLocation(dstart, storm, tarkin);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(blastPoints)); //test1
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfDSReserveDeck(blaster, rifle, saber, cannon);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(blastPoints);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(blaster, rifle)); //test2
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(rifle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(storm, rifle)); //test3
    }

    @Test
    public void BlastPointsMayNotDeployAWeaponWithoutATrooper() {
        var scn = GetScenario();
        var blastPoints = scn.GetDSCard("blastPoints");
        var tarkin = scn.GetDSCard("tarkin");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(blastPoints);
        scn.MoveCardsToLocation(dstart, tarkin);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(blastPoints));
    }
}
