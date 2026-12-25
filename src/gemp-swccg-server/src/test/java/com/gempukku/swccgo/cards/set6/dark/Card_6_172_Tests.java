package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertTrue;

/** Jabba's Sail Barge */
public class Card_6_172_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "6_172"); // Jabba's Sail Barge
                    put("deck", "6_167"); // Jabba's Sail Barge: Passenger Deck
                    put("nizuc", "6_116"); // Nizuc Bek
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JabbasSailBargeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jabba's Sail Barge", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(7, card.getPassengerCapacity());
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.JABBAS_PALACE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BARGE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.JABBAS_SAIL_BARGE);
        }});
    }
    /** Dark Side deploys the barge, which can only go to Marketplace. */
    private VirtualTableScenario GetDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("deck"));
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void JabbasSailBargeDeploysOnlyOnTatooineAndMayDeployPassengerDeckAtOnce() {
        var scn = GetDeployed();
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy Passenger Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("deck"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("deck"));
    }

    @Test
    public void JabbasSailBargePassengerDeckMayBeDeclined() {
        var scn = GetDeployed();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("deck"));
    }

    @Test
    public void JabbasSailBargeHoldsOneDriverAndSevenPassengers() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("nizuc"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("nizuc")));
        assertEquals(7, scn.GetPassengerCapacity(scn.GetDSCard("card")));
    }

    @Test
    public void JabbasSailBargeMakesOwnAliensDeployOneLessAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("nizuc"), scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("nizuc"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetDSCard("card")));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.DSChoose("Passenger");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("nizuc")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
}
