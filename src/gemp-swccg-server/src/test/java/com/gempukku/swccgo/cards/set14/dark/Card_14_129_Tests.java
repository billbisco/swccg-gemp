package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** STAP Blaster Cannons */
public class Card_14_129_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("speeder", "1_149"); // Lukes X34 Landspeeder
                }},
                new HashMap<>() {{
                    put("cannons", "14_129");
                    put("stap", "14_123"); // Single Trooper Aerial Platform
                    put("tt9", "14_125"); // TT-9
                    put("tarkin", "1_179"); // Grand Moff Tarkin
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
    public void STAPBlasterCannonsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannons").getBlueprint();
        
        assertEquals("STAP Blaster Cannons", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
            add(Keyword.LASER_CANNON);
        }});
    }

    @Test
    public void STAPBlasterCannonsDeploysOnYourSTAPForFreeAndAddsThreeToItsPower() {
        var scn = GetScenario();
        //test1: not on another vehicle
        var cannons = scn.GetDSCard("cannons");
        var stap = scn.GetDSCard("stap");
        var tt9 = scn.GetDSCard("tt9");
        var tarkin = scn.GetDSCard("tarkin");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(cannons);
        scn.MoveCardsToLocation(dstart, stap, tt9);
        scn.BoardAsPilot(stap, tarkin);
        scn.SkipToPhase(Phase.DEPLOY);
        int power = scn.GetPower(stap);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(cannons);
        assertTrue(scn.DSHasCardChoiceAvailable(stap));
        assertTrue(scn.DSHasCardChoiceNotAvailable(tt9)); //test1
        scn.DSChooseCard(stap);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(stap, cannons));
        assertEquals(power + 3, scn.GetPower(stap));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /** The cannons target Luke (defense value 4), drawing destinies of 3 and 2; Dark Side chooses the first or the second. Returns whether Luke is hit. */
    private boolean HitsLuke(int chosen) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var cannons = scn.GetDSCard("cannons");
        var stap = scn.GetDSCard("stap");
        var tarkin = scn.GetDSCard("tarkin");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, stap, luke, trooper);
        scn.BoardAsPilot(stap, tarkin);
        scn.AttachCardsTo(stap, cannons);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(cannons);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSDestiny(chosen));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return luke.isHit();
    }

    @Test
    public void STAPBlasterCannonsMayTargetAVehicle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var cannons = scn.GetDSCard("cannons");
        var stap = scn.GetDSCard("stap");
        var tarkin = scn.GetDSCard("tarkin");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, stap, speeder);
        scn.BoardAsPilot(stap, tarkin);
        scn.BoardAsPilot(speeder, luke);
        scn.AttachCardsTo(stap, cannons);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.DSUseCardAction(cannons);
        assertTrue(scn.DSHasCardChoiceAvailable(speeder));
    }

    @Test
    public void STAPBlasterCannonsTargetsForFreeDrawsTwoDestinyAndHitsIfTheChosenOnePlusTwoExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 3 + 2 > 4
        //test2: 2 + 2 is not
        assertTrue(HitsLuke(3)); //test1
        assertFalse(HitsLuke(2)); //test2
    }
}
