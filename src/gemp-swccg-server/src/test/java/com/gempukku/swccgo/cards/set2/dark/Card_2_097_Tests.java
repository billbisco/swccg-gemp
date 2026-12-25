package com.gempukku.swccgo.cards.set2.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_2_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("mosep", "2_97");
                    put("vader", "1_168");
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
    public void MosepStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mosep").getBlueprint();

        assertEquals("Mosep", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NIMBANEL, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
        }});
    }

    @Test
    public void MosepMakesForceDrainLossComeFromReserveDeckAtSameOrAdjacentSite() {
        for (String where : new String[]{"same", "adjacent", "far"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("eisley"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
            scn.MoveCardsToLocation(where.equals("same") ? scn.GetDSStartingLocation() : where.equals("adjacent") ? scn.GetDSCard("eisley") : scn.GetLSStartingLocation(), scn.GetDSCard("mosep"));
            scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));
            scn.EnsureLSForcePile(2);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSForceDrainAt(scn.GetDSStartingLocation());
            scn.PassAllResponses();
            scn.LSExpectDecision("Choose Force to lose");
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetTopOfLSReserveDeck()));
            assertEquals(where.equals("far"), scn.LSHasCardChoiceAvailable(scn.GetLSCard("rebel")));
            assertEquals(where.equals("far"), scn.LSHasCardChoiceAvailable(scn.GetTopOfLSForcePile()));
        }
    }
}
