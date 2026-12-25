package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_9_132_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                    put("dantooine", "1_122");
                    put("either", "11_32");
                }},
                new HashMap<>() {{
                    put("special", "9_132");
                    put("victory", "2_155");
                    put("tie", "1_304");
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
    public void SomethingSpecialPlannedForThemStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("special").getBlueprint();

        assertEquals("Something Special Planned For Them", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int forceUsedToMoveXwing(VirtualTableScenario scn, String ship) {
        var special = scn.GetDSCard("special");
        var xwing = scn.GetLSCard("xwing");
        var kessel = scn.GetLSCard("kessel");
        var dantooine = scn.GetLSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToDSSideOfTable(special);
        scn.MoveCardsToLocation(kessel, xwing, scn.GetDSCard(ship));
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(xwing, dantooine);
        scn.PassAllResponses();
        assertAtLocation(dantooine, xwing);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void SomethingSpecialPlannedForThemMakesOpponentsStarshipUseTwoMoreForceToMoveAwayFromYourStarDestroyer() {
        var scn = GetScenario();
        assertEquals(1 + 2, forceUsedToMoveXwing(scn, "victory"));
        assertEquals(1, forceUsedToMoveXwing(GetScenario(), "tie"));
    }

    @Test
    public void SomethingSpecialPlannedForThemPlacesInterruptThatRetrievedForceOutOfPlay() {
        var scn = GetScenario();
        var special = scn.GetDSCard("special");
        var either = scn.GetLSCard("either");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(special);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(5));
        scn.MoveCardsToLSHand(either);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(either);
        scn.PassAllResponses();
        scn.DSChoose("etrieve");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, either);
    }
}
