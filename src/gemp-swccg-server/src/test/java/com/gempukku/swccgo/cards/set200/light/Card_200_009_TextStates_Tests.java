package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.settle;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.onTable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Daughter Of Skywalker (V): original text (2018). */
public class Card_200_009_TextStates_Tests {
    @Test
    public void DaughterOfSkywalkerOriginalTextAndStats() {
        var card = info("200_9o", "Printed", LocalDate.of(2018, 7, 8),
                "If in hand, may place her under Reserve Deck. May be targeted instead of Luke by Mind What You Have Learned (that card then targets Leia instead of Luke for remainder of game). May [download] Reflection. Immune to attrition < 4.");
        assertEquals(5, card.getDeployCost(), 0.001);
        assertEquals(4, card.getPower(), 0.001);
        assertEquals(5, card.getAbility(), 0.001);
        assertEquals(8, card.getForfeit(), 0.001);
        assertEquals(1, card.getIconCount(Icon.PILOT));
    }

    @Test
    public void DaughterOfSkywalkerInHandMayBePlacedUnderReserveDeck() {
        var scn = scenario("L:leia=200_9o", "D:x=1_194");
        var leia = scn.GetLSCard("leia");
        scn.StartGame();
        scn.MoveCardsToLSHand(leia);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(leia, "Place under Reserve Deck"));
        scn.LSUseCardAction(leia, "Place under Reserve Deck");
        settle(scn);
        assertEquals(Zone.RESERVE_DECK, leia.getZone());
        var deck = scn.GetLSReserveDeck();
        assertEquals(leia, deck.get(deck.size() - 1));
    }

    @Test
    public void DaughterOfSkywalkerDeploysReflectionAndHasNoCurrentText() {
        var scn = scenario("L:leia=200_9o", "L:reflection=4_33", "D:trooper=1_194");
        var leia = scn.GetLSCard("leia");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, leia, scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(leia, "Deploy Reflection"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("reflection"));
        scn.LSUseCardAction(leia, "Deploy Reflection");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("reflection"));
        settle(scn);
        assertTrue(scn.IsAttachedTo(leia, scn.GetLSCard("reflection")));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertFalse(scn.LSCardActionAvailable(leia, "Target opponent's character"));
    }

    @Test
    public void DaughterOfSkywalkerMakesMindWhatYouHaveLearnedTargetLeia() {
        for (String id : new String[]{"200_9o", "200_9"}) {
            var scn = scenario("L:leia=" + id, "D:x=1_194");
            var leia = scn.GetLSCard("leia");
            scn.StartGame();
            var mind = onTable(scn, scn.LS, "7_138");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
            scn.SkipToLSTurn(Phase.CONTROL);
            boolean original = id.endsWith("o");
            assertEquals(id, original, offered(scn, scn.LS, leia, "Make Mind What You Have Learned target Leia"));
            if (original) {
                scn.LSUseCardAction(leia, "Make Mind What You Have Learned target Leia");
                settle(scn);
                assertTrue(scn.game().getModifiersQuerying().hasGameTextModification(scn.gameState(), mind,
                        ModifyGameTextType.MIND_WHAT_YOU_HAVE_LEARNED_SAVE_YOU_IT_CAN__TARGETS_LEIA_INSTEAD_OF_LUKE));
            }
        }
    }
}
