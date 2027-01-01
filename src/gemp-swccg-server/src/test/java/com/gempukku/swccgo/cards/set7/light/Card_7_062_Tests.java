package com.gempukku.swccgo.cards.set7.light;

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

/** Goo Nee Tay */
public class Card_7_062_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "7_62"); // Goo Nee Tay
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("onith", "1_187"); // M'iiyoom Onith
                    put("surprise", "5_156"); // Surprise
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GooNeeTayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Goo Nee Tay", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void GooNeeTayOpponentsCharactersOfAbilityMoreThanTwoAreDeployPlusTwo() {
        for (String name : new String[]{"vader", "trooper"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetLSCard("card"));
            scn.MoveCardsToDSHand(scn.GetDSCard(name));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(8);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(scn.GetDSCard(name), scn.GetDSStartingLocation());
            assertEquals(name, force - (name.equals("vader") ? 6 + 2 : 1), scn.GetDSForcePileCount());
        }
    }

    @Test
    public void GooNeeTayOpponentMayNotUseMiiyoomOnithOrPlaySurprise() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("onith"));
        var querying = scn.game().getModifiersQuerying();
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetDSCard("onith").isGameTextCanceled());
        assertFalse(querying.isPlayingCardProhibited(scn.gameState(), scn.GetDSCard("surprise"), false));
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetDSCard("onith").isGameTextCanceled());
        assertTrue(querying.isPlayingCardProhibited(scn.gameState(), scn.GetDSCard("surprise"), false));
    }
}
