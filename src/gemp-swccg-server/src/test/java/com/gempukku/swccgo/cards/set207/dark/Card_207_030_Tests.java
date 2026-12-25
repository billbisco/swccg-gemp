package com.gempukku.swccgo.cards.set207.dark;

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
import static org.junit.Assert.assertTrue;

/** Grand Admiral Thrawn (V) (AI) */
public class Card_207_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("mos", "1_133"); // Tatooine: Mos Eisley
                    put("rakes", "15_12"); // Rakes Jevorik
                }},
                new HashMap<>() {{
                    put("card", "207_30"); // Grand Admiral Thrawn
                    put("trooper", "1_194"); // Stormtrooper
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("order", "9_96"); // We're In Attack Position Now
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GrandAdmiralThrawnStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Grand Admiral Thrawn", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_7);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void GrandAdmiralThrawnAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("isd"));
        scn.BoardAsPilot(scn.GetDSCard("isd"), scn.GetDSCard("card"));
        assertEquals(8 + 3, scn.GetPower(scn.GetDSCard("isd")));
    }

    @Test
    public void GrandAdmiralThrawnIsGeneralAndCancelsAdmiralsOrdersAtBattlegroundSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("isd"));
        scn.BoardAsPassenger(scn.GetDSCard("isd"), scn.GetDSCard("card"));
        assertFalse(scn.HasKeyword(scn.GetDSCard("card"), Keyword.GENERAL));
        assertFalse(scn.GetDSCard("order").isGameTextCanceled());
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.HasKeyword(scn.GetDSCard("card"), Keyword.GENERAL));
        assertTrue(scn.GetDSCard("order").isGameTextCanceled());
    }

    private VirtualTableScenario GetMoved(String light) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mos"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("mos"), scn.GetDSStartingLocation()));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("trooper"), scn.GetLSCard(light));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        scn.LSMoveCard(scn.GetLSCard(light), scn.GetLSCard("mos"));
        for (int i = 0; i < 20 && scn.DSAnyDecisionsAvailable() == false; ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void GrandAdmiralThrawnLetsImperialsPresentFollowRebel() {
        var scn = GetMoved("luke");
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "follow");
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("mos"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void GrandAdmiralThrawnDoesNotFollowCharacterWhoIsNotRebel() {
        var scn = GetMoved("rakes");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        assertAtLocation(scn.GetLSCard("mos"), scn.GetLSCard("rakes"));
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }
}
