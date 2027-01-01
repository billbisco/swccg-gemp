package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dantooine: Base - Operations Center */
public class Card_601_257_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_257");
                    put("bay", "601_256");
                    put("speeder", "224_23");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void DantooineBaseOperationsCenterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dantooine: Base - Operations Center", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DantooineBaseOperationsCenterIsImmuneToRevolution() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertTrue(Filters.immuneToCardTitle(Title.Revolution).accepts(scn.game(), scn.GetLSCard("card")));
        assertFalse(Filters.immuneToCardTitle(Title.Revolution).accepts(scn.game(), scn.GetLSStartingLocation()));
    }

    /** Dark Side Force drains at the Dantooine docking bay while Zev In Rogue 2 is at the Operations Center, or this site is not on table. Is a 'react' offered? */
    private boolean MayReact(VirtualTableScenario scn, boolean onTable) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        if (onTable)
            scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(onTable ? scn.GetLSCard("card") : scn.GetLSStartingLocation(), scn.GetLSCard("speeder"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("trooper"));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("bay"));
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSActionAvailable("react"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void DantooineBaseOperationsCenterYourT47sMayMoveAsReactToDantooineSites() {
        assertTrue(MayReact(GetScenario(), true));
        assertFalse(MayReact(GetScenario(), false));
    }

    /** Dantooine Base Operations deploys the Dantooine system. */
    private static final StartingSetup BaseOperations = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operations", "7_135"); // Dantooine Base Operations
                put("system", "1_122"); // Dantooine
            }};
        }

        public void Setup(VirtualTableScenario scn) { }
    };

    private VirtualTableScenario GetObjectiveScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_257");
                    put("bay", "601_256"); // Dantooine: Base - Docking Bay
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("destroyer", "1_301");
                }},
                20, 20,
                BaseOperations,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    /** More Dangerous Than You Realize is on table and Dark Side controls this many Dantooine locations. Does it flip back? */
    private boolean FlipsBack(int controlled) {
        var scn = GetObjectiveScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.gameState().flipCard(scn.game(), scn.GetLSCard("operations"), true);
        assertEquals(1, scn.game().getModifiersQuerying().getIconCount(scn.game().getGameState(), scn.GetLSCard("system"), Icon.DARK_FORCE), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("trooper"));
        if (controlled > 2)
            scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("destroyer"));
        scn.SkipToPhase(Phase.CONTROL);
        return !scn.GetLSCard("operations").isFlipped();
    }

    @Test
    public void DantooineBaseOperationsCenterMoreDangerousThanYouRealizeFlipsBackOnlyWithThreeLocationsControlled() {
        assertFalse(FlipsBack(2));
        assertTrue(FlipsBack(3));
    }
}
