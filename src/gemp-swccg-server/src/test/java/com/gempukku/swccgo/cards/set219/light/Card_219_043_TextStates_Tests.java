package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/** Phoenix Squadron Operations (219_43): older texts.  */
public class Card_219_043_TextStates_Tests extends ModernTextStateTestBase {
    private int cost(String id, String character) {
        var scn = game(cards("ops", id, "lothal", "219_38", "chopper", "208_2", "ezra", "210_14", "hero", "219_33", "luke", "1_19", "sabine", "207_9", "wedge", "2_23", "zeb", "208_13"), cards());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("lothal"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ops"));
        return scn.GetDeployCost(scn.GetLSCard(character)) - scn.GetLSCard(character).getBlueprint().getDeployCost().intValue();
    }

    @Test
    public void PhoenixSquadronOperationsPrintedText() {
        var scn = game(cards("ops", "219_43o"), cards());
        assertTextState(scn.GetLSCard("ops"), "219_43", "Printed", LocalDate.of(2022, 8, 10));
        assertGameText("If Lothal on table, deploy on table. Your Phoenix Squadron characters are deploy -1. Once per turn, may [download] Malachor, Mandalore, or Seelos (or Chopper, Wedge, Zeb, or an A-wing to a Lothal location). [Immune to Alter.]", scn.GetLSCard("ops"));
    }

    @Test
    public void PhoenixSquadronOperationsPrintedAllYourPhoenixSquadronCharactersDeployMinusOne() {
        for (String character : List.of("chopper", "ezra", "hero", "luke", "sabine", "wedge", "zeb")) {
            var scn = game(cards("character", Map.of("chopper", "208_2", "ezra", "210_14", "hero", "219_33", "luke", "1_19", "sabine", "207_9", "wedge", "2_23", "zeb", "208_13").get(character)), cards());
            boolean phoenix = Filters.Phoenix_Squadron_character.accepts(scn.game(), scn.GetLSCard("character"));
            assertEquals(character, phoenix ? -1 : 0, cost("219_43o", character));
        }
        // Ezra, Hero Of Phoenix Squadron is Phoenix Squadron and is not one of the three the current text names
        assertEquals(-1, cost("219_43o", "hero"));
        assertEquals(0, cost("219_43", "hero"));
    }

    @Test
    public void PhoenixSquadronOperationsPrintedEzraPaysOneLess() {
        var scn = game(cards("ops", "219_43o", "lothal", "219_38", "temple", "219_41", "hero", "219_33"), cards());
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("lothal"));
        scn.MoveLocationToTable(scn.GetLSCard("temple"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ops"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hero"));
        ready(scn, LS, Phase.DEPLOY, 8);
        assertEquals(5 - 1 - 1, pays(scn, LS, scn.GetLSCard("hero"), scn.GetLSCard("temple")));
    }
}
