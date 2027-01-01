package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Vader's Personal Shuttle */
public class Card_7_309_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("chewie", "2_3"); // Chewbacca
                    put("wioslea", "1_33"); // Wioslea
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "7_309"); // Vader's Personal Shuttle
                    put("vader", "1_168"); // Darth Vader
                    put("tie", "1_304"); // TIE Fighter
                    put("roll", "1_270"); // Tallon Roll
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void VadersPersonalShuttleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Vader's Personal Shuttle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, card.getPilotCapacity());
        assertEquals(4, card.getPassengerCapacity());
    }

    @Test
    public void VadersPersonalShuttlePermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
    }

    @Test
    public void VadersPersonalShuttleMovesForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("card"), scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario GetBattle(boolean vader, String copilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("falcon"));
        if (vader) scn.BoardAsPassenger(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard(copilot));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void VadersPersonalShuttleMakesOpponentNeedAbilityMoreThanFiveForBattleDestinyWhileVaderAboard() {
        assertEquals(0, GetBattle(true, "wioslea").GetLSBattleDestinyCount());
        assertEquals(1, GetBattle(true, "chewie").GetLSBattleDestinyCount());
    }

    @Test
    public void VadersPersonalShuttleDoesNotLimitBattleDestinyWithoutVaderAboard() {
        assertEquals(1, GetBattle(false, "wioslea").GetLSBattleDestinyCount());
    }

    @Test
    public void VadersPersonalShuttleMayNotTallonRoll() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("roll")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("roll")));
    }
}
