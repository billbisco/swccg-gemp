package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.SpecialRule;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Big One: Asteroid Cave Or Space Slug Belly */
public class Card_4_157_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "4_157"); // Big One: Asteroid Cave Or Space Slug Belly
                    put("bigone", "4_156"); // Big One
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
    public void BigOneAsteroidCaveOrSpaceSlugBellyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Big One: Asteroid Cave Or Space Slug Belly", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.CREATURE_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BigOneAsteroidCaveOrSpaceSlugBellyMayCancelForceDrainAtRelatedSystemWhileControlling() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var bigone = scn.GetDSCard("bigone");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bigone);
        scn.MoveLocationToTable(card);
        assertTrue(card.getBlueprint().isSpecialRuleInEffectHere(SpecialRule.CAVE_RULES, card));
        scn.MoveCardsToLocation(card, trooper);
        scn.MoveCardsToLocation(dsSite, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(dsSite);
        scn.DSUseCardAction(card, "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void BigOneAsteroidCaveOrSpaceSlugBellyCannotCancelForceDrainWithoutControl() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var rebel = scn.GetLSCard("rebel");
        var bigone = scn.GetDSCard("bigone");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bigone);
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, trooper, rebel);
        scn.MoveCardsToLocation(dsSite, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        assertFalse(scn.DSCardActionAvailable(card));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
    }
}
