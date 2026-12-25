package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** I've Been Searching For You For Some Time */
public class Card_213_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "213_20"); // I've Been Searching For You For Some Time
                    put("vader", "1_168"); // Darth Vader
                    put("brother", "213_6"); // Fifth Brother
                    put("sister", "213_11"); // Ninth Sister
                    put("trooper", "1_194"); // Stormtrooper
                    put("hatred", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IveBeenSearchingForYouForSomeTimeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("I've Been Searching For You For Some Time", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IveBeenSearchingForYouForSomeTimeLostLosesVaderFromHandToTakeUpToTwoInquisitors() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("brother"), scn.GetDSCard("sister"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("card"), "Take inquisitors");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("brother"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("sister"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("brother"));
        assertInHand(scn.GetDSCard("sister"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader"));
    }

    @Test
    public void IveBeenSearchingForYouForSomeTimeLostNeedsVaderOrInquisitorInHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void IveBeenSearchingForYouForSomeTimeUsedPlacesHatredCardsOnCharacterAboutToBeLostInUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("luke"), scn.GetDSCard("hatred"));
        scn.GetDSCard("hatred").setHatredCard(true);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Place hatred cards in Used Pile")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"), "Place hatred cards in Used Pile");
        for (int i = 0; i < 20 && scn.GetDSCard("hatred").getZone() == Zone.STACKED_FACE_DOWN; i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.GetDSCard("hatred").getZone() == Zone.USED_PILE || scn.GetDSCard("hatred").getZone() == Zone.TOP_OF_USED_PILE);
    }
}
