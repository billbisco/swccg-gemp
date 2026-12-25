package com.gempukku.swccgo.cards.set3.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Ord Mantell */
public class Card_3_151_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "3_151"); // Ord Mantell
                    put("dengar", "4_100"); // Dengar
                    put("pilot", "1_180"); // Imperial Pilot
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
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
    public void OrdMantellStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ord Mantell", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void OrdMantellLowersDeployCostOfDarkSideBountyHuntersByTwo() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var dengar = scn.GetDSCard("dengar");
        var pilot = scn.GetDSCard("pilot");
        var destroyer = scn.GetDSCard("destroyer");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, destroyer);
        assertEquals(4 - 2, Cost(scn, dengar, card), scn.epsilon);
        assertEquals(2, Cost(scn, pilot, card), scn.epsilon);
        assertEquals(4, Cost(scn, dengar, dsSite), scn.epsilon);
        scn.MoveCardsToDSHand(dengar);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(dengar);
        scn.DSChooseCard(destroyer);
        scn.DSChooseOption("Passenger");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(destroyer, dengar));
        assertEquals(force - (4 - 2), scn.GetDSForcePileCount());
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl system) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), character, character, system, false, null, false, 0, null, false);
    }
}
