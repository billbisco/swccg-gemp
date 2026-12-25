package com.gempukku.swccgo.cards.set222.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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
import static org.junit.Assert.assertTrue;

/** Twilight Is Upon Me (V) */
public class Card_222_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "222_28");
                    put("destiny", "221_66");
                    put("bay327", "1_124");
                    put("bay94", "1_129");
                    put("backdoor", "8_69");
                    put("landing", "8_77");
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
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
    public void TwilightIsUponMeVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Twilight Is Upon Me", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TwilightIsUponMeVDeploysOnlyIfHisDestinyOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("destiny"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
    }

    @Test
    public void TwilightIsUponMeVSetsPersonalForceGenerationToTwo() {
        var scn = GetScenario();
        scn.StartGame();
        float before = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.game().getGameState(), scn.LS);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        assertEquals(before + 1, scn.game().getModifiersQuerying().getTotalForceGeneration(scn.game().getGameState(), scn.LS), scn.epsilon);
    }

    @Test
    public void TwilightIsUponMeVDeploysMobileDockingBayFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("bay327"), scn.GetLSCard("bay94"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("bay327"), scn.GetLSCard("bay94"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("bay327"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("bay327"));
    }

    /** Light Side's total power in a battle at the Marketplace of Luke and a stormtrooper while it occupies this many Endor battlegrounds. */
    private int GetPower(int occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("backdoor"));
        scn.MoveLocationToTable(scn.GetLSCard("landing"));
        if (occupied > 0)
            scn.MoveCardsToLocation(scn.GetLSCard("backdoor"), scn.GetLSCard("leia"));
        if (occupied > 1)
            scn.MoveCardsToLocation(scn.GetLSCard("landing"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetLSTotalPower();
    }

    @Test
    public void TwilightIsUponMeVAddsOneToTotalPowerForEachEndorBattlegroundOccupied() {
        int none = GetPower(0);
        assertEquals(none + 1, GetPower(1));
        assertEquals(none + 2, GetPower(2));
    }
}
