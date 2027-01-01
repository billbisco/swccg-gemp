package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;

/** Kef Bir: Oceanic Wreckage (217_39): older texts.  */
public class Card_217_039_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start() {
        var scn = game(cards("site", "217_39o", "trooper", "1_28", "rey", "204_9", "han", "1_11", "ben", "224_11"),
                cards("kylo", "204_43", "sidious", "14_78", "st", "1_194", "phasma", "204_38"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        return scn;
    }

    @Test
    public void KefBirOceanicWreckagePrintedText() {
        var site = start().GetLSCard("site");
        assertTextState(site, "217_39", "Printed", LocalDate.of(2021, 12, 21));
        assertLocationTexts("Unless you occupy, Kylo and Sidious deploy -1 here.", "Unless Ben Solo, Han, or Rey here, Force drain -1 here.", site);
    }

    private int darkPays(String card, boolean occupied) {
        var scn = start();
        if (occupied) scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetDSCard("st"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        ready(scn, DS, Phase.DEPLOY, 8);
        return pays(scn, DS, scn.GetDSCard(card), scn.GetLSCard("site"));
    }

    @Test
    public void KefBirOceanicWreckagePrintedKyloAndSidiousDeployMinusOneUnlessYouOccupy() {
        assertEquals(5 - 1, darkPays("kylo", false));
        assertEquals(6 - 1, darkPays("sidious", false));
        assertEquals(5, darkPays("kylo", true));
        assertEquals(scnCost("phasma"), darkPays("phasma", false));
    }

    private int scnCost(String card) {
        return start().GetDSCard(card).getBlueprint().getDeployCost().intValue();
    }

    @Test
    public void KefBirOceanicWreckagePrintedForceDrainMinusOneUnlessBenSoloHanOrReyHere() {
        for (String character : List.of("trooper", "rey", "han", "ben")) {
            var scn = start();
            scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard(character));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(character.equals("trooper") ? 1 : 2, drain(scn, LS, scn.GetLSCard("site")));
        }
    }
}
