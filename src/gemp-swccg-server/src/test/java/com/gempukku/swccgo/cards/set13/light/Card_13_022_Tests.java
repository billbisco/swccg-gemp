package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_22");
                    put("war", "3_57");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("overestimate", "1_279");
                    put("command", "3_109");
                    put("glee", "7_169");
                    put("bay", "1_291");
                    put("bay2", "1_285");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                15, 15,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HeCanGoAboutHisBusinessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HeCanGoAboutHisBusinessCancelsYouOverestimateTheirChances() {
        var scn = GetScenario();
        //test1: canceled, so battle damage is not tripled (Vader 6 against Han 3)
        var overestimate = scn.GetDSCard("overestimate");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(overestimate);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSInitiateBattle(site);
        PassUntilDSMayPlay(scn, overestimate);
        scn.DSPlayCard(overestimate);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, overestimate);
        scn.SkipToDamageSegment(false);
        assertEquals(3, scn.GetUnpaidLSBattleDamage()); //test1
    }

    /** Passes responses until the player may play the card (or use its text). */
    private void PassUntilDSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !(scn.DSGetDecision() instanceof CardActionSelectionDecision && scn.DSCardActionAvailable(card)); ++i) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSCardActionAvailable(card));
    }

    @Test
    public void HeCanGoAboutHisBusinessCancelsResponsibilityOfCommandOnTable() {
        var scn = GetScenario();
        var war = scn.GetLSCard("war");
        var command = scn.GetDSCard("command");
        scn.StartGame();
        scn.MoveLocationToTable(war);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(command);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(command);
        scn.DSChooseCard(war);
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(war, command));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, command);
    }

    @Test
    public void HeCanGoAboutHisBusinessPlacesOpponentsLostDockingBaysOutOfPlayOnlyWithBrangusGlee() {
        var scn = GetScenario();
        //test1: no action without Brangus Glee
        //test2: both docking bays out of play, the trooper stays
        //test3: once per turn
        var card = scn.GetLSCard("card");
        var bay = scn.GetDSCard("bay");
        var bay2 = scn.GetDSCard("bay2");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(card);
        scn.MoveCardsToTopOfDSLostPile(bay, trooper, bay2);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(card)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("glee"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(card);
        scn.PassAllResponses();
        scn.LSChooseCards(bay, bay2);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, bay, bay2); //test2
        assertTrue(scn.GetDSLostPile().contains(trooper));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card)); //test3
    }
}
