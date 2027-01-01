package com.gempukku.swccgo.cards.set5.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sonic Bombardment */
public class Card_5_155_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "1_30");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "5_155");
                    put("corridor", "1_284");
                    put("dungeon", "6_164");
                    put("chamber", "5_166");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SonicBombardmentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sonic Bombardment", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SonicBombardmentUsedTakesPrisonIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("corridor"), scn.GetDSCard("dungeon"), scn.GetDSCard("chamber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("corridor"), scn.GetDSCard("dungeon"), scn.GetDSCard("chamber"));
        scn.DSPlayCard(scn.GetDSCard("card"), "prison");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("dungeon"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("dungeon"));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
    }

    /** Sonic Bombardment is in hand while a stormtrooper escorts this captive at the prison or elsewhere. */
    private VirtualTableScenario GetCaptive(String captive, boolean atPrison) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToLocation(atPrison ? scn.GetDSCard("corridor") : scn.GetDSStartingLocation(), scn.GetDSFiller(1), scn.GetLSCard(captive));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard(captive));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void SonicBombardmentLostMakesOpponentLoseThreeForceForAlienCaptiveAtPrison() {
        var scn = GetCaptive("chewie", true);
        scn.DSPlayCard(scn.GetDSCard("card"), "lose 3 Force");
        scn.DSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(3, scn.GetLSLostPileCount());
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
    }

    @Test
    public void SonicBombardmentLostNeedsAlienCaptiveAtPrison() {
        assertFalse(GetCaptive("luke", true).DSActionAvailable("lose 3 Force"));
        assertFalse(GetCaptive("chewie", false).DSActionAvailable("lose 3 Force"));
    }
}
