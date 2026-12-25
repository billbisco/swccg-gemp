package com.gempukku.swccgo.cards.set1.light;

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

/** Gift Of The Mentor */
public class Card_1_082_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_82"); // Gift Of The Mentor
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("yoda", "4_2"); // Yoda
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GiftOfTheMentorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Gift Of The Mentor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Luke, with the given mentor, battles Vader at Marketplace. */
    private VirtualTableScenario GetBattle(String mentor) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (mentor != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(mentor));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }
    @Test
    public void GiftOfTheMentorAddsTwoBattleDestinyWhenLukeInBattleWithObiWan() {
        var scn = GetBattle("obiwan");
        int draws = scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false);
        scn.LSPlayCard(scn.GetLSCard("card"), "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 2, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void GiftOfTheMentorMayNotAddBattleDestinyForLukeWithoutMentor() {
        var scn = GetBattle(null);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Add two battle destiny"));
    }
    @Test
    public void GiftOfTheMentorTakesLightsaberIntoHandFromReserveDeckForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("saber"), scn.GetLSCard("blaster"));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Take lightsaber");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("saber"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("saber"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
