package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertTrue;

public class Card_200_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leesub", "200_17");
                }},
                new HashMap<>() {{
                    put("interrupt", "1_249");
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
    public void LeesubSirlnStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leesub").getBlueprint();

        assertEquals("Leesub Sirln", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Species.QIRAASH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    /** Leesub names a card type while an Interrupt is on top of Dark Side's Reserve Deck. */
    private VirtualTableScenario NameCardType(CardType type) {
        var scn = GetScenario();
        var leesub = scn.GetLSCard("leesub");
        var interrupt = scn.GetDSCard("interrupt");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, leesub);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(interrupt);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(leesub, "Name a card type");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.LSChooseOption(type.getHumanReadable());
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.DSPass();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void LeesubSirlnMakesRevealedCardLostIfTypeMatches() {
        var scn = NameCardType(CardType.INTERRUPT);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("interrupt"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leesub")));
    }

    @Test
    public void LeesubSirlnMayMoveUnmatchedCardToUsedPile() {
        var scn = NameCardType(CardType.EFFECT);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("interrupt"));
    }

    @Test
    public void LeesubSirlnMayReplaceUnmatchedCard() {
        var scn = NameCardType(CardType.EFFECT);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("interrupt"), scn.GetTopOfDSReserveDeck());
    }

    @Test
    public void LeesubSirlnIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var leesub = scn.GetLSCard("leesub");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, leesub);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), leesub), scn.epsilon);
    }
}
