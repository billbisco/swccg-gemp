package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

/** Space Slug */
public class Card_4_112_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("bigone", "4_156"); // Big One
                    put("belly", "4_157"); // Big One: Asteroid Cave Or Space Slug Belly
                    put("card", "4_112"); // Space Slug
                }},
                30, 30,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SpaceSlugStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Space Slug", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetBigOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bigone"));
        scn.MoveLocationToTable(scn.GetDSCard("belly"));
        scn.MoveCardsToLocation(scn.GetDSCard("bigone"), scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void SpaceSlugOpensAndClosesItsMouthOncePerTurn() {
        var scn = GetBigOne();
        var slug = scn.GetDSCard("card");
        scn.SkipToDSTurn(Phase.CONTROL);
        boolean closed = slug.isMouthClosed();
        scn.DSUseCardAction(slug, "mouth");
        scn.PassAllResponses();
        assertEquals(!closed, slug.isMouthClosed());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(slug, "mouth"));
    }

    /** It attacks a starfighter with a ferocity of two destiny; the opponent of the victim chooses the Belly for it. */
    @Test
    public void SpaceSlugDefeatedStarfighterGoesToTheBellyIfTheVictimsOpponentWants() {
        for (boolean relocate : new boolean[]{true, false}) {
            var scn = GetBigOne();
            var slug = scn.GetDSCard("card");
            var victim = scn.GetLSCard("xwing");
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.MoveCardsToLocation(scn.GetDSCard("bigone"), victim);
            scn.SkipToPhase(Phase.BATTLE);
            scn.PrepareDSDestiny(6);
            scn.PrepareDSDestiny(7);
            scn.DSUseCardAction(slug, "attack");
            scn.PassAllResponses();
            scn.PassWeaponsSegmentActions();
            scn.PassAllResponses();
            if (relocate) {
                scn.DSChooseYes();
                scn.PassAllResponses();
                assertAtLocation(scn.GetDSCard("belly"), victim);
            }
            else {
                scn.DSChooseNo();
                scn.PassAllResponses();
                assertFalse(victim.getZone().isInPlay());
            }
        }
    }
}
