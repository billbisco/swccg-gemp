package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Ensign Eli Vanto */
public class Card_219_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "219_5"); // Ensign Eli Vanto
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("black3", "1_300"); // Black 3
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("art", "219_24"); // Understand Art, Understand A Species
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EnsignEliVantoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ensign Eli Vanto", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getPolitics(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EnsignEliVantoAddsTwoToPowerOfCapitalStarshipsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("isd"), scn.GetDSCard("card"));
        assertEquals(8 + 2, scn.GetPower(scn.GetDSCard("isd")));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("black3")));
    }

    @Test
    public void EnsignEliVantoAddsOneToPowerAndHyperspeedOfYourStarshipsHereWhileWithThrawn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"), scn.GetDSCard("black3"));
        scn.BoardAsPassenger(scn.GetDSCard("isd"), scn.GetDSCard("card"), scn.GetDSCard("thrawn"));
        assertEquals(8 + 1, scn.GetPower(scn.GetDSCard("isd")));
        assertEquals(3 + 1, scn.GetHyperspeed(scn.GetDSCard("isd")));
        scn.BoardAsPassenger(scn.GetDSCard("isd"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("thrawn"));
        assertEquals(8, scn.GetPower(scn.GetDSCard("isd")));
        assertEquals(3, scn.GetHyperspeed(scn.GetDSCard("isd")));
    }

    @Test
    public void EnsignEliVantoTakesCardWithArtworkInGameTextIntoHandForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"));
        scn.BoardAsPassenger(scn.GetDSCard("isd"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("art"), scn.GetDSCard("vader"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("art"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("art"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
