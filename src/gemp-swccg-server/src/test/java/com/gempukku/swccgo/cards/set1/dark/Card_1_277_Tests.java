package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_1_277_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("eye", "1_277");
                    put("vader", "1_168");
                    put("veers", "3_87");
                    put("stormtrooper", "1_194");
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
    public void VadersEyeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("eye").getBlueprint();

        assertEquals("Vader's Eye", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side battles the given characters at Marketplace; Dark Side holds the Interrupt. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl... defenders) {
        var luke = scn.GetLSCard("luke");
        var eye = scn.GetDSCard("eye");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), defenders);
        scn.MoveCardsToDSHand(eye);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSPass();
    }

    @Test
    public void VadersEyeAddsOneToPowerAndOneBattleDestinyWhenVaderDefendsAloneAtSite() {
        var scn = GetScenario();
        var eye = scn.GetDSCard("eye");

        Battle(scn, scn.GetDSCard("vader"));
        int destinies = scn.GetDSBattleDestinyCount();
        int power = scn.GetDSTotalPower();
        scn.DSPlayCard(eye);
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
        assertEquals(power + 1, scn.GetDSTotalPower());
    }

    @Test
    public void VadersEyeAddsOnlyBattleDestinyWhenAnotherImperialWithAbilityMoreThanTwoDefendsAlone() {
        var scn = GetScenario();
        var eye = scn.GetDSCard("eye");

        Battle(scn, scn.GetDSCard("veers"));
        int power = scn.GetDSTotalPower();
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.DSPlayCard(eye);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertEquals(power, scn.GetDSTotalPower());
    }

    @Test
    public void VadersEyeIsNotPlayableWhenVaderIsNotAloneOrImperialHasAbilityTwoOrLess() {
        var scn = GetScenario();
        var eye = scn.GetDSCard("eye");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        //test1: Vader with a stormtrooper
        //test2: a stormtrooper
        Battle(scn, scn.GetDSCard("vader"), scn.GetDSCard("stormtrooper"));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(eye)); //test1
        var other = GetScenario();
        Battle(other, other.GetDSCard("stormtrooper"));
        assertTrue(other.AwaitingDSWeaponsSegmentActions());
        assertFalse(other.DSCardPlayAvailable(other.GetDSCard("eye"))); //test2
    }

    @Test
    public void VadersEyeIsNotPlayableWhenVaderInitiatedTheBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var eye = scn.GetDSCard("eye");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        scn.MoveCardsToDSHand(eye);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(eye));
    }
}
