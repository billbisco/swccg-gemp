package com.gempukku.swccgo.cards.set601.dark;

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

/** Something Special Planned For Them */
public class Card_601_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("interrupt", "5_33"); // Artoo, Come Back At Once!
                    put("interrupt2", "5_33"); // Artoo, Come Back At Once!
                    put("pick", "5_25"); // Hero Of A Thousand Devices
                }},
                new HashMap<>() {{
                    put("card", "601_26"); // Something Special Planned For Them
                    put("starship", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void SomethingSpecialPlannedForThemStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Something Special Planned For Them", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        scn.LSPlayCard(scn.GetLSCard(interrupt));
        for (int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.ActionAvailable(VirtualTableScenario.DS, scn.GetDSCard("card"), "Grab")) && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    private VirtualTableScenario GetGrabbed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("interrupt"), scn.GetLSCard("interrupt2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("pick"));
        PlayOpponentsInterrupt(scn, "interrupt");
        scn.DSUseCardAction(scn.GetDSCard("card"), "Grab");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("pick"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetLSCard("interrupt")));
        return scn;
    }

    @Test
    public void SomethingSpecialPlannedForThemStacksOpponentsInterruptAndEachNewOneOfSameName() {
        var scn = GetGrabbed();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("interrupt2"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetLSCard("interrupt2")));
    }

    @Test
    public void SomethingSpecialPlannedForThemMayBePlacedInLostPileToRetrieveStarship() {
        var scn = GetGrabbed();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("starship"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Place in Lost Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("starship"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("starship"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("interrupt"));
    }
}
