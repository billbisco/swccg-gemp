package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Darth Vader, Dark Lord Of The Sith */
public class Card_7_175_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("car", "5_178"); // Cloud Car
                    put("tie", "1_304"); // TIE Fighter
                    put("motti", "1_164"); // Admiral Motti
                    put("card", "7_175"); // Darth Vader, Dark Lord Of The Sith
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DarthVaderDarkLordOfTheSithStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Darth Vader, Dark Lord Of The Sith", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(8, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario Choke(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard("motti"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Choke"));
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("motti")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    /** Luke's ability is 4. */
    @Test
    public void DarthVaderDarkLordOfTheSithChokesACharacterIfDestinyExceedsAbility() {
        var lost = Choke(5);
        assertFalse(lost.GetLSCard("luke").getZone().isInPlay());
        lost.LSPass();
        assertFalse(lost.DSCardActionAvailable(lost.GetDSCard("card")));
        assertTrue(Choke(4).GetLSCard("luke").getZone().isInPlay());
    }

    @Test
    public void DarthVaderDarkLordOfTheSithIsImmuneToAttritionLessThanFiveAndAddsThreeToPowerOfWhatHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        var vader = scn.GetDSCard("card");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), VirtualTableScenario.epsilon);
        var car = scn.GetDSCard("car");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), car);
        scn.BoardAsPilot(car, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(2 + 3, scn.GetPower(car));
    }
}
