package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Separatist Command Center */
public class Card_227_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("naboo", "12_78"); // Naboo
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "227_13"); // Separatist Command Center
                    put("geonosis", "227_9"); // Geonosis
                    put("droid", "12_104"); // Destroyer Droid
                    put("ig", "200_83"); // IG-88
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SeparatistCommandCenterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Separatist Command Center", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_I);
            add(Icon.SCOMP_LINK);
            add(Icon.SEPARATIST);
            add(Icon.VIRTUAL_SET_27);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SeparatistCommandCenterDeploysOnlyToSeparatistOrCloneArmySystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
        scn.MoveLocationToTable(scn.GetDSCard("geonosis"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void SeparatistCommandCenterAddsOneToPowerOfOwnNonUniquePresenceCardsWhileOccupyingWithOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("geonosis"));
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
        int power = scn.GetPower(scn.GetDSCard("droid"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("trooper"), scn.GetDSCard("ig"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("ig")));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("droid"));
        assertEquals(power + 1, scn.GetPower(scn.GetDSCard("droid")));
        assertEquals(4, scn.GetPower(scn.GetDSCard("ig")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
    }
}
