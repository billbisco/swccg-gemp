package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("drawn", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("want", "1230_42");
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
    public void YouWantThisDontYouStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("want").getBlueprint();
        assertEquals("You Want This, Don't You?", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void YouWantThisDontYouIsImmuneToControl() {
        var scn = GetScenario();
        var want = scn.GetDSCard("want");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(want);
        assertTrue(want.getBlueprint().isImmuneToCardTitle(Title.Control));
    }

    /** Passes responses until Dark may play the Effect; false if the battle's destiny draws end without that. */
    private boolean mayPlayDuringDraws(VirtualTableScenario scn) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.DSDecisionAvailable("response") && scn.DSCardPlayAvailable(scn.GetDSCard("want"))); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSDecisionAvailable("response") && scn.DSCardPlayAvailable(scn.GetDSCard("want"));
    }

    /** A battle where only the given side has ability to draw battle destiny, up to the choice to draw. */
    private VirtualTableScenario battle(boolean lightDraws) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (lightDraws) {
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        } else {
            scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("want"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        return scn;
    }

    @Test
    public void YouWantThisDontYouStacksTheCardOpponentJustDrewForDestiny() {
        var scn = battle(true);
        var want = scn.GetDSCard("want");
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("drawn"));
        scn.LSChooseYes();
        assertTrue(mayPlayDuringDraws(scn));
        scn.DSPlayCard(want);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, want);
        assertTrue(scn.IsStackedOn(want, scn.GetLSCard("drawn")));
        assertEquals(Zone.STACKED, scn.GetLSCard("drawn").getZone());
    }

    @Test
    public void YouWantThisDontYouDoesNotRespondToYourOwnDestiny() {
        var scn = battle(false);
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSChooseYes();
        assertFalse(mayPlayDuringDraws(scn));
    }

    private VirtualTableScenario onTableWithAStackedCard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("want"));
        scn.StackCardsOn(scn.GetDSCard("want"), scn.GetLSCard("drawn"));
        return scn;
    }

    @Test
    public void YouWantThisDontYouOpponentMayLoseThreeForceToTakeTheCardIntoHand() {
        var scn = onTableWithAStackedCard();
        var want = scn.GetDSCard("want");
        scn.SkipToLSTurn();
        //losing Force does not need Force to use
        assertEquals(0, scn.GetLSForcePileCount());
        int before = scn.GetLSLostPileCount();
        scn.LSUseCardAction(want, "Lose 3 Force");
        scn.PassAllResponsesUntil("Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(before + 3, scn.GetLSLostPileCount());
        assertInHand(scn.GetLSCard("drawn"));
        assertTrue(scn.GetDSUsedPile().contains(want));
    }

    @Test
    public void YouWantThisDontYouYouMayNotTakeTheCard() {
        var scn = onTableWithAStackedCard();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("want")));
    }
}
