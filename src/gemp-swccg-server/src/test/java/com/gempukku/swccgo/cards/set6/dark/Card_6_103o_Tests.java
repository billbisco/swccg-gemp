package com.gempukku.swccgo.cards.set6.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Fozec */
public class Card_6_103o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kuta", "6_69");
                }},
                new HashMap<>() {{
                    put("card", "6_103o");
                    put("tie", "1_304");
                    put("scout", "3_156");
                    put("yavin", "1_296");
                    put("audience", "6_162");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void FozecPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Fozec", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    @Test
    public void FozecPrintedAddsTwoToPowerOfStarshipHePilotsOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetDSCard("yavin"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("tie")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("scout"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("scout")));
    }

    /** Dark Side deploys a stormtrooper to the Audience Chamber, with Fozec there or elsewhere; says whether Light Side may answer with Ke Chu Ke Kukuta? */
    private boolean IsKeChuKeKukutaOffered(boolean withFozec) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("audience"));
        scn.MoveCardsToLocation(withFozec ? scn.GetDSCard("audience") : scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("kuta"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("trooper"));
        scn.DSChooseCard(scn.GetDSCard("audience"));
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetLSCard("kuta"));
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(scn.GetDSCard("audience"), scn.GetDSCard("trooper"));
        return false;
    }

    @Test
    public void FozecPrintedMakesImperialsImmuneToKeChuKeKukutaAtSiteYouControl() {
        assertFalse(IsKeChuKeKukutaOffered(true));
        assertTrue(IsKeChuKeKukutaOffered(false));
    }
}
