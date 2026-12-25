package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Scurrier */
public class Card_7_052_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_52");
                    put("eisley", "1_133");
                    put("street", "7_127");
                    put("yavin", "1_137");
                }},
                new HashMap<>() {{
                    put("chamber", "5_166");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ScurrierStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Scurrier", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.F, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getFerocity(), scn.epsilon);
        assertEquals(2, card.getSpecialDefenseValue(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.SELECTIVE_CREATURE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.SCAVENGER);
        }});
    }

    @Test
    public void ScurrierFerocityIsPlusTwoAtMosEisleyOrGenericSpaceportSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveLocationToTable(scn.GetLSCard("street"));
        assertEquals(2, GetFerocityAt(scn, scn.GetDSStartingLocation()), scn.epsilon);
        assertEquals(2 + 2, GetFerocityAt(scn, scn.GetLSCard("eisley")), scn.epsilon);
        assertEquals(2 + 2, GetFerocityAt(scn, scn.GetLSCard("street")), scn.epsilon);
        assertEquals(2, scn.GetLandspeed(scn.GetLSCard("card")));
    }

    private float GetFerocityAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"));
        return scn.game().getModifiersQuerying().getFerocity(scn.game().getGameState(), scn.GetLSCard("card"), null);
    }

    @Test
    public void ScurrierDeploysToPlanetSitesOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("yavin"), scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("chamber")));
        scn.LSChooseCard(scn.GetLSCard("yavin"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("yavin"), scn.GetLSCard("card"));
    }
}
