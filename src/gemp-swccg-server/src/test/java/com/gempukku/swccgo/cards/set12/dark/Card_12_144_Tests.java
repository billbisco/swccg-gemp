package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** You Cannot Hide Forever & Mobilization Points */
public class Card_12_144_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jedi", "1_21"); // Obi-Wan Kenobi
                    put("other", "1_11"); // Han Solo
                    put("alter", "1_71"); // Alter
                    put("insert", "4_27"); // Never Tell Me The Odds
                }},
                new HashMap<>() {{
                    put("effect", "12_144"); // You Cannot Hide Forever & Mobilization Points
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("endorFree", "8_117"); // Aratech Corporation
                    put("dsFree", "9_121"); // Combat Response
                    put("notFree", "9_127"); // Insignificant Rebellion
                    put("otherIcon", "6_150"); // Well Guarded
                    put("alterable", "6_143"); // Den Of Thieves
                    put("carida", "8_156"); // Carida
                    put("kuat", "7_286"); // Kuat
                    put("executor", "4_167"); // Executor
                    put("tatooine", "1_289"); // Tatooine
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YouCannotHideForeverMobilizationPointsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("effect").getBlueprint();

        assertEquals("You Cannot Hide Forever & Mobilization Points", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void YouCannotHideForeverAndMobilizationPointsAddsOneToForceGenerationAtEachDockingBayYouOccupy() {
        var scn = GetScenario();
        var bay = scn.GetDSCard("bay");
        var camp = scn.GetDSCard("camp");
        var q = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        assertEquals(1, q.getForceGenerationFromLocation(scn.gameState(), bay, scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(bay, scn.GetDSFiller(1), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(camp, scn.GetDSFiller(2));
        assertEquals(2, q.getForceGenerationFromLocation(scn.gameState(), bay, scn.DS), scn.epsilon);
        assertEquals(1, q.getForceGenerationFromLocation(scn.gameState(), bay, scn.LS), scn.epsilon);
        assertEquals(1, q.getForceGenerationFromLocation(scn.gameState(), camp, scn.DS), scn.epsilon);
    }

    @Test
    public void YouCannotHideForeverAndMobilizationPointsSubtractsOneFromDefenseValueOfOpponentsJedi() {
        var scn = GetScenario();
        var jedi = scn.GetLSCard("jedi");
        var other = scn.GetLSCard("other");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jedi, other);
        int defense = scn.GetDefense(jedi);
        int otherDefense = scn.GetDefense(other);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        assertEquals(defense - 1, scn.GetDefense(jedi));
        assertEquals(otherDefense, scn.GetDefense(other));
    }

    @Test
    public void YouCannotHideForeverAndMobilizationPointsMayBeLostToTakeFreeEndorOrDeathStarIIEffectIntoHand() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var endorFree = scn.GetDSCard("endorFree");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToBottomOfDSReserveDeck(endorFree, scn.GetDSCard("dsFree"), scn.GetDSCard("notFree"), scn.GetDSCard("otherIcon"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(effect, "Take Effect into hand");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, effect);
        assertTrue(DSMayChoose(scn, endorFree));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("dsFree")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("notFree")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("otherIcon")));
        scn.DSChooseCard(endorFree);
        scn.PassAllResponses();
        assertInHand(endorFree);
    }

    @Test
    public void YouCannotHideForeverAndMobilizationPointsIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"), scn.GetDSCard("alterable"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jedi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("alter"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("alterable")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("effect")));
    }

    @Test
    public void YouCannotHideForeverAndMobilizationPointsCancelsNeverTellMeTheOdds() {
        var scn = GetScenario();
        var insert = scn.GetLSCard("insert");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToLSHand(insert);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(insert);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, insert);
    }

    @Test
    public void YouCannotHideForeverAndMobilizationPointsTakesSystemOrExecutorIntoHandOncePerGame() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var kuat = scn.GetDSCard("kuat");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToBottomOfDSReserveDeck(kuat, scn.GetDSCard("carida"), scn.GetDSCard("executor"), scn.GetDSCard("tatooine"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(effect, "Take system or Executor");
        assertTrue(DSMayChoose(scn, kuat));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("carida")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("executor")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("tatooine")));
        scn.DSChooseCard(kuat);
        scn.PassAllResponses();
        assertInHand(kuat);

        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(effect, "Take Effect into hand"));
        assertFalse(scn.DSCardActionAvailable(effect, "Take system or Executor"));
    }
}
