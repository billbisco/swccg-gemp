package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1104_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("forest", "8_69");
                }},
                new HashMap<>() {{
                    put("darkTime", "1104_26");
                    put("cave", "3_150");
                    put("endor", "8_157");
                    put("hoth", "3_143");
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
    public void ADarkTimeForTheRebellionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("darkTime").getBlueprint();

        assertEquals("A Dark Time For The Rebellion", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ADarkTimeForTheRebellionTakesACaveIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var darkTime = scn.GetDSCard("darkTime");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        scn.MoveCardsToDSHand(darkTime);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(cave);
        assertTrue(scn.DSCardPlayAvailable(darkTime, "Take a cave into hand from Reserve Deck"));
        scn.DSPlayCard(darkTime, "Take a cave into hand from Reserve Deck");
        for (int i = 0; i < 20; i++) {
            if (cave.getZone() == Zone.HAND
                    && (darkTime.getZone() == Zone.USED_PILE || darkTime.getZone() == Zone.TOP_OF_USED_PILE || darkTime.getZone() == Zone.VOID)) {
                break;
            }
            if (scn.DSHasCardChoiceAvailable(cave)) {
                scn.DSChooseCard(cave);
                continue;
            }
            scn.PassAllResponses();
        }
        assertEquals(Zone.HAND, cave.getZone());
        assertTrue(darkTime.getZone() == Zone.USED_PILE || darkTime.getZone() == Zone.TOP_OF_USED_PILE || darkTime.getZone() == Zone.VOID);
    }

    @Test
    public void ADarkTimeForTheRebellionDeploysLocationRelatedToPlanetSiteJustDeployedByOpponent() {
        var scn = GetScenario();
        var forest = scn.GetLSCard("forest");
        var darkTime = scn.GetDSCard("darkTime");
        var endor = scn.GetDSCard("endor");
        var hoth = scn.GetDSCard("hoth");

        scn.StartGame();
        scn.MoveCardsToDSHand(darkTime);
        scn.MoveCardsToLSHand(forest);
        scn.MoveCardsToBottomOfDSReserveDeck(endor, hoth);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(forest);
        scn.DSPlayCard(darkTime, "Deploy a related location");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(endor);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, endor);
    }
}
