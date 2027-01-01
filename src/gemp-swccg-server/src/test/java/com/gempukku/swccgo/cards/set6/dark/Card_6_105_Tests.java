package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Gamorrean Guard */
public class Card_6_105_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("nudj", "4_5"); // Nudj
                }},
                new HashMap<>() {{
                    put("rancor", "6_139"); // Rancor
                    put("womprat", "6_137"); // Yuzzum
                    put("card", "6_105"); // Gamorrean Guard
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GamorreanGuardStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Gamorrean Guard", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUARD);
        }});
    }

    @Test
    public void GamorreanGuardIsPowerMinusOneAwayFromTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        var guard = scn.GetDSCard("card");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), guard);
        assertEquals(4, scn.GetPower(guard));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), guard);
        assertEquals(3, scn.GetPower(guard));
    }

    /** The Rancor attacks; Light Side has only the Guard's owner here as the other character. */
    @Test
    public void GamorreanGuardMayBeSacrificedToCancelAnAttackByACreature() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetDSCard("rancor"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSCard("rancor"), "attack");
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.gameState().isDuringAttack());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        assertAtLocation(site, scn.GetDSCard("rancor"));
    }
}
