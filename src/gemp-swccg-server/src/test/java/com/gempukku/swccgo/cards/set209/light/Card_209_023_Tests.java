package com.gempukku.swccgo.cards.set209.light;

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

/** Scarif */
public class Card_209_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_23"); // Scarif
                    put("rogue", "206_7"); // Rogue One
                    put("bodhi", "206_1"); // Bodhi Rook
                    put("karrde", "10_24"); // Talon Karrde
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("trooper", "1_194"); // Stormtrooper
                    put("beach", "216_14"); // Scarif: Beach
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
    public void ScarifStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Scarif", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_9);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ScarifMakesRogueOneImmuneToAttritionWhilePilotedByRebelHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var rogue = scn.GetLSCard("rogue");
        var bodhi = scn.GetLSCard("bodhi");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, rogue);
        scn.BoardAsPilot(rogue, bodhi);
        assertTrue(scn.IsImmuneToAttrition(rogue));
    }

    @Test
    public void ScarifDoesNotMakeRogueOneImmuneWhenPilotedByAlien() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var rogue = scn.GetLSCard("rogue");
        var karrde = scn.GetLSCard("karrde");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, rogue);
        scn.BoardAsPilot(rogue, karrde);
        assertFalse(scn.IsImmuneToAttrition(rogue));
    }

    @Test
    public void ScarifLowersDarkSideForceDrainByOne() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, tie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassAllResponses();
        assertEquals(2 - 1, scn.GetForceDrainTotal());
    }

    @Test
    public void ScarifLetsDarkSideDrainInFullWithStarDestroyerHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, destroyer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void ScarifLetsDarkSideDrainInFullWithImperialAtRelatedLocation() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var tie = scn.GetDSCard("tie");
        var trooper = scn.GetDSCard("trooper");
        var beach = scn.GetDSCard("beach");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveLocationToTable(beach);
        scn.MoveCardsToLocation(card, tie);
        scn.MoveCardsToLocation(beach, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }
}
