package com.gempukku.swccgo.cards.set9.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Death Star II: Throne Room */
public class Card_9_147_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62"); // Revolution
                }},
                new HashMap<>() {{
                    put("card", "9_147"); // Death Star II: Throne Room
                    put("power", "9_123"); // Emperor's Power
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarIIThroneRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Death Star II: Throne Room", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.DEATH_STAR_II);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarIIThroneRoomTakesEmperorsPowerIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("power"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take Emperor's Power into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("power"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("power"));
        scn.SkipToLSTurn();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("power"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void DeathStarIIThroneRoomImmuneToRevolution() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("card")));
    }
}
