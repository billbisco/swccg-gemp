package com.gempukku.swccgo.cards.set1.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dead Jawa */
public class Card_1_242_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jawa", "1_12"); // Jawa
                    put("jawa2", "1_12"); // Jawa
                    put("jawa3", "1_12"); // Jawa
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "1_242"); // Dead Jawa
                    put("soldier", "1_194"); // Stormtrooper
                    put("soldier2", "1_194"); // Stormtrooper
                    put("soldier3", "1_194"); // Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeadJawaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dead Jawa", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Two Jawas, a Rebel Trooper and two Stormtroopers are at Marketplace; one Jawa, one Stormtrooper and Motti are at Chasm Walkway. */
    private VirtualTableScenario GetJawasTargeted(int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("jawa"), scn.GetLSCard("jawa2"), scn.GetLSCard("trooper"), scn.GetDSCard("soldier"), scn.GetDSCard("soldier2"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jawa3"), scn.GetDSCard("soldier3"), scn.GetDSCard("motti"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(site));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(site);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("jawa"), scn.GetLSCard("jawa2")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooper")));
        scn.DSChooseCards(scn.GetLSCard("jawa"), scn.GetLSCard("jawa2"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DeadJawaMakesTargetedJawasLostWhereTwoStormtroopersArePresentWhenDestinyExceedsTheirNumber() {
        var scn = GetJawasTargeted(3);
        scn.DSChooseCard(scn.GetLSCard("jawa"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("jawa"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("jawa2"), scn.GetDSCard("card"));
    }

    @Test
    public void DeadJawaMakesNoJawaLostWhenDestinyEqualsNumberTargeted() {
        var scn = GetJawasTargeted(2);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"), scn.GetLSCard("jawa2"));
    }

    @Test
    public void DeadJawaMayTargetFewerJawasThanArePresent() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        scn.StartGame();
        scn.MoveCardsToLocation(site, jawa, jawa2, scn.GetDSCard("soldier"), scn.GetDSCard("soldier2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(2);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(site);
        scn.DSChooseCards(jawa);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, jawa);
        assertAtLocation(site, jawa2);
    }

    @Test
    public void DeadJawaMakesNoJawaLostWhenDestinyDrawFails() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var jawa = scn.GetLSCard("jawa");
        scn.StartGame();
        scn.MoveCardsToLocation(site, jawa, scn.GetDSCard("soldier"), scn.GetDSCard("soldier2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        while (scn.GetDSReserveDeckCount() > 0) {
            scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSReserveDeck());
        }
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(site);
        scn.DSChooseCards(jawa);
        scn.PassAllResponses();
        assertAtLocation(site, jawa);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void DeadJawaRequiresTwoStormtroopersWhereTheJawasAre() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("jawa"), scn.GetDSCard("soldier"), scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("soldier2"), scn.GetDSCard("soldier3"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
