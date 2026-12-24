package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_137_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("firepower", "8_137");
                    put("scout", "8_92");
                    put("scoutblaster", "8_179");
                    put("rifle", "1_312");
                    put("stormtrooper", "1_194");
                    put("dh17", "1_317");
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
    public void CompactFirepowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("firepower").getBlueprint();

        assertEquals("Compact Firepower", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Fire(VirtualTableScenario scn, PhysicalCardImpl weapon, int destiny) {
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var trooper = scn.GetLSCard("trooper");
        var firepower = scn.GetDSCard("firepower");
        var scout = scn.GetDSCard("scout");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper, scout, luke, trooper);
        scn.AttachCardsTo(stormtrooper, weapon);
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToDSHand(firepower);
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(weapon, "Fire");
        scn.DSChooseCard(luke);
        scn.PassResponses("Use ");
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
    }

    private void FireAndPlay(VirtualTableScenario scn, PhysicalCardImpl weapon, int destiny) {
        var firepower = scn.GetDSCard("firepower");
        Fire(scn, weapon, destiny);
        scn.LSPass();
        scn.DSPlayCard(firepower);
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(firepower));
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void CompactFirepowerTargetMayNotUseWeaponsWhenDestinyIsThree() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var scoutblaster = scn.GetDSCard("scoutblaster");

        FireAndPlay(scn, scoutblaster, 3);
        assertFalse(scn.LSCardActionAvailable(blaster));
        assertEquals(3, scn.GetPower(luke));
        assertEquals(7, scn.GetForfeit(luke));
    }

    @Test
    public void CompactFirepowerTargetMayNotUseWeaponsWhenDestinyIsOne() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var scoutblaster = scn.GetDSCard("scoutblaster");

        FireAndPlay(scn, scoutblaster, 1);
        assertFalse(scn.LSCardActionAvailable(blaster));
    }

    @Test
    public void CompactFirepowerTargetIsPowerAndForfeitZeroWhenDestinyIsFour() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var scoutblaster = scn.GetDSCard("scoutblaster");

        FireAndPlay(scn, scoutblaster, 4);
        assertEquals(0, scn.GetPower(luke));
        assertEquals(0, scn.GetForfeit(luke));
        assertTrue(scn.LSCardActionAvailable(blaster, "Fire"));
    }

    @Test
    public void CompactFirepowerDoesNothingWhenDestinyIsZero() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var scoutblaster = scn.GetDSCard("scoutblaster");

        FireAndPlay(scn, scoutblaster, 0);
        assertEquals(3, scn.GetPower(luke));
        assertEquals(7, scn.GetForfeit(luke));
        assertTrue(scn.LSCardActionAvailable(blaster, "Fire"));
    }

    @Test
    public void CompactFirepowerMayFollowDH17Blaster() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dh17 = scn.GetDSCard("dh17");

        FireAndPlay(scn, dh17, 4);
        assertEquals(0, scn.GetPower(luke));
    }

    @Test
    public void CompactFirepowerCannotFollowOtherWeapon() {
        var scn = GetScenario();
        var firepower = scn.GetDSCard("firepower");
        var rifle = scn.GetDSCard("rifle");

        Fire(scn, rifle, 4);
        scn.LSPass();
        scn.DSExpectDecision("FIRED_WEAPON");
        assertFalse(scn.DSCardPlayAvailable(firepower));
    }
}
