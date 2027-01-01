package com.gempukku.swccgo.cards.set9.dark;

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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Rise, My Friend */
public class Card_9_140_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "9_24"); // Luke Skywalker, Jedi Knight
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                    put("sense", "1_109"); // Sense
                }},
                new HashMap<>() {{
                    put("card", "9_140"); // Rise, My Friend
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("bay", "9_145"); // Death Star II: Docking Bay
                    put("throne", "9_147"); // Death Star II: Throne Room
                    put("ds2", "9_142"); // Death Star II
                    put("endor", "8_157"); // Endor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RiseMyFriendStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Rise, My Friend", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetEmperorOnDeathStarII(boolean emperor) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("ds2"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        if (emperor) scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("emperor"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }
    @Test
    public void RiseMyFriendTakesVaderAndCardsOnHimIntoHandFromLocationYouControl() {
        var scn = GetEmperorOnDeathStarII(true);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("card"), "Take Vader into hand");
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }
    @Test
    public void RiseMyFriendMayNotTakeVaderFromLocationYouDoNotControl() {
        var scn = GetEmperorOnDeathStarII(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
    @Test
    public void RiseMyFriendMayNotTakeVaderWithoutEmperorOnDeathStarII() {
        var scn = GetEmperorOnDeathStarII(false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
    @Test
    public void RiseMyFriendRelocatesVaderEscortingLukeOrLeiaWithCaptiveToDockingBayDuringYourControlPhase() {
        for (String name : new String[] {"luke", "leia"}) {
            var scn = GetEmperorOnDeathStarII(false);
            var captive = scn.GetLSCard(name);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), captive);
            scn.CaptureCardWith(scn.GetDSCard("vader"), captive);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPlayCard(scn.GetDSCard("card"), "Relocate Vader");
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSCard("bay"), scn.GetDSCard("vader"));
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), captive));
        }
    }
    @Test
    public void RiseMyFriendMayNotRelocateVaderOutsideControlPhaseOrWithAnotherCaptive() {
        var scn = GetEmperorOnDeathStarII(false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn = GetEmperorOnDeathStarII(false);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
    @Test
    public void RiseMyFriendIsImmuneToSense() {
        var scn = GetEmperorOnDeathStarII(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("card"), "Take Vader into hand");
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.LSExpectDecision("Optional responses");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
    }
}
