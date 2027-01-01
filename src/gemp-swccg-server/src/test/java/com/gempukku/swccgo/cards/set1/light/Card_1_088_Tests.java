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

/** Hyper Escape */
public class Card_1_088_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_88"); // Hyper Escape
                    put("xwing", "1_146"); // X-wing
                    put("ywing", "1_147"); // Y-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HyperEscapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hyper Escape", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side initiates a battle at Dantooine against an X-wing and a Y-wing; Tatooine is within range. */
    private VirtualTableScenario GetBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetLSCard("ywing"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses") && !(scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void HyperEscapeMovesAllYourStarshipsAwayAtNormalCost() {
        var scn = GetBattle();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponsesUntil("Choose next card to move away");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"), scn.GetLSCard("ywing"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }
}
