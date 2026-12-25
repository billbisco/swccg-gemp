package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ghhhk */
public class Card_2_132_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("nightfall", "1_56"); // Nightfall
                    put("tatooine", "1_127"); // Tatooine
                    put("sense", "1_109"); // Sense
                }},
                new HashMap<>() {{
                    put("card", "2_132"); // Ghhhk
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GhhhkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ghhhk", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEJARIK);
        }});
    }

    /** A Stormtrooper alone loses a battle against Luke and Obi-Wan; he is forfeited if told so. */
    private VirtualTableScenario GetLostBattle(boolean forfeit) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        if (forfeit) {
            scn.DSChooseCard(scn.GetDSCard("trooper"));
            for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses") && !IsOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    private boolean IsOffered(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("esponses") && scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }
    @Test
    public void GhhhkMayNotCancelBattleDamageWhileYouHaveCardThatCanBeForfeited() {
        var scn = GetLostBattle(false);
        assertTrue(scn.GetUnpaidDSBattleDamage() > 0);
        assertFalse(IsOffered(scn));
    }
    @Test
    public void GhhhkCancelsNightfall() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.AttachCardsTo(scn.GetLSCard("tatooine"), scn.GetLSCard("nightfall"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("card"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetLSCard("nightfall"))) scn.DSChooseCard(scn.GetLSCard("nightfall"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("nightfall"), scn.GetDSCard("card"));
    }

    @Test
    public void GhhhkCancelsAllRemainingBattleDamageWhenNoCardsLeftToForfeitAndIsImmuneToSense() {
        var scn = GetLostBattle(true);
        assertTrue(scn.GetUnpaidDSBattleDamage() > 0);
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(reserve, scn.GetDSReserveDeckCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("trooper"));
    }
}
