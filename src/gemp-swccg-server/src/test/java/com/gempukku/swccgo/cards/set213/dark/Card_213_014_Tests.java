package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_213_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("field", "4_81");
                    put("field2", "4_81");
                }},
                new HashMap<>() {{
                    put("rings", "213_14");
                    put("hoth", "3_143");
                    put("bigOne", "4_156");
                    put("dsField", "4_155");
                    put("cave", "4_157");
                    put("tie", "1_304");
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void PlanetaryRingsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rings").getBlueprint();

        assertEquals("Planetary Rings", card.getTitle());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_13);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void PlanetaryRingsDeploysOnBattlegroundPlanetSystemAndIsImmuneToAlter() {
        var scn = GetScenario();
        var rings = scn.GetDSCard("rings");
        var hoth = scn.GetDSCard("hoth");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToDSHand(rings);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(rings);
        assertTrue(scn.DSHasCardChoiceNotAvailable(dsSite));
        scn.DSChooseCard(hoth);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(hoth, rings));
        assertTrue(rings.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void PlanetaryRingsDeploysSectorToThisSystemOncePerTurn() {
        var scn = GetScenario();
        var rings = scn.GetDSCard("rings");
        var hoth = scn.GetDSCard("hoth");
        var bigOne = scn.GetDSCard("bigOne");
        var dsField = scn.GetDSCard("dsField");
        var cave = scn.GetDSCard("cave");
        var vader = scn.GetDSCard("vader");

        //test1: only sectors; test2: deployed; test3: once; test4: related Big One gains a Light Side icon
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.AttachCardsTo(hoth, rings);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(bigOne, dsField, cave, vader);
        scn.DSUseCardAction(rings);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(bigOne);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bigOne); //test2
        assertEquals(1, scn.GetIconCount(bigOne, Icon.LIGHT_FORCE)); //test4
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(rings)); //test3
    }

    @Test
    public void PlanetaryRingsCancelsAndRedrawsSectorDrawnForAsteroidDestiny() {
        //test1: sector canceled and the 1 drawn next misses; test2: without Planetary Rings the sector destroys the TIE
        assertTrue(FighterSurvivesSectorThenOne(true)); //test1
        assertFalse(FighterSurvivesSectorThenOne(false)); //test2
    }

    private boolean FighterSurvivesSectorThenOne(boolean withRings) {
        var scn = GetScenario();
        var hoth = scn.GetDSCard("hoth");
        var field = scn.GetLSCard("field");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(field);
        if (withRings) {
            scn.AttachCardsTo(hoth, scn.GetDSCard("rings"));
        }
        scn.MoveCardsToLocation(field, tie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("field2"));
        scn.DSPass();
        scn.LSUseCardAction(tie, "asteroid");
        scn.PassAllResponses();
        if (withRings) {
            scn.DSChooseAction("Cancel and redraw");
        }
        scn.PassAllResponses();
        return tie.getZone() == Zone.AT_LOCATION;
    }
}
