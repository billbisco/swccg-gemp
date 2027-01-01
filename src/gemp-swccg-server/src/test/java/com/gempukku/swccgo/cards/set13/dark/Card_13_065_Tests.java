package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

/** Deep Hatred */
public class Card_13_065_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("c1", "1_194"); // Stormtrooper
                    put("c2", "1_194"); // Stormtrooper
                    put("c3", "1_194"); // Stormtrooper
                    put("yab", "5_163"); // You Are Beaten
                    put("trooper", "1_194"); // Stormtrooper
                    put("card", "13_65"); // Deep Hatred
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeepHatredStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Deep Hatred", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetStarted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("c1"), scn.GetDSCard("c2"), scn.GetDSCard("c3"));
        return scn;
    }

    private void Place(VirtualTableScenario scn, String name) {
        scn.DSUseCardAction(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetDSCard(name));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("vader"), scn.GetDSCard(name)));
        assertTrue(scn.GetDSCard(name).isCombatCard());
    }

    /** One in each deploy phase, the opponent's too, and no more than two under a character. */
    @Test
    public void DeepHatredPlacesOneCombatCardInAnyDeployPhaseAndTwoAtMost() {
        var scn = GetStarted();
        scn.SkipToPhase(Phase.DEPLOY);
        Place(scn, "c1");
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        Place(scn, "c2");
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void DeepHatredStopsYouFromPlayingYouAreBeaten() {
        for (boolean onTable : new boolean[]{false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            if (onTable)
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
            scn.MoveCardsToDSHand(scn.GetDSCard("yab"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(2);
            scn.DSPass();
            scn.LSPass();
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(!onTable, scn.DSCardPlayAvailable(scn.GetDSCard("yab")));
        }
    }

    @Test
    public void DeepHatredCombatCardsGoToUsedPileIfTheCharacterLeavesTheTable() {
        var scn = GetStarted();
        scn.SkipToPhase(Phase.DEPLOY);
        Place(scn, "c1");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"));
        for (int i = 1; i <= 4; ++i)
            scn.MoveCardsToLocation(site, scn.GetLSFiller(i));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("vader"));
        assertFalse(scn.GetDSCard("vader").getZone().isInPlay());
        assertTrue(scn.GetDSCard("c1").getZone().name().contains("USED_PILE"));
    }
}
