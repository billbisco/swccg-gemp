package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_106_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("reinforcements", "1_106");
                    put("trooper", "1_28");
                    put("ywing", "1_147");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("stormtrooper", "1_194");
                    put("rendili", "7_287");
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
    public void RebelReinforcementsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("reinforcements").getBlueprint();

        assertEquals("Rebel Reinforcements", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** A Rebel Trooper, a Y-wing, Luke and an X-wing in the Lost Pile; destiny as given. */
    private VirtualTableScenario Play(int destiny) {
        var scn = GetOutnumberedScenario(true);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("reinforcements"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    private VirtualTableScenario GetOutnumberedScenario(boolean outnumbered) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        if (outnumbered)
            scn.MoveCardsToLocation(scn.GetDSCard("rendili"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("reinforcements"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooper"), scn.GetLSCard("ywing"), scn.GetLSCard("luke"), scn.GetLSCard("xwing"));
        return scn;
    }

    @Test
    public void RebelReinforcementsRetrievesRebelTroopersAndYWingsUpToDestiny() {
        var scn = Play(1);
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("ywing"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("ywing"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("xwing"));
    }

    @Test
    public void RebelReinforcementsNeedsOpponentToOutnumberYou() {
        var more = GetOutnumberedScenario(true);
        assertTrue(more.LSCardPlayAvailable(more.GetLSCard("reinforcements")));
        var equal = GetOutnumberedScenario(false);
        assertTrue(equal.AwaitingLSControlPhaseActions());
        assertFalse(equal.LSCardPlayAvailable(equal.GetLSCard("reinforcements")));
    }
}
