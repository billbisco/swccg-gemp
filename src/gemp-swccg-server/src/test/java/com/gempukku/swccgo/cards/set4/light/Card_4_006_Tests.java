package com.gempukku.swccgo.cards.set4.light;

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
public class Card_4_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bigone", "4_82"); // Big One
                    put("belly", "4_83"); // Big One: Asteroid Cave Or Space Slug Belly
                    put("card", "4_6"); // Space Slug
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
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
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Space Slug", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveLocationToTable(scn.GetLSCard("bigone"));
        scn.MoveLocationToTable(scn.GetLSCard("belly"));
        scn.MoveCardsToLocation(scn.GetLSCard("bigone"), scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void SpaceSlugOpensAndClosesItsMouthOncePerTurn() {
        var scn = GetBigOne();
        var slug = scn.GetLSCard("card");
        scn.SkipToLSTurn(Phase.CONTROL);
        boolean closed = slug.isMouthClosed();
        scn.LSUseCardAction(slug, "mouth");
        scn.PassAllResponses();
        assertEquals(!closed, slug.isMouthClosed());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(slug, "mouth"));
    }

    /** It attacks a starfighter with a ferocity of two destiny; the opponent of the victim chooses the Belly for it. */
    @Test
    public void SpaceSlugDefeatedStarfighterGoesToTheBellyIfTheVictimsOpponentWants() {
        for (boolean relocate : new boolean[]{true, false}) {
            var scn = GetBigOne();
            var slug = scn.GetLSCard("card");
            var victim = scn.GetDSCard("tie");
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToLocation(scn.GetLSCard("bigone"), victim);
            scn.SkipToPhase(Phase.BATTLE);
            scn.PrepareLSDestiny(6);
            scn.PrepareLSDestiny(7);
            scn.LSUseCardAction(slug, "attack");
            scn.PassAllResponses();
            scn.PassWeaponsSegmentActions();
            scn.PassAllResponses();
            if (relocate) {
                scn.LSChooseYes();
                scn.PassAllResponses();
                assertAtLocation(scn.GetLSCard("belly"), victim);
            }
            else {
                scn.LSChooseNo();
                scn.PassAllResponses();
                assertFalse(victim.getZone().isInPlay());
            }
        }
    }
}
