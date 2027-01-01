package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Bothawui */
public class Card_7_110o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_110o"); // Bothawui
                    put("leia", "1_17"); // Leia Organa
                    put("medium", "7_149"); // Spiral
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BothawuiPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bothawui", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.SPECIAL_EDITION);
        }});
        assertEquals(List.of(1, 2), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetDeployForce(String character, boolean atBothawui) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(atBothawui ? scn.GetLSCard("card") : scn.GetLSStartingLocation(), scn.GetLSCard("medium"));
        scn.BoardAsPassenger(scn.GetLSCard("medium"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(scn.GetLSCard("medium"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("medium"), scn.GetLSCard(character)));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void BothawuiPrintedMakesYourSpiesDeployForOneLessHere() {
        assertEquals(3 - 1, GetDeployForce("leia", true));
        assertEquals(3, GetDeployForce("leia", false));
    }

    @Test
    public void BothawuiPrintedReducesOpponentsForceDrainHereForEachOfYourSpies() {
        for (boolean spy : new boolean[]{false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("card"));
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tie"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("medium"));
            scn.BoardAsPassenger(scn.GetLSCard("medium"), spy ? scn.GetLSCard("leia") : scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(!spy, scn.DSForceDrainAvailable(scn.GetLSCard("card")) && scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS) > 1);
        }
    }
}
