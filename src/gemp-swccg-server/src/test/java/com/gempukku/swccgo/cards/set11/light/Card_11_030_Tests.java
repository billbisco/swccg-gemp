package com.gempukku.swccgo.cards.set11.light;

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
import static org.junit.Assert.assertTrue;

/** A Step Backward */
public class Card_11_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_30"); // A Step Backward
                    put("racer", "11_47"); // Anakin's Podracer
                    put("han", "1_11"); // Han Solo
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("blaster", "1_155"); // Jedi Lightsaber
                }},
                new HashMap<>() {{
                    put("arena", "11_94"); // Tatooine: Podrace Arena
                    put("darkRacer", "11_98"); // Teemto Pagalies' Podracer
                    put("boonta", "11_79"); // Boonta Eve Podrace
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AStepBackwardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A Step Backward", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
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

    /** A race is under way. Your Podracer has two race destinies, the opponent's has one. */
    private VirtualTableScenario GetRaceScenario(boolean raceStarted) {
        var scn = GetScenario();
        var arena = scn.GetDSCard("arena");
        var boonta = scn.GetDSCard("boonta");
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(arena, scn.GetLSCard("racer"), scn.GetDSCard("darkRacer"));
        scn.AttachCardsTo(arena, boonta);
        for (int i = 1; i <= 2; ++i) {
            scn.StackCardsOn(scn.GetLSCard("racer"), scn.GetLSFiller(i));
            scn.GetLSFiller(i).setRaceDestinyForPlayer(scn.LS);
        }
        scn.StackCardsOn(scn.GetDSCard("darkRacer"), scn.GetDSFiller(1));
        scn.GetDSFiller(1).setRaceDestinyForPlayer(scn.DS);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        if (raceStarted) {
            scn.DSUseCardAction(boonta);
            scn.PassAllResponses();
        }
        scn.DSPass();
        return scn;
    }

    @Test
    public void AStepBackwardPlacesOnlyTheTopRaceDestinyOfEveryPodracerInItsOwnersUsedPile() {
        var scn = GetRaceScenario(true);
        scn.LSPlayCard(scn.GetLSCard("card"), "Place top race destinies in Used Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSFiller(2));
        scn.PassAllResponses();

        assertInZone(Zone.USED_PILE, scn.GetLSFiller(2), scn.GetDSFiller(1));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSFiller(2)));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSFiller(1)));
        assertTrue(scn.IsStackedOn(scn.GetLSCard("racer"), scn.GetLSFiller(1)));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void AStepBackwardMayNotTargetRaceDestiniesWhenThereIsNoPodrace() {
        var scn = GetRaceScenario(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Place top race destinies in Used Pile"));
    }

    /** A Step Backward is in hand with this many other cards. */
    private VirtualTableScenario GetHandScenario(int otherCards) {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSHand().toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSFillerRange(otherCards));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("obi"));
        scn.LSPass();
        scn.DSPass();
        return scn;
    }

    @Test
    public void AStepBackwardLosesThreeCardsFromHandToTakeAnyCharacterFromYourLostPile() {
        var scn = GetHandScenario(4);
        scn.LSPlayCard(scn.GetLSCard("card"), "Take character into hand from Lost Pile");
        scn.PassAllResponses();
        assertEquals(2 + 3, scn.GetLSLostPileCount()); // the cost: 3 of the 4 other cards
        assertTrue(LSMayChoose(scn, scn.GetLSCard("han")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("blaster")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("obi")));
        assertFalse(LSMayChoose(scn, scn.GetDSCard("vader")));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();

        assertInHand(scn.GetLSCard("han"));
        assertEquals(4 - 3 + 1, scn.GetLSHandCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("blaster"), scn.GetLSCard("card"));
    }

    @Test
    public void AStepBackwardNeedsThreeOtherCardsInHandToSearchLostPile() {
        var two = GetHandScenario(2);
        assertFalse(two.LSCardPlayAvailable(two.GetLSCard("card")));
        var three = GetHandScenario(3);
        assertTrue(three.LSCardPlayAvailable(three.GetLSCard("card")));
    }
}
