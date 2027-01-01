package com.gempukku.swccgo.cards.set6.dark;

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

/** Jabba's Palace: Rancor Pit */
public class Card_6_166_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("rancor", "6_139"); // Rancor
                    put("waters", "2_119"); // Dark Waters
                    put("trooper", "1_194"); // Stormtrooper
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("card", "6_166"); // Jabba's Palace: Rancor Pit
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JabbasPalaceRancorPitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jabba's Palace: Rancor Pit", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.JABBAS_PALACE);
            add(Icon.PLANET);
            add(Icon.UNDERGROUND);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JABBAS_PALACE_SITE);
            add(Keyword.PIT);
        }});
    }

    @Test
    public void JabbasPalaceRancorPitCardsCannotMoveFromHereIfACreatureIsPresent() {
        for (boolean creature : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("chamber"));
            scn.MoveLocationToTable(scn.GetDSCard("card"));
            scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
            if (creature)
                scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("rancor"));
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(!creature, scn.DSMoveAvailable(scn.GetDSCard("trooper")));
        }
    }

    @Test
    public void JabbasPalaceRancorPitDarkWatersMayDeployHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("waters"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("waters"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("chamber")));
    }

    /** The Rancor eats Leia (forfeit 6): Dark Side retrieves 6 Force. */
    @Test
    public void JabbasPalaceRancorPitOpponentRetrievesTheForfeitOfAnEatenCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        var pit = scn.GetDSCard("card");
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, scn.GetLSCard("leia"), scn.GetDSCard("rancor"));
        for (int i = 1; i <= 9; ++i)
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(i));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("rancor"), "attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("leia").getZone().isInPlay());
        assertEquals(9 - 6, scn.GetDSLostPileCount());
    }
}
