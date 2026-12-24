package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_208_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "15_16"); // Wedge
                    put("trooper", "1_28"); // Rebel Trooper
                    put("ben", "15_9"); // Old Ben Kenobi
                }},
                new HashMap<>() {{
                    put("effect", "208_42"); // Where Are Those Droidekas?! (V)
                    put("droid1", "12_104"); // Destroyer Droid
                    put("droid2", "12_104"); // Destroyer Droid
                    put("unique", "14_84"); // OWO-1 With Backup, a unique destroyer droid
                    put("neimoidian", "12_111"); // Neimoidian Pilot
                    put("fett", "15_157"); // Boba Fett
                    put("cantina", "1_290"); // Tatooine: Cantina
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WhereAreThoseDroidekasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("effect").getBlueprint();
        assertEquals("Where Are Those Droidekas?!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card);
    }

    @Test
    public void WhereAreThoseDroidekasMakesNonUniqueDestroyerDroidsCheaperAndForfeitMore() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var droid = scn.GetDSCard("droid1");
        var unique = scn.GetDSCard("unique");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToDSHand(droid, unique, scn.GetDSCard("fett"));
        assertEquals(2, DeployCost(scn, droid), scn.epsilon);
        assertEquals(6, DeployCost(scn, unique), scn.epsilon);
        assertEquals(5, DeployCost(scn, scn.GetDSCard("fett")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid, unique, scn.GetDSCard("fett"));
        assertEquals(4, scn.GetForfeit(droid));
        assertEquals(5, scn.GetForfeit(unique));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("fett")));
    }

    /** Defense value of this character at the Marketplace with these Dark Side characters. */
    private int DefenseWith(VirtualTableScenario scn, String character, String... darkCharacters) {
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        for (String name : darkCharacters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        return scn.GetDefense(scn.GetLSCard(character));
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        return scn;
    }

    @Test
    public void WhereAreThoseDroidekasLowersOpponentsDefenseForEachDestroyerDroidPresent() {
        assertEquals(6, DefenseWith(GetPreparedScenario(), "ben"));
        assertEquals(5, DefenseWith(GetPreparedScenario(), "ben", "droid1"));
        assertEquals(4, DefenseWith(GetPreparedScenario(), "ben", "droid1", "droid2", "neimoidian"));
        assertEquals(6, DefenseWith(GetPreparedScenario(), "ben", "neimoidian"));
    }

    @Test
    public void WhereAreThoseDroidekasDoesNotLowerDefenseBelowThree() {
        assertEquals(3, DefenseWith(GetPreparedScenario(), "wedge", "droid1", "droid2"));
        assertEquals(1, DefenseWith(GetPreparedScenario(), "trooper", "droid1", "droid2"));
    }

    @Test
    public void WhereAreThoseDroidekasNeedsAllYourCharactersAtSitesToBeDroidsOrNeimoidians() {
        var scn = GetPreparedScenario();
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("fett"));
        assertEquals(6, DefenseWith(scn, "ben", "droid1"));
    }
}
