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

public class Card_8_098_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("misik", "8_98");
                    put("barich", "8_111");
                    put("bike", "8_169");
                    put("walker", "8_172");
                    put("scoutblaster", "8_179");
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
    public void CorporalMisikStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("misik").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
        }});
    }

    @Test
    public void CorporalMisikAddsThreeToPowerOfSpeederBikeHePilots() {
        var scn = GetScenario();
        //test1: 1 + 3
        //test2: nothing for another vehicle
        var misik = scn.GetDSCard("misik");
        var bike = scn.GetDSCard("bike");
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bike, walker);
        scn.BoardAsPilot(bike, misik);
        assertEquals(1 + 3, scn.GetPower(bike)); //test1
        scn.MoveCardsToDSHand(misik);
        scn.BoardAsPilot(walker, misik);
        assertEquals(3, scn.GetPower(walker)); //test2
    }

    /** Misik fires the weapon at Luke, whose defense value is 4, and draws the destiny. */
    private void MisikFiresAtLuke(VirtualTableScenario scn, PhysicalCardImpl weapon, int destiny) {
        var luke = scn.GetLSCard("luke");
        var misik = scn.GetDSCard("misik");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, misik, luke);
        scn.AttachCardsTo(misik, weapon);
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(weapon);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void CorporalMisikAddsOneToHisTotalWeaponDestinyWhenFiringAScoutBlaster() {
        var scn = GetScenario();
        //test1: 4 + 1 is more than 4
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        MisikFiresAtLuke(scn, scn.GetDSCard("scoutblaster"), 4);
        assertTrue(luke.isHit()); //test1
    }

    @Test
    public void CorporalMisikAddsNoMoreThanOneToHisTotalWeaponDestiny() {
        var scn = GetScenario();
        //test1: 3 + 1 is not more than 4
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        MisikFiresAtLuke(scn, scn.GetDSCard("scoutblaster"), 3);
        assertFalse(luke.isHit()); //test1
    }

    @Test
    public void CorporalMisikDoesNotAddToWeaponDestinyOfAnotherWeapon() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        MisikFiresAtLuke(scn, scn.GetDSCard("blaster"), 4);
        assertFalse(luke.isHit());
    }

    /** Misik, on a speeder bike of maneuver 5 or on foot, battles Luke; Barich is at the given site. */
    private void MisikBattlesLuke(VirtualTableScenario scn, boolean riding, PhysicalCardImpl barichSite) {
        var luke = scn.GetLSCard("luke");
        var misik = scn.GetDSCard("misik");
        var barich = scn.GetDSCard("barich");
        var bike = scn.GetDSCard("bike");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, bike, luke);
        if (riding)
            scn.BoardAsPilot(bike, misik);
        else
            scn.MoveCardsToLocation(site, misik);
        scn.MoveCardsToLocation(barichSite, barich);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void CorporalMisikMayAddManeuverOfHisVehicleToTotalPowerOnceWhenInBattleWithBarich() {
        var scn = GetScenario();
        //test1: maneuver 5
        //test2: once per battle
        var misik = scn.GetDSCard("misik");
        var bike = scn.GetDSCard("bike");
        scn.StartGame();
        MisikBattlesLuke(scn, true, scn.GetDSStartingLocation());
        int power = scn.GetDSTotalPower();
        assertEquals(5, scn.GetManeuver(bike));
        scn.DSUseCardAction(misik, "maneuver");
        scn.PassAllResponses();
        assertEquals(power + 5, scn.GetDSTotalPower()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(misik, "maneuver")); //test2
    }

    @Test
    public void CorporalMisikCannotAddManeuverWithoutBarichInTheBattle() {
        var scn = GetScenario();
        var misik = scn.GetDSCard("misik");
        scn.StartGame();
        MisikBattlesLuke(scn, true, scn.GetLSStartingLocation());
        assertFalse(scn.DSCardActionAvailable(misik, "maneuver"));
    }

    @Test
    public void CorporalMisikCannotAddManeuverWhileOnFoot() {
        var scn = GetScenario();
        var misik = scn.GetDSCard("misik");
        scn.StartGame();
        MisikBattlesLuke(scn, false, scn.GetDSStartingLocation());
        assertFalse(scn.DSCardActionAvailable(misik, "maneuver"));
    }
}
