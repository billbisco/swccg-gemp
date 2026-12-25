package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Tatooine: Anchorhead */
public class Card_7_129_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_129"); // Anchorhead
                    put("luke", "1_19"); // Luke Skywalker
                    put("eisley", "1_133"); // Mos Eisley
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("camp", "1_292"); // Jawa Camp
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AnchorheadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Anchorhead", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SPECIAL_EDITION);
        }});
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetMovePhase(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        if (occupied)
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.MOVE);
        return scn;
    }

    @Test
    public void AnchorheadMayMoveYourCharactersFromHereToMosEisleyDuringYourMovePhase() {
        var scn = GetMovePhase(false);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Move from here to Mos Eisley");
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("eisley"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("luke"));
    }

    @Test
    public void AnchorheadDoesNothingWhenOpponentOccupies() {
        var scn = GetMovePhase(true);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Mos Eisley"));
    }
}
