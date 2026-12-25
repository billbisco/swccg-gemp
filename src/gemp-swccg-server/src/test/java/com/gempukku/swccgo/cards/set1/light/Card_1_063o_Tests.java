package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Rycar Ryjerd */
public class Card_1_063o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_63o");
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("ponda", "1_190"); // Ponda Baba
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void RycarRyjerdPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rycar Ryjerd", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    private void SetUp(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("boba"), scn.GetDSCard("ponda"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
    }

    @Test
    public void RycarRyjerdPrintedGivesAnyNonSmugglerSmugglerSkill() {
        var scn = GetScenario();
        SetUp(scn);
        scn.LSPlayCard(scn.GetLSCard("card"), "non-smuggler");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetDSCard("boba")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(Filters.smuggler.accepts(scn.game(), scn.GetLSCard("luke")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
    }

    @Test
    public void RycarRyjerdPrintedMakesAnySmugglerPowerPlusOne() {
        var scn = GetScenario();
        SetUp(scn);
        scn.LSPlayCard(scn.GetLSCard("card"), "on smuggler");
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetDSCard("ponda")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertEquals(3 + 1, scn.GetPower(scn.GetLSCard("han")));
    }
}
