package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Coruscant 12_89 The Hyperdrive Generator's Gone / We'll Need A New One, 7 side.
 * Printed (12_89o_BACK): "Whenever you draw battle destiny, may retrieve 1 Force (Force retrieved in this way may be
 * taken into hand.)"
 * Players Committee errata (bare 12_89_BACK; 2013 and 2017 slips, 2018 E card, 2023 Advanced Rulebook Appendix A):
 * "Whenever you complete a non-substituted battle destiny draw, may retrieve 1 Force (Force retrieved in this way may
 * be taken into hand)."
 * Texts from the wiki.swccg.com articles for the printed card and the PC Errata 2018 E card.
 */
public class Card_12_089_Tests {
    private static final String RETRIEVE = "Retrieve 1 Force";
    private static final String ERRATA_BACK = "While this side up, your unique (•) Republic characters are power +1 and forfeit +2. Aliens may not have their deploy cost modified and Imperials deploy +1 to Tatooine sites. Whenever you complete a non-substituted battle destiny draw, may retrieve 1 Force (Force retrieved in this way may be taken into hand). While Queen's Royal Starship at a planet system, once during each of opponent's control phases may activate up to 2 Force. Once during each of your control phases, opponent loses 1 Force for each battleground site you occupy with a senator.";
    private static final String PRINTED_BACK = "While this side up, your unique (•) Republic characters are power +1 and forfeit +2. Aliens may not have their deploy cost modified and Imperials deploy +1 to Tatooine sites. Whenever you draw battle destiny, may retrieve 1 Force (Force retrieved in this way may be taken into hand.) While Queen's Royal Starship at a planet system, once during each of opponent's control phases may activate up to 2 Force. Once during each of your control phases, opponent loses 1 Force for each battleground site you occupy with a senator.";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("smoke", "5_69");
                    put("trooperLS", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("conflict", "5_139");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** The response window to a just drawn destiny (its text names the draw when a card has a response to it). */
    private static final String[] DRAWN = { "DESTINY_DRAWN", "Just drew" };
    /** The response window to a completed destiny draw. */
    private static final String[] COMPLETED = { "COMPLETE_DESTINY_DRAW", "Just completed" };

    private static boolean atWindow(VirtualTableScenario scn, String player, String... texts) {
        for (String text : texts) {
            if (scn.DecisionAvailable(player, text))
                return true;
        }
        return false;
    }

    private static void passResponse(VirtualTableScenario scn, String player, String... texts) {
        assertTrue(atWindow(scn, player, texts));
        scn.PlayerPass(player);
    }

    /**
     * Puts the objective (bare errata or printed state) on Light's side of table with its 7 side up, Luke against a
     * stormtrooper at Light's site and a Rebel Trooper in Light's Lost Pile, then has Light initiate battle and agree
     * to draw one battle destiny. Ends at Dark's first response in that destiny draw.
     */
    private PhysicalCardImpl startBattleDestinyDraw(VirtualTableScenario scn, String objectiveId) {
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, objectiveId);
        scn.gameState().addCardToZone(objective, Zone.SIDE_OF_TABLE, scn.LS, true, false, false);
        scn.gameState().flipCard(scn.game(), objective, true);
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooperLS"));
        scn.MoveCardsToLSHand(scn.GetLSCard("smoke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("conflict"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(3);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        assertTrue(scn.LSDecisionAvailable("Do you want to draw 1 battle destiny?"));
        scn.LSChooseYes();
        passResponse(scn, scn.DS, "COST_TO_DRAW_DESTINY_CARD");
        passResponse(scn, scn.LS, "COST_TO_DRAW_DESTINY_CARD");
        passResponse(scn, scn.DS, "ABOUT_TO_DRAW_DESTINY_CARD");
        return objective;
    }

    /** Light substitutes Luke's ability (4) for the battle destiny with Smoke Screen. Ends at Dark's DESTINY_DRAWN response. */
    private void substituteWithSmokeScreen(VirtualTableScenario scn) {
        var smoke = scn.GetLSCard("smoke");
        scn.LSPlayCard(smoke, "Substitute destiny");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        passResponse(scn, scn.DS, "Smoke Screen");
        passResponse(scn, scn.LS, "Smoke Screen");
        passResponse(scn, scn.DS, "PUT_IN_CARD_PILE_FROM_OFF_TABLE");
        passResponse(scn, scn.LS, "PUT_IN_CARD_PILE_FROM_OFF_TABLE");
        passResponse(scn, scn.DS, "ABOUT_TO_DRAW_DESTINY_CARD");
        passResponse(scn, scn.LS, "ABOUT_TO_DRAW_DESTINY_CARD");
        assertTrue(atWindow(scn, scn.DS, DRAWN));
    }

    /** Dark cancels Light's battle destiny just drawn with End This Destructive Conflict (LOST). */
    private void darkCancelsTheBattleDestiny(VirtualTableScenario scn) {
        var conflict = scn.GetDSCard("conflict");
        assertTrue(atWindow(scn, scn.DS, DRAWN));
        scn.DSPlayCard(conflict, "LOST: ");
        passResponse(scn, scn.LS, "Use 3 Force");
        passResponse(scn, scn.DS, "Use 3 Force");
        passResponse(scn, scn.LS, "End This Destructive Conflict");
        passResponse(scn, scn.DS, "End This Destructive Conflict");
        passResponse(scn, scn.LS, "PUT_IN_CARD_PILE_FROM_OFF_TABLE");
        passResponse(scn, scn.DS, "PUT_IN_CARD_PILE_FROM_OFF_TABLE");
        assertInZone(Zone.TOP_OF_LOST_PILE, conflict);
    }

    /**
     * Uses the retrieval, passes the responses and takes the retrieved card (the top of Light's Lost Pile) into hand.
     * Ends at Dark's next response in the window the retrieval was used in.
     */
    private void retrieveIntoHand(VirtualTableScenario scn, PhysicalCardImpl objective) {
        int lost = scn.GetLSLostPileCount();
        int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(objective, RETRIEVE);
        passResponse(scn, scn.DS, "FORCE_RETRIEVAL_INITIATED");
        passResponse(scn, scn.LS, "FORCE_RETRIEVAL_INITIATED");
        passResponse(scn, scn.DS, "FORCE_RETRIEVAL_ABOUT_TO_RETRIEVE");
        passResponse(scn, scn.LS, "FORCE_RETRIEVAL_ABOUT_TO_RETRIEVE");
        assertTrue(scn.LSDecisionAvailable("Choose where to retrieve"));
        scn.LSChoose("Hand");
        passResponse(scn, scn.DS, "RETRIEVED_FORCE");
        passResponse(scn, scn.LS, "RETRIEVED_FORCE");
        assertEquals(lost - 1, scn.GetLSLostPileCount());
        assertEquals(hand + 1, scn.GetLSHandCount());
    }

    @Test
    public void WellNeedANewOneErrataAndPrintedSidesHaveTheirTexts() {
        //test1: bare 12_89 flips to the errata text (no text state)
        //test2: 12_89o flips to the printed text, text state Printed, same card as the bare back
        var library = VirtualTableScenario._cardLibrary;
        SwccgCardBlueprint errata = library.getSwccgoCardBlueprintBack("12_89");
        SwccgCardBlueprint printed = library.getSwccgoCardBlueprintBack("12_89o");

        for (SwccgCardBlueprint back : new SwccgCardBlueprint[] { errata, printed }) {
            assertEquals("We'll Need A New One", back.getTitle());
            assertEquals(Side.LIGHT, back.getSide());
            assertEquals(ExpansionSet.CORUSCANT, back.getExpansionSet());
            assertEquals(Rarity.U, back.getRarity());
            assertFalse(back.hasVirtualSuffix());
            VirtualTableScenario scn = GetScenario();
            scn.BlueprintCardTypeCheck(back, new ArrayList<>() {{
                add(CardType.OBJECTIVE);
            }});
            scn.BlueprintIconCheck(back, new ArrayList<>() {{
                add(Icon.OBJECTIVE);
                add(Icon.CORUSCANT);
                add(Icon.EPISODE_I);
            }});
            scn.BlueprintKeywordCheck(back, new ArrayList<Keyword>());
        }

        assertEquals(ERRATA_BACK, errata.getGameText()); //test1
        assertNull(errata.getTextState()); //test1
        assertEquals(PRINTED_BACK, printed.getGameText()); //test2
        assertEquals("Printed", printed.getTextState().label()); //test2
        assertEquals("12_89_BACK", printed.getTextState().currentId()); //test2
    }

    @Test
    public void WellNeedANewOneRetrievesAfterCompletedBattleDestinyDraw() {
        //test1: errata: no retrieval when the destiny is just drawn
        //test2: errata: retrieval offered when the draw completes, and the Force may be taken into hand
        var scn = GetScenario();
        var objective = startBattleDestinyDraw(scn, "12_89");
        passResponse(scn, scn.LS, "About to draw battle destiny");
        passResponse(scn, scn.DS, DRAWN);

        assertTrue(atWindow(scn, scn.LS, DRAWN));
        assertFalse(scn.LSCardActionAvailable(objective, RETRIEVE)); //test1
        scn.LSPass();
        passResponse(scn, scn.DS, COMPLETED);

        assertTrue(atWindow(scn, scn.LS, COMPLETED));
        retrieveIntoHand(scn, objective); //test2
    }

    @Test
    public void WellNeedANewOneDoesNotRetrieveForSubstitutedBattleDestiny() {
        //test1: errata: a substituted battle destiny offers no retrieval when drawn or when completed
        var scn = GetScenario();
        var objective = startBattleDestinyDraw(scn, "12_89");
        substituteWithSmokeScreen(scn);
        passResponse(scn, scn.DS, DRAWN);

        assertTrue(atWindow(scn, scn.LS, DRAWN));
        assertFalse(scn.LSCardActionAvailable(objective, RETRIEVE)); //test1
        scn.LSPass();
        passResponse(scn, scn.DS, COMPLETED);

        assertTrue(atWindow(scn, scn.LS, COMPLETED));
        assertFalse(scn.LSCardActionAvailable(objective, RETRIEVE)); //test1
        scn.LSPass();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("trooperLS"));
    }

    @Test
    public void WellNeedANewOneDoesNotRetrieveForCanceledBattleDestiny() {
        //test1: errata: a canceled battle destiny never completes, so no retrieval is offered
        var scn = GetScenario();
        var objective = startBattleDestinyDraw(scn, "12_89");
        scn.EnsureDSForcePile(3);
        passResponse(scn, scn.LS, "About to draw battle destiny");
        darkCancelsTheBattleDestiny(scn);

        assertTrue(atWindow(scn, scn.LS, DRAWN));
        assertFalse(scn.LSCardActionAvailable(objective, RETRIEVE)); //test1
        scn.LSPass();
        passResponse(scn, scn.DS, DRAWN);
        passResponse(scn, scn.DS, "BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        assertTrue(scn.LSDecisionAvailable("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER"));
        assertFalse(scn.LSCardActionAvailable(objective, RETRIEVE)); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("trooperLS"));
    }

    @Test
    public void WellNeedANewOnePrintedRetrievesWhenBattleDestinyIsDrawn() {
        //test1: printed: retrieval offered as soon as the battle destiny is drawn
        //test2: printed: one retrieval per draw (not offered again in that window or when the draw completes)
        var scn = GetScenario();
        var objective = startBattleDestinyDraw(scn, "12_89o");
        passResponse(scn, scn.LS, "About to draw battle destiny");
        passResponse(scn, scn.DS, DRAWN);

        assertTrue(atWindow(scn, scn.LS, DRAWN));
        retrieveIntoHand(scn, objective); //test1

        passResponse(scn, scn.DS, DRAWN);
        assertTrue(atWindow(scn, scn.LS, DRAWN));
        assertFalse(scn.LSCardActionAvailable(objective, RETRIEVE)); //test2
        scn.LSPass();
        passResponse(scn, scn.DS, COMPLETED);
        assertTrue(atWindow(scn, scn.LS, COMPLETED));
        assertFalse(scn.LSCardActionAvailable(objective, RETRIEVE)); //test2
    }

    @Test
    public void WellNeedANewOnePrintedRetrievesForSubstitutedBattleDestiny() {
        //test1: printed: a substituted battle destiny is a destiny draw, so the retrieval is offered
        var scn = GetScenario();
        var objective = startBattleDestinyDraw(scn, "12_89o");
        substituteWithSmokeScreen(scn);
        passResponse(scn, scn.DS, DRAWN);

        assertTrue(atWindow(scn, scn.LS, DRAWN));
        retrieveIntoHand(scn, objective); //test1
    }

    @Test
    public void WellNeedANewOnePrintedRetrievesForCanceledBattleDestiny() {
        //test1: printed: the battle destiny was drawn, so the retrieval is still offered after Dark cancels it
        var scn = GetScenario();
        var objective = startBattleDestinyDraw(scn, "12_89o");
        scn.EnsureDSForcePile(3);
        passResponse(scn, scn.LS, "About to draw battle destiny");
        darkCancelsTheBattleDestiny(scn);

        assertTrue(atWindow(scn, scn.LS, DRAWN));
        retrieveIntoHand(scn, objective); //test1
    }
}
