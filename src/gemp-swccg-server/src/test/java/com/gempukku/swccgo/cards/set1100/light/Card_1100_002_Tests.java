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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1100_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("starting", "13_5");
                    put("shield", "1100_2");
                }},
                new HashMap<>() {{
                    put("dsswindled", "11_91");
                }},
                10, 20,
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
    public void AimHighStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Aim High", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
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
    public void AimHighPlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetLSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    /** Dark Side plays You Swindled Me! and Light Side makes both players retrieve: Light Side 1 Force, Dark Side 3. */
    private void bothPlayersRetrieve(VirtualTableScenario scn, int dsForce, int dsLostCards) {
        var swindled = scn.GetDSCard("dsswindled");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToDSHand(swindled);
        scn.SkipToDSTurn(Phase.CONTROL);
        for (int i = 1; i <= dsLostCards; i++) {
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("filler-0" + i));
        }
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("filler-01"));
        scn.EnsureDSForcePile(dsForce);
        scn.DrainDSForcePileTo(dsForce);
        scn.DSPlayCard(swindled);
        scn.PassAllResponsesUntil("Choose effect");
        scn.LSChoose("Retrieve 1 Force");
    }

    @Test
    public void AimHighPlaysOnTableFromUnderAStartingEffect() {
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

    @Test
    public void AimHighOpponentUsesAsMuchForceAsTheyRetrieve() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 5, 5);
        scn.PassAllResponsesUntil("use 3 Force to proceed");
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
        // three cards came back, You Swindled Me! itself went to the Lost Pile
        assertEquals(lost - 3 + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void AimHighOpponentMayRefuseAndTheRetrievalIsCanceled() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 5, 5);
        scn.PassAllResponsesUntil("use 3 Force to proceed");
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void AimHighCancelsTheRetrievalWhenOpponentIsOneForceShort() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 2, 5);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount());
        assertEquals(6, scn.GetDSLostPileCount());
    }

    @Test
    public void AimHighChargesTheFullAmountEvenWithOneCardInTheLostPile() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 5, 1);
        scn.PassAllResponsesUntil("use 3 Force to proceed");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("dsswindled"));
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void AimHighDoesNotChargeYourOwnRetrieval() {
        var scn = GetScenario();
        bothPlayersRetrieve(scn, 5, 5);
        int force = scn.GetLSForcePileCount();
        scn.PassAllResponsesUntil("use 3 Force to proceed");
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetLSLostPileCount());
    }
}
