package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Understand Art, Understand A Species (219_24): older texts.  */
public class Card_219_024_TextStates_Tests extends ModernTextStateTestBase {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return cards("objective", "219_1"); // A Great Tactician Creates Plans / The Result Is Often Resentment
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario start() {
        var scn = new VirtualTableScenario(cards("trooper", "1_28", "trooper2", "1_28", "away", "1_28", "luke", "1_19", "chewie", "2_3", "wookiee", "7_50"),
                cards("art", "219_24o", "art2", "219_24o", "thrawn", "10_40", "collection", "219_20", "bossk", "10_53", "st", "1_194"),
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, "anything_goes");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("art"), scn.GetDSCard("art2"));
        return scn;
    }

    @Test
    public void UnderstandArtUnderstandASpeciesPrintedText() {
        var art = start().GetDSCard("art");
        assertTextState(art, "219_24", "Printed", LocalDate.of(2022, 8, 10));
        assertGameText("USED: Target a character in battle. Target and opponent's cards that share any characteristic(s) with it are power and forfeit -1. LOST: Once per game, if your [Set 19] objective just 'studied' a character, add one battle destiny (two if a character of same species is in battle).", art);
        assertEquals(CardSubtype.USED_OR_LOST, art.getBlueprint().getCardSubtype());
    }

    @Test
    public void UnderstandArtUnderstandASpeciesPrintedReducesTargetAndOpponentsCardsSharingACharacteristic() {
        var scn = start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetLSCard("trooper2"), scn.GetLSCard("luke"), scn.GetDSCard("st"), scn.GetDSCard("thrawn"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("away"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(scn.GetDSCard("art"), "Reduce");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("trooper"), scn.GetLSCard("luke"), scn.GetDSCard("st")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("away")));
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        for (String trooper : List.of("trooper", "trooper2", "away")) {
            assertEquals(1 - 1, scn.GetPower(scn.GetLSCard(trooper)));
            assertEquals(2 - 1, scn.GetForfeit(scn.GetLSCard(trooper)));
        }
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("st"))); // a trooper, but not opponent's
        assertInZone(Zone.USED_PILE, scn.GetDSCard("art"));
    }

    private int battleDestiniesAdded(String artwork) {
        var scn = start();
        var objective = scn.GetDSCard("objective");
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        objective.setFlipped(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("collection"));
        scn.StackCardsOn(scn.GetDSCard("collection"), scn.GetLSCard(artwork));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("thrawn"), scn.GetLSCard("chewie"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSInitiateBattle(site);
        useWhenOffered(scn, DS, objective, "Study");
        for (int i = 0; i < 20 && !offered(scn, DS, scn.GetDSCard("art"), "battle destin"); i++) {
            if (mayChoose(scn, DS, scn.GetLSCard(artwork))) scn.DSChooseCard(scn.GetLSCard(artwork));
            else step(scn);
        }
        int before = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(scn.GetDSCard("art"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("art"));
        return scn.GetDSBattleDestinyCount() - before;
    }

    @Test
    public void UnderstandArtUnderstandASpeciesPrintedAddsBattleDestinyWhenACharacterWasStudied() {
        assertEquals(1, battleDestiniesAdded("luke"));
        assertEquals(2, battleDestiniesAdded("wookiee"));
    }
}
