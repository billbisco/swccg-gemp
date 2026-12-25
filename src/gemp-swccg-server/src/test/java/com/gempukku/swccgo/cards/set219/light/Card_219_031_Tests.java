package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("temple", "219_31"); // Coruscant: Jedi Temple
                    put("council", "12_76"); // Coruscant: Jedi Council Chamber
                    put("anakin", "216_21"); // Anakin Skywalker, Jedi Knight, [Episode I]
                    put("ben", "15_9"); // Old Ben Kenobi, a Jedi without [Episode I]
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("fett", "15_157"); // Boba Fett
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                    put("presence", "1_227"); // Presence Of The Force
                    put("bunker", "8_160"); // Endor: Bunker, no battleground
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantJediTempleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("temple").getBlueprint();
        assertEquals("Coruscant: Jedi Temple", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("temple"));
        return scn;
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), null, card, location, false, null, false, 0, null, false);
    }

    @Test
    public void CoruscantJediTempleMakesOnlyOpponentsCharactersDeployForTwoMoreOnlyWhileJediHere() {
        var scn = GetPreparedScenario();
        var temple = scn.GetLSCard("temple");
        var market = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("fett"));
        scn.MoveCardsToLSHand(scn.GetLSCard("wedge"));
        scn.MoveCardsToLocation(market, scn.GetLSCard("ben"));
        assertEquals(5, DeployCost(scn, scn.GetDSCard("fett"), temple), scn.epsilon);
        scn.MoveCardsToLocation(temple, scn.GetLSCard("ben"));
        assertEquals(7, DeployCost(scn, scn.GetDSCard("fett"), temple), scn.epsilon);
        assertEquals(5, DeployCost(scn, scn.GetDSCard("fett"), market), scn.epsilon);
        assertEquals(3, DeployCost(scn, scn.GetLSCard("wedge"), temple), scn.epsilon);
    }

    /** The player's Force drain at the Jedi Council Chamber; returns whether the opponent had to lose Force. */
    private boolean ForceDrainAtCouncilChamberSucceeds(boolean dark, boolean jediAtTemple) {
        var scn = GetPreparedScenario();
        var council = scn.GetLSCard("council");
        scn.MoveLocationToTable(council);
        // Adds the dark icon that Light Side needs for a Force drain there
        scn.AttachCardsTo(council, scn.GetDSCard("presence"));
        scn.MoveCardsToLocation(council, dark ? scn.GetDSCard("vader") : scn.GetLSCard("anakin"));
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard(jediAtTemple ? "ben" : "wedge"));
        if (dark) {
            scn.SkipToDSTurn(Phase.CONTROL);
            assertTrue(scn.DSForceDrainAvailable(council));
            scn.DSForceDrainAt(council);
            scn.PassAllResponses();
            return scn.AwaitingLSForceLossPayment();
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(council));
        scn.LSForceDrainAt(council);
        scn.PassAllResponses();
        return scn.AwaitingDSForceLossPayment();
    }

    @Test
    public void CoruscantJediTempleCancelsOpponentsForceDrainAtJediCouncilChamberOnlyWhileJediHere() {
        assertFalse(ForceDrainAtCouncilChamberSucceeds(true, true));
        assertTrue(ForceDrainAtCouncilChamberSucceeds(true, false));
    }

    @Test
    public void CoruscantJediTempleCancelsYourForceDrainAtJediCouncilChamberOnlyWhileJediHere() {
        assertFalse(ForceDrainAtCouncilChamberSucceeds(false, true));
        assertTrue(ForceDrainAtCouncilChamberSucceeds(false, false));
    }

    @Test
    public void CoruscantJediTempleDoesNotCancelForceDrainElsewhere() {
        var scn = GetPreparedScenario();
        var walkway = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(walkway);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    /** Answers the choices for a move by location text; only an [Episode I] Jedi and battleground sites may be chosen. */
    private void ChooseMove(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl jedi, PhysicalCardImpl to) {
        for (var choice : new PhysicalCardImpl[] {from, to, jedi}) {
            assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("ben"), scn.GetLSCard("wedge"), scn.GetDSCard("bunker")));
            scn.LSChooseCard(choice);
        }
    }

    @Test
    public void CoruscantJediTempleMovesEpisodeOneJediToAndFromBattlegroundSite() {
        var scn = GetPreparedScenario();
        //test1: only an [Episode I] Jedi, only to a battleground site
        //test2: and back in your next move phase
        var temple = scn.GetLSCard("temple");
        var market = scn.GetDSStartingLocation();
        var bunker = scn.GetDSCard("bunker");
        var anakin = scn.GetLSCard("anakin");
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(temple, anakin, scn.GetLSCard("ben"), scn.GetLSCard("wedge"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(temple, "Move from other site to here"));
        scn.LSUseCardAction(temple, "Move from here to other site");
        ChooseMove(scn, temple, anakin, market); //test1
        scn.PassAllResponses();
        assertAtLocation(market, anakin);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(temple, "Move from other site to here"); //test2
        ChooseMove(scn, market, anakin, temple);
        scn.PassAllResponses();
        assertAtLocation(temple, anakin);
    }

    @Test
    public void CoruscantJediTempleDoesNotMoveJediWithoutEpisodeOneIcon() {
        var scn = GetPreparedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("temple"), scn.GetLSCard("ben"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("temple")));
    }
}
