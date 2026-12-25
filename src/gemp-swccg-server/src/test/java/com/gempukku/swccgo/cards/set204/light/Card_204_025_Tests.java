package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_204_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bunker", "204_25");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("door", "8_69");
                }},
                new HashMap<>() {{
                    put("shield", "201_29");
                    put("tk", "1_194");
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
    public void EndorBunkerVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bunker").getBlueprint();

        assertEquals("Endor: Bunker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_4);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EndorBunkerVPreventsYourCharactersFromDeployingHereUnlessYouOccupyBunkerOrBackDoor() {
        for (String occupied : new String[]{"none", "bunker", "door"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("bunker"));
            scn.MoveLocationToTable(scn.GetLSCard("door"));
            if (!occupied.equals("none"))
                scn.MoveCardsToLocation(scn.GetLSCard(occupied), scn.GetLSCard("luke"));
            scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(scn.GetLSCard("rebel"));
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
            assertEquals(!occupied.equals("none"), scn.LSHasCardChoiceAvailable(scn.GetLSCard("bunker")));
        }
    }

    @Test
    public void EndorBunkerVDarkSideDeploysEndorShieldOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bunker"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("shield"), scn.GetDSCard("tk"));
        scn.DSUseCardAction(scn.GetLSCard("bunker"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("shield"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("shield").getZone().isInPlay());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetLSCard("bunker")));
    }
}
