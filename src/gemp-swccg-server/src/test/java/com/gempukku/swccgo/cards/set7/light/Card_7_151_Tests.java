package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Air-2 Racing Swoop */
public class Card_7_151_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_151"); // Air-2 Racing Swoop
                    put("luke", "1_19"); // Luke Skywalker
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("camp", "1_131"); // Tatooine: Jawa Camp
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
    public void Air2RacingSwoopStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Air-2 Racing Swoop", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SWOOP);
        }});
        assertEquals(1, card.getPassengerCapacity());
    }

    @Test
    public void Air2RacingSwoopLandspeedEqualsDriversAbility() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(4, scn.GetLandspeed(scn.GetLSCard("card")));
    }

    /** Vader moves from Marketplace, where the swoop is with or without its driver Luke, to the next site. */
    private VirtualTableScenario GetVaderMoved(boolean driven) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("card"));
        if (driven) scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSCard("vader"), scn.GetLSCard("camp"));
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses") && !IsFollowOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean IsFollowOffered(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Follow");
    }
    @Test
    public void Air2RacingSwoopMayFollowOpponentsCharacterThatJustMovedFromSameSite() {
        var scn = GetVaderMoved(true);
        assertAtLocation(scn.GetLSCard("camp"), scn.GetDSCard("vader"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Follow");
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("camp"), scn.GetLSCard("card"));
    }
    @Test
    public void Air2RacingSwoopMayNotFollowWithoutDriver() {
        var scn = GetVaderMoved(false);
        assertFalse(IsFollowOffered(scn));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
    }
}
