package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Dengar */
public class Card_4_100_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("car", "5_178"); // Cloud Car
                    put("tie", "7_308"); // TIE Defender Mark I
                    put("vader", "1_168"); // Darth Vader
                    put("card", "4_100"); // Dengar
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DengarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dengar", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.DAGOBAH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASSASSIN);
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    @Test
    public void DengarIsPowerPlusOneForEachOpponentsCharacterPresent() {
        var scn = GetScenario();
        scn.StartGame();
        var dengar = scn.GetDSCard("card");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, dengar, scn.GetDSCard("vader"));
        assertEquals(2, scn.GetPower(dengar));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        assertEquals(4, scn.GetPower(dengar));
    }

    @Test
    public void DengarMayReduceHansForfeitToZeroHere() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("han")));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("han")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.LSPass();
        scn.DSPass();
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("han")));
    }

    @Test
    public void DengarAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        var car = scn.GetDSCard("car");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), car);
        assertEquals(2, scn.GetPower(car));
        scn.BoardAsPilot(car, scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(2 + 2, scn.GetPower(car));
    }
}
