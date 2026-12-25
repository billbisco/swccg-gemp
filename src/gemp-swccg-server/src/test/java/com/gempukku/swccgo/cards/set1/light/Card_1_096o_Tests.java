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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Move Along... */
public class Card_1_096o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_96o");
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("officer", "1_166"); // Yularen
                    put("camp", "1_292"); // Jawa Camp
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void MoveAlongPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Move Along...", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetPlayed(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetDSCard("officer"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void MoveAlongPrintedMakesThatNumberOfOpponentsCharactersOfAbilityOneMoveAwayOrBeLost() {
        var scn = GetPlayed(1);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("trooper"), scn.GetDSCard("trooper2")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("officer")));
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        scn.DSExpectDecision("move away?");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trooper"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper2"), scn.GetDSCard("officer"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void MoveAlongPrintedLetsOpponentMoveCharacterAwayForFree() {
        var scn = GetPlayed(1);
        int force = scn.GetDSForcePileCount();
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("camp"), scn.GetDSCard("trooper"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void MoveAlongPrintedDoesNothingIfDestinyIsZero() {
        var scn = GetPlayed(0);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"), scn.GetDSCard("officer"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void MoveAlongPrintedRequiresYourJediPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
