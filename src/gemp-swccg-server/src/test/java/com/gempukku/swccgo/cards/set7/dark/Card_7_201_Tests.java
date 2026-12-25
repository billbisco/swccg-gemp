package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertTrue;

/** Sandtrooper */
public class Card_7_201_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "7_201"); // Sandtrooper
                    put("desert", "7_281"); // Desert
                    put("trooper", "1_194"); // Stormtrooper
                    put("sandwhirl", "6_148"); // Sandwhirl
                    put("yavin", "1_297"); // Yavin 4: Docking Bay
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SandtrooperStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sandtrooper", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SANDTROOPER);
        }});
    }

    @Test
    public void SandtrooperDeploysOnlyToTatooineOrAnyDesert() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveLocationToTable(scn.GetDSCard("desert"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetDSCard("desert")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("yavin")));
    }

    @Test
    public void SandtrooperPowerMinusOneWhenNotOnTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("card"));
        assertEquals(2 - 1, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void SandtrooperIsImmuneToSandwhirl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("desert"));
        scn.MoveCardsToLocation(scn.GetDSCard("desert"), scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sandwhirl"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("sandwhirl"));
        scn.DSChooseCard(scn.GetDSCard("desert"));
        scn.PassAllResponses();
        scn.DSChooseAction("Make characters missing");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("trooper").isMissing());
        assertFalse(scn.GetDSCard("card").isMissing());
    }
}
