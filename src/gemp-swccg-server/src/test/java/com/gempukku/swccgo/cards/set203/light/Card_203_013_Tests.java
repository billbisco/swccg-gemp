package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "203_13");
                    put("droid", "2_15");
                }},
                new HashMap<>() {{
                    put("trap", "2_124");
                    put("mouse", "1_188");
                    put("bombs", "4_179");
                    put("vader", "1_168");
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
    public void PlanetaryDefensesVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Planetary Defenses", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PlanetaryDefensesVCancelsProgramTrapDeployedOnDroidHere() {
        for (boolean lights : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lights ? scn.GetLSCard("droid") : scn.GetDSCard("mouse"));
            scn.MoveCardsToDSHand(scn.GetDSCard("trap"));
            scn.EnsureDSForcePile(5);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("trap"));
            scn.DSChooseCard(lights ? scn.GetLSCard("droid") : scn.GetDSCard("mouse"));
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("trap"));
        }
    }

    @Test
    public void PlanetaryDefensesVLeavesProgramTrapAtOtherSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("droid"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trap"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("trap"));
        scn.DSChooseCard(scn.GetLSCard("droid"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("droid"), scn.GetDSCard("trap")));
    }

    @Test
    public void PlanetaryDefensesVStopsProtonBombsFromTargetingItsSite() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(Filters.canBeTargetedBy(scn.GetDSCard("bombs")).accepts(scn.game(), scn.GetDSStartingLocation()));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("bombs")).accepts(scn.game(), scn.GetDSStartingLocation()));
        assertTrue(Filters.canBeTargetedBy(scn.GetDSCard("bombs")).accepts(scn.game(), scn.GetLSStartingLocation()));
    }
}
