package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_094_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("momaw", "1_20");
                    put("luke", "1_19");
                    put("bay", "1_124");
                    put("landed", "1_147");
                    put("xwing", "1_146");
                    put("bike", "8_83");
                    put("pilotedBike", "8_83");
                    put("escape", "1_88");
                    put("pivot", "7_98");
                    put("commission", "2_54");
                    put("cannons", "1_158");
                }},
                new HashMap<>() {{
                    put("unsalvageable", "13_94");
                    put("devastator", "1_302");
                    put("bay", "1_291");
                    put("ownBike", "8_169");
                    put("tatooine", "1_289");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void UnsalvageableStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("unsalvageable").getBlueprint();

        assertEquals("Unsalvageable", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String TARGET = "Target unpiloted";

    /** An unpiloted Falcon with a passenger at the Dantooine system. */
    private VirtualTableScenario unpilotedFalcon() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        scn.MoveCardsToDSHand(scn.GetDSCard("unsalvageable"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), falcon, scn.GetLSCard("xwing"));
        scn.BoardAsPassenger(falcon, scn.GetLSCard("momaw"));
        return scn;
    }

    @Test
    public void UnsalvageableMakesOpponentsUnpilotedStarshipAtSystemLostWithCardsAboard() {
        var scn = unpilotedFalcon();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("unsalvageable"), TARGET);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("falcon")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("xwing")));
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.ChooseCardBPFromSelection(scn.LS, scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("momaw"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("falcon"));
    }

    @Test
    public void UnsalvageableTargetsOpponentsUnpilotedVehiclesButNotLandedStarshipsOrPilotedVehicles() {
        var scn = GetScenario();
        var bay = scn.GetDSCard("bay");
        scn.MoveCardsToDSHand(scn.GetDSCard("unsalvageable"));
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("landed"), scn.GetLSCard("bike"), scn.GetLSCard("pilotedBike"), scn.GetDSCard("ownBike"));
        scn.BoardAsPilot(scn.GetLSCard("pilotedBike"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("unsalvageable"), TARGET);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("bike")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("landed"), scn.GetLSCard("pilotedBike"), scn.GetDSCard("ownBike")));
        scn.DSChooseCard(scn.GetLSCard("bike"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("bike"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("unsalvageable"));
    }

    @Test
    public void UnsalvageableMayNotTargetDuringOpponentsTurn() {
        var scn = unpilotedFalcon();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("unsalvageable")));
    }

    @Test
    public void UnsalvageableCancelsHyperEscape() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        var escape = scn.GetLSCard("escape");
        scn.MoveCardsToDSHand(scn.GetDSCard("unsalvageable"));
        scn.MoveCardsToLSHand(escape);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("devastator"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.LSPlayCard(escape);
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("unsalvageable"), "Cancel");
        assertInZone(Zone.TOP_OF_LOST_PILE, escape);
        assertAtLocation(system, scn.GetLSCard("xwing"));
    }

    @Test
    public void UnsalvageableCancelsOutOfCommission() {
        var scn = GetScenario();
        var commission = scn.GetLSCard("commission");
        var lost = scn.GetDSFiller(1);
        scn.MoveCardsToDSHand(scn.GetDSCard("unsalvageable"));
        scn.MoveCardsToLSHand(commission);
        scn.StartGame();
        scn.MoveCardsToTopOfDSLostPile(lost);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(commission);
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("unsalvageable"), "Cancel");
        assertInZone(Zone.TOP_OF_LOST_PILE, commission, lost);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("unsalvageable"));
    }

    @Test
    public void UnsalvageableCancelsPowerPivot() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        var pivot = scn.GetLSCard("pivot");
        scn.MoveCardsToDSHand(scn.GetDSCard("unsalvageable"));
        scn.MoveCardsToLSHand(pivot);
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("devastator"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("cannons"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassBattleStartResponses();
        scn.LSPlayCard(pivot);
        scn.LSChooseCard(scn.GetDSCard("devastator"));
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("unsalvageable"), "Cancel");
        assertInZone(Zone.TOP_OF_LOST_PILE, pivot);
        assertEquals(8, scn.GetPower(scn.GetDSCard("devastator")));
    }
}
