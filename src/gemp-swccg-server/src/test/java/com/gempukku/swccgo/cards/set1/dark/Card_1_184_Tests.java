package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_184_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("labria", "1_184");
                    put("tie", "1_304");
                    put("atst", "3_156");
                    put("vader", "1_168");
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
    public void LabriaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("labria").getBlueprint();

        assertEquals("Labria", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.DEVARONIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Reveal(String top) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("labria"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"), scn.GetDSCard(top));
        scn.DSUseCardAction(scn.GetDSCard("labria"));
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void LabriaMakesRevealedVehicleOrStarshipLost() {
        for (String top : new String[]{"tie", "atst"}) {
            var scn = Reveal(top);
            assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard(top));
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("labria")));
        }
    }

    @Test
    public void LabriaReturnsOtherRevealedCardToTopOfReserveDeckForcePileOrUsedPile() {
        for (Zone zone : new Zone[]{Zone.RESERVE_DECK, Zone.FORCE_PILE, Zone.USED_PILE}) {
            var scn = Reveal("vader");
            scn.DSChooseOption(zone.getHumanReadable());
            scn.PassAllResponses();
            var top = zone == Zone.RESERVE_DECK ? scn.GetTopOfDSReserveDeck() : zone == Zone.FORCE_PILE ? scn.GetTopOfDSForcePile() : scn.GetTopOfDSUsedPile();
            assertEquals(scn.GetDSCard("vader"), top);
        }
    }
}
