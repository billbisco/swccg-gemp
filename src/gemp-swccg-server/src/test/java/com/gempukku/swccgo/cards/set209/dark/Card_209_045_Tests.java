package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_209_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ignition", "209_45");
                    put("second", "209_45");
                    put("deathstar", "2_143");
                }},
                10, 10,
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
    public void CommencePrimaryIgnitionStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ignition").getBlueprint();

        assertEquals("Commence Primary Ignition", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CommencePrimaryIgnitionDeploysOnDeathStarOncePerGameAndMakesItHyperspeedTwo() {
        //test1: hyperspeed; test2: no second copy while the first is on table; test3: nor after it has left table
        var scn = GetScenario();
        var ignition = scn.GetDSCard("ignition");
        var second = scn.GetDSCard("second");
        var deathstar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveCardsToDSHand(ignition, second);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(second));
        scn.DSDeployCard(ignition);
        scn.DSChooseCard(deathstar);
        scn.PassAllResponses();
        assertEquals(deathstar, ignition.getAttachedTo());
        assertEquals(2, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), deathstar), scn.epsilon); //test1
        scn.LSPass();
        assertFalse(scn.DSDeployAvailable(second)); //test2

        scn.MoveCardsToTopOfDSLostPile(ignition);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(second)); //test3
    }
}
