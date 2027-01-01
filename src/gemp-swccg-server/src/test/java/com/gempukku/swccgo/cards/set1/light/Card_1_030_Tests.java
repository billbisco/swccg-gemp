package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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

public class Card_1_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wolfman", "1_30");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
                    put("eisley", "1_295");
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
    public void ShistavanenWolfmanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wolfman").getBlueprint();

        assertEquals("Shistavanen Wolfman", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SHISTAVANEN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    /** Dark Side initiates a battle at the Marketplace; the Wolfman is at the given site. */
    private VirtualTableScenario Battle(boolean adjacent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSStartingLocation(), scn.GetDSCard("eisley")));
        scn.MoveCardsToLocation(adjacent ? scn.GetDSCard("eisley") : scn.GetLSStartingLocation(), scn.GetLSCard("wolfman"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tk"), scn.GetLSCard("rebel"));
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("attle");
        return scn;
    }

    @Test
    public void ShistavanenWolfmanMayMoveToAdjacentSiteAsReact() {
        var scn = Battle(true);
        scn.LSUseCardAction(scn.GetLSCard("wolfman"), "react");
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wolfman"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("wolfman")));
    }

    @Test
    public void ShistavanenWolfmanMayNotReactFromSiteThatIsNotAdjacent() {
        var scn = Battle(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("wolfman"), "react"));
    }
}
