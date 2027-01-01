package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.cards.textstates.TextStateScenarios;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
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

public class Card_4_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_19");
                    put("test1", "4_77");
                    put("test1b", "4_77");
                    put("jungle", "4_86");
                    put("yoda", "4_2");
                    put("luke", "1_19");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AtPeaceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("At Peace", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void startTest(VirtualTableScenario scn) {
        var jungle = scn.GetLSCard("jungle");
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var test1 = scn.GetLSCard("test1");
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, yoda, luke);
        scn.MoveCardsToLSHand(test1, card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(test1);
        scn.LSChooseCard(jungle);
        scn.LSChooseCard(yoda);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jungle, test1));
    }

    @Test
    public void AtPeaceRestsTheApprenticeUntilEndOfYourNextTurnAndAddsThreeToTheJediTestItIsRelocatedTo() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var test1 = scn.GetLSCard("test1");

        startTest(scn);
        scn.SkipToLSTurn();
        scn.LSPlayCard(card);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, card));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.LSActionAvailable("Attempt Jedi Test"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSActionAvailable("Attempt Jedi Test"));
        assertTrue(scn.IsAttachedTo(luke, card));
        scn.SkipToDSTurn();
        assertTrue(scn.IsAttachedTo(luke, card));
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.ACTIVATE);
        scn.LSUseCardAction(card, "Relocate to a Jedi Test");
        scn.LSChooseCard(test1);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(test1, card));
        assertTrue(TextStateScenarios.offeredBefore(scn, VirtualTableScenario.LS, test1, "Attempt Jedi Test #1", () -> false));
        scn.PrepareLSDestiny(5); //5 + 1 (Yoda) + 3 + ability 4 is more than 12
        scn.LSChooseAction("Attempt Jedi Test #1");
        scn.PassAllResponses();
        assertEquals(JediTestStatus.COMPLETED, test1.getJediTestStatus());
    }

    @Test
    public void AtPeaceJediTestFailsOnTheSameDestinyWithoutIt() {
        var scn = GetScenario();
        var test1 = scn.GetLSCard("test1");

        startTest(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(5);
        scn.LSChooseAction("Attempt Jedi Test #1");
        scn.PassAllResponses();
        assertFalse(test1.getJediTestStatus() == JediTestStatus.COMPLETED);
    }

    @Test
    public void AtPeaceDeploysOnlyOnAnApprenticeAtTheBeginningOfYourTurn() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var leia = scn.GetLSCard("leia");
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var yoda = scn.GetLSCard("yoda");

        startTest(scn);
        scn.MoveCardsToLocation(jungle, leia);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(card));
        scn.SkipToLSTurn();
        scn.LSPlayCard(card);
        assertTrue(scn.LSHasCardChoiceAvailable(luke));
        assertFalse(scn.LSHasCardChoiceAvailable(leia));
        assertFalse(scn.LSHasCardChoiceAvailable(yoda));
    }

    @Test
    public void AtPeaceLeavesAnotherApprenticeFreeToAttemptJediTests() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var leia = scn.GetLSCard("leia");
        var test1b = scn.GetLSCard("test1b");
        var yoda = scn.GetLSCard("yoda");
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");

        startTest(scn);
        scn.MoveCardsToLocation(jungle, leia);
        scn.AttachCardsTo(jungle, test1b);
        test1b.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, yoda, Filters.sameCardId(yoda));
        test1b.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, leia, Filters.sameCardId(leia));
        scn.SkipToLSTurn();
        scn.LSPlayCard(card);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.LSActionAvailable("Attempt Jedi Test"));
    }
}
