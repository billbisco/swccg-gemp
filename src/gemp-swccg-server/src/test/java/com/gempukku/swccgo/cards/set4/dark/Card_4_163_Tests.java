package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Executor: Meditation Chamber */
public class Card_4_163_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_163"); // Executor: Meditation Chamber
                    put("executor", "4_167"); // Executor
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ExecutorMeditationChamberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Executor: Meditation Chamber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
        }});
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ExecutorMeditationChamberAppliesAbilityOfVaderAloneHereToDrawBattleDestinyAtSystemOncePerTurn() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var executor = scn.GetDSCard("executor");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, executor);
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, vader);
        scn.MoveCardsToLocation(dsSite, xwing);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.LSPass();
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSUseCardAction(card, "Vader");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void ExecutorMeditationChamberNeedsVaderToBeAloneHere() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var executor = scn.GetDSCard("executor");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, executor);
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, vader, trooper);
        scn.MoveCardsToLocation(dsSite, xwing);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void ExecutorMeditationChamberDarkSideGameTextIsCanceledWhileLightSideOccupies() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var luke = scn.GetLSCard("luke");
        var executor = scn.GetDSCard("executor");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, executor);
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, vader, luke);
        scn.MoveCardsToLocation(dsSite, xwing);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }
}
