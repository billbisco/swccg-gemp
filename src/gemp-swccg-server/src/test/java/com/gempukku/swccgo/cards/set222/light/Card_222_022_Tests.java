package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

/** Hoth: Snow Trench (2nd Marker) (V) */
public class Card_222_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "222_22"); // Hoth: Snow Trench (2nd Marker)
                    put("atgar", "3_72"); // Atgar Laser Cannon
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HothSnowTrenchVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hoth: Snow Trench (2nd Marker)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_22);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_2);
        }});
    }

    @Test
    public void HothSnowTrenchVDeploysArtilleryWeaponHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("atgar"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy artillery weapon from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("atgar"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("card"), scn.GetLSCard("atgar")));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
