package com.gempukku.swccgo.cards.set204.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tarkin (V) */
public class Card_204_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "204_45"); // Tarkin
                    put("agent", "1263_6"); // Mercenary Shadow Pirate
                    put("agent2", "1263_6"); // Mercenary Shadow Pirate
                    put("evax", "2_98"); // Officer Evax
                    put("black3", "1_300"); // Black 3
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TarkinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tarkin", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_4);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void TarkinAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("black3")));
    }

    @Test
    public void TarkinMayDrawUpToSixCardsInHandWhenDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Draw")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Draw");
        scn.PassAllResponses();
        assertEquals(4, scn.GetDSHandCount());
        scn.DSChooseYes();
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(6, scn.GetDSHandCount());
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    private boolean MayCancel(String friend) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("agent"), scn.GetDSCard(friend), scn.GetLSCard("luke"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        for (int i = 0; i < 4 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        boolean available = scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Cancel destiny");
        if (available) {
            scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel destiny");
            scn.PassAllResponses();
            assertEquals(0, scn.GetLSTotalDestiny());
        }
        return available;
    }

    @Test
    public void TarkinCancelsOpponentsDestinyWhilePresentWithTwoISBAgents() {
        assertTrue(MayCancel("agent2"));
        assertFalse(MayCancel("evax"));
    }
}
