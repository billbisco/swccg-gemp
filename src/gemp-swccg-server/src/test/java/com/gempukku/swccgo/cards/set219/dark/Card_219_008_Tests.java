package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertNotEquals;

/** Grievous' Gambit */
public class Card_219_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "219_8"); // Grievous' Gambit
                    put("objective", "211_26"); // A Stunning Move
                    put("republica", "211_17"); // Coruscant: 500 Republica
                    put("platform", "211_18"); // Coruscant: Private Platform (Docking Bay)
                    put("prisoner", "211_11"); // Insidious Prisoner
                    put("e1", "11_68"); // A Million Voices Crying Out
                    put("e2", "11_69"); // Fanfare
                    put("e3", "11_70"); // His Name Is Anakin
                    put("e4", "11_72"); // I'm Sorry
                    put("coruscant", "12_165"); // Coruscant
                    put("classic", "7_275"); // Coruscant
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DoNothingSetup,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GrievousGambitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Grievous' Gambit", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_19);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Starts the game; the player makes each starting choice in the given order and both decline everything else. */
    private void StartGameChoosing(VirtualTableScenario scn, String player, PhysicalCardImpl... choices) {
        scn.StartGame();
        for (var card : choices) {
            while (!(scn.GetDecidingPlayer().equals(player) && scn.HasCardChoiceAvailable(player, card)))
                PassOrChoose(scn);
            scn.ChooseCardBPFromSelection(player, card);
        }
        while (!scn.GetCurrentDecision().getText().contains("Activate"))
            PassOrChoose(scn);
    }

    private void PassOrChoose(VirtualTableScenario scn) {
        if (scn.GetCurrentDecision().getText().contains("On which side"))
            scn.DSChoose("Left");
        else
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test

    public void GrievousGambitStartingDeploysThreeEffectsAndReturnsToHandWithAStunningMoveOnTable() {

        var scn = GetScenario();
        StartGameChoosing(scn, scn.DS, scn.GetDSCard("card"), scn.GetDSCard("e1"), scn.GetDSCard("e2"), scn.GetDSCard("e3"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("e1"), scn.GetDSCard("e2"), scn.GetDSCard("e3"));
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("e4").getZone());
        assertInHand(scn.GetDSCard("card"));
    }

    @Test
    public void GrievousGambitLostDeploysEpisodeICoruscantFromReserveDeck() {
        var scn = GetScenario();
        StartGameChoosing(scn, scn.DS);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("classic"), scn.GetDSCard("coruscant"));
        scn.DSPlayCard(scn.GetDSCard("card"), "Deploy [Episode I] Coruscant");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("coruscant"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("coruscant"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }
}
