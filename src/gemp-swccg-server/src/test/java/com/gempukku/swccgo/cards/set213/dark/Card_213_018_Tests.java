package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi (Jedi)
                    put("padawan", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("leia", "1_17"); // Leia Organa (leader of ability 3)
                    put("han", "1_11"); // Han Solo (not a leader, ability 3)
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room (not a battleground)
                }},
                new HashMap<>() {{
                    put("frightening", "213_18");
                    put("brother", "213_6"); // Fifth Brother (Inquisitor)
                    put("vader", "1_168");
                    put("top", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void FarMoreFrighteningThanDeathStatsAreCorrect() {
        /**
         * Title: Far More Frightening Than Death
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 13
         * Set: Virtual Set 13
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("frightening").getBlueprint();

        assertEquals("Far More Frightening Than Death", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario ReadyToPlay() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("frightening"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        return scn;
    }

    @Test
    public void FarMoreFrighteningThanDeathStacksTopCardOfLostPileOnOpponentsLeaderOrCharacterOfAbilityMoreThanThreeAtBattleground() {
        //test1: a leader, or ability > 3; test2: not another character, not at a non-battleground, not your own
        //test3: the top card is stacked face down as a 'Hatred' card; test4: the Interrupt is Used
        var scn = ReadyToPlay();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("throne"), scn.GetLSCard("ben"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("top"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("frightening"), "Hatred");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("luke"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("han"), scn.GetLSCard("ben"), scn.GetDSCard("vader"))); //test2
        scn.DSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("leia"), scn.GetDSCard("top"))); //test3
        assertTrue(scn.GetDSCard("top").isHatredCard());
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("top"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("frightening")); //test4
    }

    @Test
    public void FarMoreFrighteningThanDeathNeedsCardInLostPileToStack() {
        var scn = ReadyToPlay();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(0, scn.GetDSLostPileCount());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("frightening")));
    }

    private VirtualTableScenario Battle(String[] light, boolean hatred, String dark) {
        var scn = ReadyToPlay();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(dark));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        if (hatred) {
            scn.StackCardsFaceDownOn(scn.GetLSCard(light[0]), scn.GetDSCard("top"));
            scn.GetDSCard("top").setHatredCard(true);
        }
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    private int DestinyAdded(String[] light, boolean hatred) {
        var scn = Battle(light, hatred, "brother");
        int before = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(scn.GetDSCard("frightening"), "battle destiny");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("frightening"));
        return scn.GetDSBattleDestinyCount() - before;
    }

    @Test
    public void FarMoreFrighteningThanDeathAddsOneBattleDestinyWithJediPadawanOrHatredCard() {
        assertEquals(1, DestinyAdded(new String[]{"ben"}, false));
        assertEquals(1, DestinyAdded(new String[]{"padawan"}, false));
        assertEquals(1, DestinyAdded(new String[]{"han"}, true));
        assertEquals(1, DestinyAdded(new String[]{"ben", "padawan"}, false));
        assertEquals(1, DestinyAdded(new String[]{"ben", "han"}, true));
    }

    @Test
    public void FarMoreFrighteningThanDeathAddsTwoBattleDestinyWithAllThree() {
        assertEquals(2, DestinyAdded(new String[]{"ben", "padawan"}, true));
    }

    @Test
    public void FarMoreFrighteningThanDeathNeedsInquisitorAndOneOfTheThree() {
        var scn = Battle(new String[]{"han"}, false, "brother");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("frightening")));
        scn = Battle(new String[]{"ben"}, false, "vader");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("frightening"), "battle destiny"));
        scn = Battle(new String[]{"ben"}, false, "brother");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("frightening"), "battle destiny"));
    }
}
