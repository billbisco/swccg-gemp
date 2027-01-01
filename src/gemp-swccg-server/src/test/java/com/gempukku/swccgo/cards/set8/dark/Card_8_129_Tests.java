package com.gempukku.swccgo.cards.set8.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Pinned Down */
public class Card_8_129_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("arcona", "2_1"); // Arcona
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                    put("luke", "1_19"); // Luke Skywalker
                    put("alternatives", "2_44"); // Alternatives To Fighting
                    put("xwing", "1_146"); // X-wing
                    put("fallback", "3_42"); // Fall Back!
                }},
                new HashMap<>() {{
                    put("card", "8_129"); // Pinned Down
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PinnedDownStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Pinned Down", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PinnedDownDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), "Alter"));
    }

    /** Dark Side battles Luke and an Arcona, who may 'react' away, with a Stormtrooper who has a blaster if told so. */
    private VirtualTableScenario GetBattle(boolean blaster) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("arcona"), scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
        if (blaster) scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    private boolean IsReactOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("arcona"), "react")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void PinnedDownPreventsOpponentFromReactingAwayFromBattleWhereYouHaveBlasterPresent() {
        assertFalse(IsReactOffered(GetBattle(true)));
        assertTrue(IsReactOffered(GetBattle(false)));
    }
}
