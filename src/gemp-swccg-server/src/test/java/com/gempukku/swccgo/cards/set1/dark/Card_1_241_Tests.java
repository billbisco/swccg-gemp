package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_241_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("quad", "7_162");
                }},
                new HashMap<>() {{
                    put("maneuvers", "1_241");
                    put("tie", "1_304");
                    put("scout", "1_305");
                    put("devastator", "1_302");
                    put("rendili", "7_287");
                }},
                20, 20,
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
    public void DarkManeuversStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("maneuvers").getBlueprint();

        assertEquals("Dark Maneuvers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario GetStarfighterScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        scn.MoveCardsToLocation(scn.GetDSCard("rendili"), scn.GetDSCard("tie"), scn.GetDSCard("scout"), scn.GetDSCard("devastator"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("maneuvers"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void DarkManeuversAddsManeuverPowerAndHyperspeedForRemainderOfTurn() {
        for (String starfighter : new String[]{"tie", "scout"}) {
            var scn = GetStarfighterScenario();
            var target = scn.GetDSCard(starfighter);
            var query = scn.game().getModifiersQuerying();
            float maneuver = query.getManeuver(scn.gameState(), target);
            float power = query.getPower(scn.gameState(), target);
            scn.DSPlayCard(scn.GetDSCard("maneuvers"));
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("devastator")));
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
            scn.DSChooseCard(target);
            scn.PassAllResponses();
            assertEquals(maneuver + 2, query.getManeuver(scn.gameState(), target), scn.epsilon);
            assertEquals(power + 1, query.getPower(scn.gameState(), target), scn.epsilon);
            if (starfighter.equals("scout"))
                assertEquals(7, query.getHyperspeed(scn.gameState(), target), scn.epsilon);
            scn.SkipToLSTurn();
            assertEquals(maneuver, query.getManeuver(scn.gameState(), target), scn.epsilon);
            assertEquals(power, query.getPower(scn.gameState(), target), scn.epsilon);
        }
    }


    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
