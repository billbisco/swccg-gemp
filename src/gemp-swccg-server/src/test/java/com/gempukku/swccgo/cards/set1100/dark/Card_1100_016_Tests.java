package com.gempukku.swccgo.cards.set1100.dark;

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

public class Card_1100_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("win", "11_32");
                }},
                new HashMap<>() {{
                    put("shield", "1100_16");
                    put("starting", "13_69");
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
    public void SecretPlansStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Secret Plans", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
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
    public void SecretPlansPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** Light Side plays Either Way, You Win and Dark Side makes both players retrieve: Dark Side 1 Force, Light Side 3. */
    private void bothPlayersRetrieve(VirtualTableScenario scn, int lsForce, int lsLostCards) {
        var win = scn.GetLSCard("win");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLSHand(win);
        scn.SkipToLSTurn(Phase.CONTROL);
        for (int i = 1; i <= lsLostCards; i++) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("filler-0" + i));
        }
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("filler-01"));
        scn.EnsureLSForcePile(lsForce);
        scn.DrainLSForcePileTo(lsForce);
        scn.LSPlayCard(win);
        scn.PassAllResponsesUntil("Choose effect");
        scn.DSChoose("etrieve 1 Force");
    }

    @Test
    public void SecretPlansPlaysOnTableFromUnderAStartingEffect() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");
        var starting = scn.GetDSCard("starting");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(starting);
        scn.StackCardsOn(starting, shield);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DrainDSForcePileTo(0);
        scn.DSUseCardAction(starting, "Defensive Shield");
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void SecretPlansOpponentUsesAsMuchForceAsTheyRetrieve() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 5, 5);
        scn.PassAllResponsesUntil("use 3 Force to proceed");
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        // three cards came back, Either Way, You Win itself went to the Lost Pile
        assertEquals(lost - 3 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void SecretPlansOpponentMayRefuseAndTheRetrievalIsCanceled() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 5, 5);
        scn.PassAllResponsesUntil("use 3 Force to proceed");
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void SecretPlansCancelsTheRetrievalWhenOpponentIsOneForceShort() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 2, 5);
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSForcePileCount());
        assertEquals(6, scn.GetLSLostPileCount());
    }

    @Test
    public void SecretPlansChargesTheFullAmountEvenWithOneCardInTheLostPile() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 5, 1);
        scn.PassAllResponsesUntil("use 3 Force to proceed");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("win"));
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void SecretPlansDoesNotChargeYourOwnRetrieval() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 5, 5);
        int force = scn.GetDSForcePileCount();
        scn.PassAllResponsesUntil("use 3 Force to proceed");
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetDSLostPileCount());
    }
}
