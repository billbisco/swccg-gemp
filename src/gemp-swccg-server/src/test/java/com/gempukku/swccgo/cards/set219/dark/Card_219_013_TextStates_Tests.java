package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;

/** Lothal: Imperial Complex (219_13): older texts.  */
public class Card_219_013_TextStates_Tests extends ModernTextStateTestBase {
    @Test
    public void LothalImperialComplexPrintedNonRebelCharactersDeployPlusOne() {
        for (String character : List.of("spy", "trooper", "alien")) {
            var scn = game(cards("spy", "1_17", "trooper", "1_28", "alien", "1_30"), cards("complex", "219_13o"));
            scn.StartGame();
            var complex = scn.GetDSCard("complex");
            assertTextState(complex, "219_13", "Printed", LocalDate.of(2022, 8, 10));
            assertLocationTexts("If you control with a leader, once per battle at a related site, you may deploy a card as a 'react'.", "Your non-Rebel characters deploy +1 here.", complex);
            scn.MoveLocationToTable(complex);
            scn.MoveCardsToLocation(complex, scn.GetLSFiller(1));
            scn.MoveCardsToLSHand(scn.GetLSCard(character));
            ready(scn, LS, Phase.DEPLOY, 8);
            int cost = scn.GetLSCard(character).getBlueprint().getDeployCost().intValue();
            assertEquals(cost + (character.equals("alien") ? 1 : 0), pays(scn, LS, scn.GetLSCard(character), complex));
        }
    }

    @Test
    public void LothalImperialComplexPrintedLetsYourSpiesDeployWithoutOccupying() {
        for (String id : List.of("219_13o", "219_13")) {
            var scn = game(cards("spy", "1_17", "dunes", "1_130"), cards("complex", id));
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("complex"));
            scn.MoveCardsToLSHand(scn.GetLSCard("spy"));
            ready(scn, LS, Phase.DEPLOY, 8);
            scn.LSDeployCard(scn.GetLSCard("spy"));
            assertEquals(id.equals("219_13o"), scn.LSHasCardChoiceAvailable(scn.GetDSCard("complex")));
        }
    }
}
