package com.gempukku.swccgo.cards.set217.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

/** Rise Of The Sith */
public class Card_217_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("card", "217_21"); // Rise Of The Sith
                    put("revenge", "217_20"); // Revenge Of The Sith
                    put("landing", "11_92"); // Tatooine: Desert Landing Site
                    put("e1", "11_68"); // A Million Voices Crying Out
                    put("e2", "11_69"); // Fanfare
                    put("e3", "11_70"); // His Name Is Anakin
                    put("e4", "11_72"); // I'm Sorry
                    put("kessel", "1_288"); // Kessel
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RiseOfTheSithStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Rise Of The Sith", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_17);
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
        else if (scn.GetCurrentDecision().getText().contains("Choose an apprentice"))
            scn.DSChoose("Maul");
        else
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test

    public void RiseOfTheSithStartingDeploysRevengeOfTheSithAndUpToThreeEffectsAndReturnsToHand() {

        var scn = GetScenario();
        StartGameChoosing(scn, scn.DS, scn.GetDSCard("card"), scn.GetDSCard("e1"), scn.GetDSCard("e2"), scn.GetDSCard("e3"));
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("landing"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("revenge"), scn.GetDSCard("e1"), scn.GetDSCard("e2"), scn.GetDSCard("e3"));
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetDSCard("e4").getZone());
        assertInHand(scn.GetDSCard("card"));
    }

    @Test
    public void RiseOfTheSithLostRaisesYourConvertedLocationToTop() {
        var scn = GetScenario();
        StartGameChoosing(scn, scn.DS);
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("kessel"));
        scn.DSPass();
        scn.LSPass();
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(scn.GetDSCard("card"), "Raise a converted location");
        scn.DSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("kessel"));
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetLSCard("kessel"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }
}
