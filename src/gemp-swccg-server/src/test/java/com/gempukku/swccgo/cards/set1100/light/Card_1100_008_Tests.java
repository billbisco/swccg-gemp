package com.gempukku.swccgo.cards.set1100.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1100_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "1100_8");
                    put("starting", "13_5");
                }},
                new HashMap<>() {{
                    put("crew", "1_266");
                    put("insert", "4_114");
                    put("trooper", "1_194");
                    put("swindled", "11_91");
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
    public void YourInsightServesYouWellStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Your Insight Serves You Well", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void YourInsightServesYouWellPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void YourInsightServesYouWellPlaysOnTableFromUnderAStartingEffectForFree() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");
        var starting = scn.GetLSCard("starting");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(starting);
        scn.StackCardsOn(starting, shield);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSUseCardAction(starting, "Defensive Shield");
        scn.LSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    private void opponentInserts(VirtualTableScenario scn, boolean withShield) {
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("insert"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("insert"));
        scn.PassAllResponses();
    }

    @Test
    public void YourInsightServesYouWellCancelsAnInsertCardWhenInserted() {
        var scn = GetScenario();
        opponentInserts(scn, true);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("insert"));
    }

    @Test
    public void YourInsightServesYouWellCancelsAnInsertCardWhenRevealed() {
        var scn = GetScenario();
        insertCardReachesTop(scn, true);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("insert")));
        assertEquals(0, scn.GetLSLostPileCount());
    }

    private void opponentPlaysScanningCrew(VirtualTableScenario scn, boolean withShield) {
        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        }
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DSPlayCard(scn.GetDSCard("crew"));
    }

    @Test
    public void YourInsightServesYouWellCancelsScanningCrew() {
        var scn = GetScenario();
        opponentPlaysScanningCrew(scn, true);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("crew"));
        assertInHand(scn.GetLSFiller(1));
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    /** 3,720 To 1 reaches the top of your Reserve Deck while only opponent has a character on table. */
    private void insertCardReachesTop(VirtualTableScenario scn, boolean withShield) {
        var insert = scn.GetDSCard("insert");

        scn.StartGame();
        if (withShield) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(insert);
        insert.setInserted(true);
        scn.LSPass();
        scn.DSPass();
    }

    @Test
    public void YourInsightServesYouWellRevealedInsertCardWorksWithoutTheShield() {
        var scn = GetScenario();
        insertCardReachesTop(scn, false);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void YourInsightServesYouWellDoesNotCancelOtherInterrupts() {
        var scn = GetScenario();
        var other = scn.GetDSCard("swindled");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToDSHand(other);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(other);
        scn.PassAllResponsesUntil("Choose effect");
    }
}
