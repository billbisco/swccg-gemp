package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.cards.ResponseSteps;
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
import static org.junit.Assert.assertFalse;

/** Loje Nella */
public class Card_6_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamber", "6_81"); // Jabba's Palace: Audience Chamber
                    put("talz", "1_31"); // Talz
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "6_27"); // Loje Nella
                }},
                new HashMap<>() {{
                    put("gailid", "6_104"); // Gailid
                    put("mosep", "2_97"); // Mosep
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LojeNellaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Loje Nella", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
        }});
    }

    private VirtualTableScenario GetTable(boolean atTheChamber, String drainer) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(atTheChamber ? scn.GetLSCard("chamber") : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(drainer));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void LojeNellaActivatesOneForceWhenYouForceDrainWithAnAlien() {
        var scn = GetTable(true, "talz");
        int force = scn.GetLSForcePileCount();
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        for (var other : new VirtualTableScenario[]{GetTable(true, "luke"), GetTable(false, "talz")}) {
            other.LSForceDrainAt(other.GetDSStartingLocation());
            assertFalse(ResponseSteps.isOfferedInResponses(other, other.GetLSCard("card")));
        }
    }

    @Test
    public void LojeNellaSuspendsGailidsAndMosepsGameText() {
        for (boolean atTheChamber : new boolean[]{true, false}) {
            var scn = GetTable(atTheChamber, "luke");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("gailid"), scn.GetDSCard("mosep"));
            scn.SkipToPhase(Phase.DEPLOY);
            for (String name : new String[]{"gailid", "mosep"})
                assertEquals(name, atTheChamber, scn.GetDSCard(name).isGameTextCanceled());
        }
    }
}
