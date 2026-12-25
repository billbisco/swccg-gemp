package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Strikeforce */
public class Card_601_162_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_162"); // Strikeforce
                    put("starship", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("interrupt", "4_152"); // Unexpected Interruption
                    put("interrupt2", "4_152"); // Unexpected Interruption
                    put("pick", "1_267"); // Sense
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void StrikeforceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Strikeforce", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
            add(Icon.GRABBER);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    private void PlayOpponentsInterrupt(VirtualTableScenario scn, String interrupt) {
        scn.DSPlayCard(scn.GetDSCard(interrupt));
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.ActionAvailable(VirtualTableScenario.LS, scn.GetLSCard("card"), "Grab")) && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    private VirtualTableScenario GetGrabbed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("interrupt"), scn.GetDSCard("interrupt2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("pick"));
        PlayOpponentsInterrupt(scn, "interrupt");
        scn.LSUseCardAction(scn.GetLSCard("card"), "Grab");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("pick"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetDSCard("interrupt")));
        return scn;
    }

    @Test
    public void StrikeforceStacksOpponentsInterruptAndEachNewOneOfSameName() {
        var scn = GetGrabbed();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("interrupt2"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetDSCard("interrupt2")));
    }

    @Test
    public void StrikeforceMayBePlacedInLostPileToRetrieveStarship() {
        var scn = GetGrabbed();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("starship"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Place in Lost Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("starship"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("starship"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("interrupt"));
    }
}
