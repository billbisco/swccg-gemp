package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Tatooine: Mos Eisley */
public class Card_1_295_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "1_295"); // Tatooine: Mos Eisley
                    put("spy", "1_177"); // Garindan
                    put("thief", "2_102"); // Reegesk
                    put("hunter", "2_85"); // Danz Borin
                    put("smuggler", "1_190"); // Ponda Baba
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MosEisleyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tatooine: Mos Eisley", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MosEisleyAddsOneToPowerAndForfeitOfDarkSidesSpiesThievesBountyHuntersAndSmugglersHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("spy"), scn.GetDSCard("thief"), scn.GetDSCard("hunter"), scn.GetDSCard("smuggler"), scn.GetDSCard("trooper"));
        for (String name : new String[]{"spy", "thief", "hunter", "smuggler"}) {
            var character = scn.GetDSCard(name);
            assertEquals(character.getBlueprint().getPower() + 1, scn.GetPower(character), scn.epsilon);
            assertEquals(character.getBlueprint().getForfeit() + 1, scn.GetForfeit(character), scn.epsilon);
        }
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
    }

    @Test
    public void MosEisleyDoesNotAffectLightSidesSmugglerHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("han"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("han")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("han")));
    }

    @Test
    public void MosEisleyDoesNotAffectCharactersAtOtherSites() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("spy"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("spy")));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("spy")));
    }
}
