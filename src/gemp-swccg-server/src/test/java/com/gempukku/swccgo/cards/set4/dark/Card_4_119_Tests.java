package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Corrosive Damage */
public class Card_4_119_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("bigone", "4_156"); // Big One
                    put("belly", "4_157"); // Big One: Asteroid Cave Or Space Slug Belly
                    put("slug", "4_112"); // Space Slug
                    put("trooper", "1_194"); // Stormtrooper
                    put("card", "4_119"); // Corrosive Damage
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CorrosiveDamageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Corrosive Damage", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private VirtualTableScenario GetBelly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bigone"));
        scn.MoveLocationToTable(scn.GetDSCard("belly"));
        scn.MoveCardsToLocation(scn.GetDSCard("bigone"), scn.GetDSCard("slug"));
        return scn;
    }

    @Test
    public void CorrosiveDamageDeploysOnSpaceSlugBelly() {
        var scn = GetBelly();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("bigone")));
        scn.DSChooseCard(scn.GetDSCard("belly"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("belly"), scn.GetDSCard("card")));
    }

    /** At the end of each player's turn that player loses 1 Force for each own character and starship present. */
    @Test
    public void CorrosiveDamagePlayerLosesForceForCharactersAndStarshipsPresent() {
        var scn = GetBelly();
        scn.AttachCardsTo(scn.GetDSCard("belly"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("belly"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DRAW);
        int dark = scn.GetDSLifeForceRemaining();
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(dark - 1, scn.GetDSLifeForceRemaining());
        scn.SkipToPhase(Phase.DRAW);
        int light = scn.GetLSLifeForceRemaining();
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(light - 2, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void CorrosiveDamageIsCanceledWhenTheSpaceSlugIsLost() {
        var scn = GetBelly();
        scn.AttachCardsTo(scn.GetDSCard("belly"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("belly"), scn.GetDSCard("card")));
        var slug = scn.GetDSCard("slug");
        scn.DSExecuteAdHocEffect(slug, new LoseCardFromTableEffect(new TopLevelGameTextAction(slug, 1), slug));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("slug").getZone().isInPlay());
        assertFalse(scn.GetDSCard("card").getZone().isInPlay());
    }
}
