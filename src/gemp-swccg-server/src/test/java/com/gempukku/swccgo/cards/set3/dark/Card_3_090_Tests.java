package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_3_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("ls_eisley", "1_133");
                }},
                new HashMap<>() {{
                    put("probe", "3_90");
                    put("victory", "2_155");
                    put("kessel", "1_288");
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
    public void ProbeDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("probe").getBlueprint();

        assertEquals("Probe Droid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    @Test
    public void ProbeDroidDeploysOnlyIfStarDestroyerIsOnTable() {
        var scn = GetScenario();
        var probe = scn.GetDSCard("probe");
        var victory = scn.GetDSCard("victory");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToDSHand(probe);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(probe));
        scn.MoveCardsToLocation(kessel, victory);
        scn.DSPass();
        scn.LSPass();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(probe));
    }

    @Test
    public void ProbeDroidMayForceDrainAndInitiateBattleAndBeBattled() {
        var scn = GetScenario();
        var probe = scn.GetDSCard("probe");
        var trooper = scn.GetLSCard("trooper");
        var walkway = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(walkway, probe);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(walkway));
        scn.MoveCardsToLocation(walkway, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(walkway));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(walkway));
    }

    @Test
    public void ProbeDroidPeeksAtAsManyRandomCardsAsLightSideIconsAtSameSite() {
        var scn = GetScenario();
        var probe = scn.GetDSCard("probe");
        var ls_eisley = scn.GetLSCard("ls_eisley");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(ls_eisley);
        scn.MoveCardsToLocation(ls_eisley, probe);
        scn.MoveCardsToLSHand(trooper, luke, han);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(probe, "Peek at 2");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetCardChoiceCount());
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(probe, "Peek"));
    }
}
