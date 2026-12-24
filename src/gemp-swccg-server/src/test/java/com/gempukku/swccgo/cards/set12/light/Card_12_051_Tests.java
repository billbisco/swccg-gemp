package com.gempukku.swccgo.cards.set12.light;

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

/** Your Insight Serves You Well & Staging Areas */
public class Card_12_051_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "12_51"); // Your Insight Serves You Well & Staging Areas
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                    put("endorFree", "8_36"); // Commando Training
                    put("dsFree", "9_39"); // Squadron Assignments
                    put("notFree", "9_34"); // I Feel The Conflict
                    put("otherIcon", "7_75"); // S-foils
                    put("alterable", "7_75"); // S-foils
                }},
                new HashMap<>() {{
                    put("jedi", "1_168"); // Darth Vader
                    put("other", "5_91"); // Boba Fett
                    put("alter", "1_234"); // Alter
                    put("insert", "4_114"); // 3,720 To 1
                    put("scan", "1_266"); // Scanning Crew
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YourInsightServesYouWellStagingAreasStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("Your Insight Serves You Well & Staging Areas", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void YourInsightServesYouWellAndStagingAreasAddsOneToForceGenerationAtEachDockingBayYouOccupy() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        var camp = scn.GetLSCard("camp");
        var q = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        assertEquals(1, q.getForceGenerationFromLocation(scn.gameState(), bay, scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(bay, scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(camp, scn.GetLSFiller(2));
        assertEquals(2, q.getForceGenerationFromLocation(scn.gameState(), bay, scn.LS), scn.epsilon);
        assertEquals(1, q.getForceGenerationFromLocation(scn.gameState(), bay, scn.DS), scn.epsilon);
        assertEquals(1, q.getForceGenerationFromLocation(scn.gameState(), camp, scn.LS), scn.epsilon);
    }

    @Test
    public void YourInsightServesYouWellAndStagingAreasSubtractsOneFromDefenseValueOfOpponentsDarkJedi() {
        var scn = GetScenario();
        var jedi = scn.GetDSCard("jedi");
        var other = scn.GetDSCard("other");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jedi, other);
        int defense = scn.GetDefense(jedi);
        int otherDefense = scn.GetDefense(other);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        assertEquals(defense - 1, scn.GetDefense(jedi));
        assertEquals(otherDefense, scn.GetDefense(other));
    }

    @Test
    public void YourInsightServesYouWellAndStagingAreasMayBeLostToTakeFreeEndorOrDeathStarIIEffectIntoHand() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var endorFree = scn.GetLSCard("endorFree");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToBottomOfLSReserveDeck(endorFree, scn.GetLSCard("dsFree"), scn.GetLSCard("notFree"), scn.GetLSCard("otherIcon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(effect, "Take Effect into hand");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, effect);
        assertTrue(LSMayChoose(scn, endorFree));
        assertTrue(LSMayChoose(scn, scn.GetLSCard("dsFree")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("notFree")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("otherIcon")));
        scn.LSChooseCard(endorFree);
        scn.PassAllResponses();
        assertInHand(endorFree);
    }

    @Test
    public void YourInsightServesYouWellAndStagingAreasIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"), scn.GetLSCard("alterable"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("jedi"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("alter"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("alterable")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("effect")));
    }

    @Test
    public void YourInsightServesYouWellAndStagingAreasCancelsScanningCrew() {
        var scn = GetScenario();
        var scan = scn.GetDSCard("scan");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.MoveCardsToDSHand(scan);
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scan);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scan);
    }

    @Test
    public void YourInsightServesYouWellAndStagingAreasCancels3720To1() {
        var scn = GetScenario();
        var insert = scn.GetDSCard("insert");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.MoveCardsToDSHand(insert);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(insert);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, insert);
    }
}
