package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi (ability 6)
                    put("han", "1_11"); // Han Solo (ability 3)
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                }},
                new HashMap<>() {{
                    put("ihave", "218_11");
                    put("revenge", "217_20"); // Revenge Of The Sith
                    put("mara", "226_8"); // Mara Jade, The Emperor's Hand (an apprentice, not a Dark Jedi)
                    put("vader", "1_168"); // (Dark Jedi)
                    put("bay", "12_166"); // Coruscant: Docking Bay ([Episode I])
                    put("cantina", "1_290"); // Tatooine: Cantina (not [Episode I])
                    put("coruscant", "12_165"); // Coruscant
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IHaveYouNowStatsAreCorrect() {
        /**
         * Title: I Have You Now
         * Side: Dark
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, Virtual Set 18
         * Set: Virtual Set 18
         * Lore: 'Several fighters have broken off from the main group. Come with me.' Darth Vader targets his TIE fighter's fire-linked blaster cannons at the Rebel pilots in the trench.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ihave").getBlueprint();

        assertEquals("I Have You Now", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'Several fighters have broken off from the main group. Come with me.' Darth Vader targets his TIE fighter's fire-linked blaster cannons at the Rebel pilots in the trench.", card.getLore());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StartWithRevenge(boolean revenge) {
        var scn = Start();
        if (revenge) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("revenge"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ihave"));
        return scn;
    }

    private VirtualTableScenario Battle(boolean revenge, String dark, String light) {
        var scn = StartWithRevenge(revenge);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(dark), scn.GetLSCard(light));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void IHaveYouNowAddsOneBattleDestinyIfDarkJediInBattleWithOpponentsCharacterOfAbilityMoreThanThree() {
        var scn = Battle(true, "vader", "luke");
        int before = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(scn.GetDSCard("ihave"));
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("ihave"));
    }

    @Test
    public void IHaveYouNowAddsNoDestinyWithoutRevengeOrDarkJediOrAbilityMoreThanThree() {
        var scn = Battle(false, "vader", "luke");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ihave")));
        scn = Battle(true, "mara", "luke");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ihave")));
        scn = Battle(true, "vader", "han");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ihave")));
    }

    private VirtualTableScenario MovePhase(boolean revenge, boolean episodeOne, String character, int force) {
        var scn = StartWithRevenge(revenge);
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("coruscant"));
        scn.MoveCardsToLocation(episodeOne ? scn.GetDSCard("bay") : scn.GetDSCard("cantina"), scn.GetDSCard(character));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DrainDSForcePileTo(force);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ihave")));
        scn.SkipToPhase(Phase.MOVE);
        return scn;
    }

    @Test
    public void IHaveYouNowUsesTwoForceToRelocateYourApprenticeFromEpisodeISiteToAnotherSite() {
        //test1: to any other site, but not to a system; test2: 2 Force
        var scn = MovePhase(true, true, "mara", 3);
        scn.DSPlayCard(scn.GetDSCard("ihave"));
        scn.DSChooseCard(scn.GetDSCard("mara"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("cantina"), scn.GetDSStartingLocation(), scn.GetLSStartingLocation())); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("coruscant"), scn.GetDSCard("bay")));
        scn.DSChooseCard(scn.GetDSCard("cantina"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("cantina"), scn.GetDSCard("mara"));
        assertEquals(1, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("ihave"));
    }

    @Test
    public void IHaveYouNowDoesNotRelocateOtherCharacterOrFromOtherSiteOrWithoutRevengeOrForce() {
        var scn = MovePhase(true, true, "vader", 3);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ihave")));
        scn = MovePhase(true, false, "mara", 3);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ihave")));
        scn = MovePhase(false, true, "mara", 3);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ihave")));
        scn = MovePhase(true, true, "mara", 1);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ihave")));
    }
}
