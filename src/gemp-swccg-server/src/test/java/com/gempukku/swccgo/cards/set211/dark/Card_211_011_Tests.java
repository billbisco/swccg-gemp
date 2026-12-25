package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_211_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "211_11");
                    put("republica", "211_17");
                    put("bay", "12_166");
                    put("tk", "1_194");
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
    public void InsidiousPrisonerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Insidious Prisoner", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void InsidiousPrisonerReducesOpponentsForceGenerationAndAddsDarkIconAtItsSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("republica"));
        float light = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("republica"), scn.LS);
        float dark = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("republica"), scn.DS);
        scn.AttachCardsTo(scn.GetDSCard("republica"), scn.GetDSCard("card"));
        assertEquals(dark + 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("republica"), scn.DS), scn.epsilon);
        assertEquals(Math.max(0, light - 1), scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard("republica"), scn.LS), scn.epsilon);
    }

    @Test
    public void InsidiousPrisonerMayNotDeployWithoutAStunningMoveOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("republica"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void InsidiousPrisonerMayFollowCharacterOfPlayerWhoControlsItsSiteToBattleground() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("republica"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.AttachCardsTo(scn.GetDSCard("republica"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("republica"), scn.GetDSCard("tk"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(scn.GetDSCard("tk"), scn.GetDSCard("bay"));
        scn.PassForceUseResponses();
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bay"), scn.GetDSCard("card")));
    }
}
