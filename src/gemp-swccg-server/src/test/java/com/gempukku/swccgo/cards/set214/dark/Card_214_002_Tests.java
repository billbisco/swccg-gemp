package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Bestoon Legacy */
public class Card_214_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("assassin", "10_41"); // Guri
                    put("storm", "1_194"); // Stormtrooper
                    put("pilot", "12_111"); // Neimoidian Pilot
                    put("card", "214_2"); // Bestoon Legacy
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BestoonLegacyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Bestoon Legacy", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_14);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.WTK_85A_INTERSTELLAR_TRANSPORT);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.BESTOON_LEGACY);
        }});
    }
    private VirtualTableScenario PeekAt(String top) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("pilot"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard(top));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void BestoonLegacyMayPlacePeekedAtCardOnUsedPileOncePerControlPhase() {
        var scn = PeekAt("storm");
        scn.DSExpectDecision("Used Pile?");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("storm"), scn.GetTopOfDSUsedPile());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
    @Test
    public void BestoonLegacyMayLeavePeekedAtCardOnReserveDeck() {
        var scn = PeekAt("storm");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("storm"), scn.GetTopOfDSReserveDeck());
    }
    @Test
    public void BestoonLegacyMayTakeAssassinIntoHand() {
        var scn = PeekAt("assassin");
        scn.DSExpectDecision("into hand?");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("assassin"));
    }

    @Test
    public void BestoonLegacyHasRoomForTwoPilotsAndThreePassengers() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPassengerCapacity(scn.GetDSCard("card")));
    }
}
