package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Eventually You'll Lose (V) (221_59): older texts.  */
public class Card_221_059_TextStates_Tests extends ModernTextStateTestBase {
    private static final StartingSetup LS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return cards("gone", "210_25");
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario start(String id, boolean gone) {
        var scn = new VirtualTableScenario(cards("lose", id, "hut", "217_47", "jarjar", "15_8", "credits", "221_56", "junkyard", "12_87", "quigon", "11_10", "luke", "1_19", "arena", "11_44"), cards("st", "1_194"),
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                LS_OUTSIDE_DECK, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        if (gone) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("gone"));
            scn.GetLSCard("gone").setObjectiveDeploymentComplete(true);
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("lose"));
        return scn;
    }

    @Test
    public void EventuallyYoullLosePrintedText() {
        var lose = start("221_59o", false).GetLSCard("lose");
        assertTextState(lose, "221_59", "Printed", LocalDate.of(2023, 6, 18));
        assertGameText("USED: If The Hyperdrive Generator's Gone on table, [upload] Skywalker Hut or Jar Jar. LOST: If opponent's card was just stacked on Credits Will Do Fine, for remainder of turn, your Force drains may not be reduced.", lose);
        assertEquals(CardSubtype.USED_OR_LOST, lose.getBlueprint().getCardSubtype());
    }

    @Test
    public void EventuallyYoullLosePrintedTakesSkywalkerHutOrJarJarWithTheHyperdriveGeneratorsGone() {
        var scn = start("221_59o", true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("hut"), scn.GetLSCard("jarjar"), scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("lose"));
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, LS, scn.GetLSCard("hut")));
        assertTrue(mayChoose(scn, LS, scn.GetLSCard("jarjar")));
        assertFalse(mayChoose(scn, LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("jarjar"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("jarjar"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("lose"));

        scn = start("221_59o", false);
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("lose")));
    }

    @Test
    public void EventuallyYoullLosePrintedStopsReductionOfYourForceDrains() {
        // a drain at Watto's Junkyard stacks an opponent's card on Credits Will Do Fine
        for (boolean play : new boolean[]{true, false}) {
            var scn = start("221_59o", false);
            var market = scn.GetDSStartingLocation();
            scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("credits"));
            scn.MoveCardsToLocation(scn.GetLSCard("junkyard"), scn.GetLSCard("quigon"));
            scn.MoveCardsToLocation(market, scn.GetLSCard("luke"));
            int icons = scn.GetIconCount(market, Icon.DARK_FORCE);
            scn.ApplyAdHocModifier(new ForceDrainModifier(market, Filters.sameLocationId(market), -1, LS));
            ready(scn, LS, Phase.CONTROL, 3);
            scn.LSForceDrainAt(scn.GetLSCard("junkyard"));
            for (int i = 0; i < 40 && !scn.AwaitingDSControlPhaseActions(); i++) {
                if (play && offered(scn, LS, scn.GetLSCard("lose"), "Prevent Force drain reduction")) scn.LSPlayCard(scn.GetLSCard("lose"), "Prevent Force drain reduction");
                else if (offered(scn, LS, scn.GetLSCard("credits"), "")) scn.LSUseCardAction(scn.GetLSCard("credits"));
                else step(scn);
            }
            assertEquals(1, scn.GetStackedCards(scn.GetLSCard("credits")).size());
            if (play) assertInZone(Zone.LOST_PILE, scn.GetLSCard("lose"));
            scn.DSPass();
            assertEquals(play ? icons : icons - 1, drain(scn, LS, market));
        }
    }
}
