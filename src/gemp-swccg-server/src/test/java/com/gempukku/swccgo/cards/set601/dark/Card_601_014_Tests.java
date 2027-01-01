package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Kashyyyk: Skyhook Platform */
public class Card_601_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62"); // Revolution
                }},
                new HashMap<>() {{
                    put("card", "601_14"); // Kashyyyk: Skyhook Platform
                    put("kashyyyk", "2_146"); // Kashyyyk
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KashyyykSkyhookPlatformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Kashyyyk: Skyhook Platform", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.ENDOR);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_8);
        }});
        assertEquals(List.of(2, 1), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void KashyyykSkyhookPlatformPlacesCardStackedHereInLostPileToDrawTwoCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Draw two cards");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("vader"));
        assertEquals(hand + 2, scn.GetDSHandCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void KashyyykSkyhookPlatformMakesOpponentsKashyyykLocationsImmuneToRevolution() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("kashyyyk"));
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("card")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("kashyyyk")));
    }
}
