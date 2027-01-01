package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Come Here You Big Coward (V) */
public class Card_225_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "1_123"); // Death Star: Detention Block Control Room
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("field", "4_81"); // Asteroid Field
                    put("kessel", "1_126"); // Kessel
                    put("sanctuary", "4_17"); // Asteroid Sanctuary
                    put("lost", "1_17"); // Leia Organa
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "225_3"); // Come Here You Big Coward
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ComeHereYouBigCowardVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Come Here You Big Coward", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ComeHereYouBigCowardVMakesSectorsNotBattlegrounds() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("field"));
        assertTrue(scn.game().getModifiersQuerying().isBattleground(scn.gameState(), scn.GetLSCard("field"), null));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        assertFalse(scn.game().getModifiersQuerying().isBattleground(scn.gameState(), scn.GetLSCard("field"), null));
        assertTrue(scn.game().getModifiersQuerying().isBattleground(scn.gameState(), scn.GetLSCard("kessel"), null));
    }

    /** Light Side drains at a location that is no battleground; Dark Side occupies one battleground, Light Side none or two. */
    private VirtualTableScenario GetDrain(boolean opponentOccupiesTwo) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("control"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("control"), scn.GetLSCard("trooper"));
        if (opponentOccupiesTwo) {
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("control"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ComeHereYouBigCowardVCancelsForceDrainAtNonBattleground() {
        var scn = GetDrain(false);
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void ComeHereYouBigCowardVDoesNotCancelForceDrainWhenOpponentOccupiesTwoBattlegrounds() {
        var scn = GetDrain(true);
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void ComeHereYouBigCowardVCancelsOpponentsForceRetrieval() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExecuteAdHocEffect(scn.GetLSCard("luke"), new RetrieveForceEffect(new TopLevelGameTextAction(scn.GetLSCard("luke"), scn.LS, scn.GetLSCard("luke").getCardId()), scn.LS, 1));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("lost"));
    }

    @Test
    public void ComeHereYouBigCowardVCancelsAsteroidSanctuaryOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(scn.GetLSCard("field"));
        scn.AttachCardsTo(scn.GetLSCard("field"), scn.GetLSCard("sanctuary"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("sanctuary"));
    }
}
