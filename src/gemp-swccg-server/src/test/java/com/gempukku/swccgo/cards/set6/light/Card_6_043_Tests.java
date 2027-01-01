package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_6_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tanus", "6_43");
                    put("elom", "6_12");
                    put("bay", "1_136");
                    put("jungle", "1_137");
                    put("corvette", "1_140");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("chamber", "6_81");
                }},
                new HashMap<>() {{
                    put("alderaan", "1_281");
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
    public void TanusSpijekStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tanus").getBlueprint();

        assertEquals("Tanus Spijek", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    /** What the Force drain at Alderaan is worth; there are no Dark Side icons there. */
    private int ForceDrain(String tanusAt, String... controlled) {
        var scn = GetScenario();
        var alderaan = scn.GetDSCard("alderaan");
        scn.StartGame();
        scn.MoveLocationToTable(alderaan);
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(alderaan, scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(scn.GetLSCard(tanusAt), scn.GetLSCard("tanus"));
        for (String site : controlled)
            scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard(site.equals("bay") ? "trooper" : "luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(alderaan);
        scn.PassForceDrainStartResponses();
        return scn.IsActiveForceDrain() ? scn.GetForceDrainTotal() : 0;
    }

    @Test
    public void TanusSpijekAddsToForceDrainAtAlderaanForEachYavinFourSiteYouControl() {
        assertEquals(1, ForceDrain("bay"));
        assertEquals(2, ForceDrain("bay", "jungle"));
        assertEquals(0, ForceDrain("chamber", "bay", "jungle"));
    }

    @Test
    public void TanusSpijekAtAudienceChamberMakesYourOtherElomPowerAndForfeitPlusOne() {
        for (boolean atChamber : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("chamber"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("elom"));
            scn.MoveCardsToLocation(atChamber ? scn.GetLSCard("chamber") : scn.GetLSStartingLocation(), scn.GetLSCard("tanus"));
            var query = scn.game().getModifiersQuerying();
            assertEquals(atChamber ? 2 : 1, query.getPower(scn.gameState(), scn.GetLSCard("elom")), scn.epsilon);
            assertEquals(atChamber ? 4 : 3, query.getForfeit(scn.gameState(), scn.GetLSCard("elom")), scn.epsilon);
            assertEquals(2, query.getPower(scn.gameState(), scn.GetLSCard("tanus")), scn.epsilon);
            assertEquals(3, query.getForfeit(scn.gameState(), scn.GetLSCard("tanus")), scn.epsilon);
        }
    }
}
