package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** General Solo (V): the first published text (200_13o, plays from Reserve Deck) against today's card (200_13, takes into hand and plays from hand). */
public class Card_200_013_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario battle(String id, String top) {
        var scn = table(cards("solo=" + id, "luke=1_19", "cocky=1_76", "alone=1_111", "sense=1_109"), cards("vader=1_168", "sense=1_267", "fear=1220_33"));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("solo"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        stepTo(scn, LS, Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(top));
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    private void start(VirtualTableScenario scn, boolean old) {
        scn.LSUseCardAction(scn.GetLSCard("solo"), old ? "Play an Interrupt from Reserve Deck" : "Take an Interrupt into hand from Reserve Deck and play it");
    }

    @Test
    public void GeneralSoloOriginalText() {
        var card = identity("200_13o", "Printed", "[Pilot] 3. During battle, may use 1 Force to play an Interrupt from your Reserve Deck (then place that card out of play). Once per turn, may [upload] a non-Interrupt card with 'door' in game text.",
                Icon.REBEL, Icon.ENDOR, Icon.PILOT, Icon.WARRIOR, Icon.VIRTUAL_SET_0);
        characterStats(card, 4, 4, 3, 8);
    }

    @Test
    public void GeneralSoloTakesInterruptIntoHandAndPlaysItFromHandTheOriginalPlaysItFromReserveDeck() {
        //test1: where it is played from; test2: it works; test3: out of play; test4: 1 Force; test5: once per battle
        for (String id : List.of("200_13o", "200_13")) {
            boolean old = id.endsWith("o");
            var scn = battle(id, "cocky");
            var cocky = scn.GetLSCard("cocky");
            int destiny = scn.GetLSBattleDestinyCount(), force = scn.GetLSForcePileCount(), hand = scn.GetLSHandCount();
            start(scn, old);
            pick(scn, LS, cocky);
            stepUntil(scn, () -> scn.gameState().getTopPlayCardState(null) != null);
            var from = scn.gameState().getTopPlayCardState(null).getPlayCardAction().getPlayingFromZone();
            assertEquals(!old, from == Zone.HAND); //test1
            settle(scn);
            assertEquals(destiny + 2, scn.GetLSBattleDestinyCount()); //test2
            assertInZone(Zone.OUT_OF_PLAY, cocky); //test3
            assertEquals(hand, scn.GetLSHandCount());
            assertEquals(1, force - scn.GetLSForcePileCount()); //test4
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("solo"), "Interrupt")); //test5
        }
    }

    @Test
    public void GeneralSoloMayTakeAnInterruptThatCannotBePlayedWhichIsThenPlacedOutOfPlay() {
        for (String id : List.of("200_13o", "200_13")) {
            boolean old = id.endsWith("o");
            var scn = battle(id, "alone"); // Solo Han: only if Han or your alien is defending alone
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("cocky"));
            int destiny = scn.GetLSBattleDestinyCount(), hand = scn.GetLSHandCount();
            start(scn, old);
            for (int i = 0; i < 20 && !mayChoose(scn, LS, scn.GetLSCard("cocky")); i++) step(scn);
            assertEquals(!old, mayChoose(scn, LS, scn.GetLSCard("alone")));
            if (old) continue;
            scn.LSChooseCard(scn.GetLSCard("alone"));
            settle(scn);
            assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("alone"));
            assertEquals(destiny, scn.GetLSBattleDestinyCount());
            assertEquals(hand, scn.GetLSHandCount());
        }
    }

    @Test
    public void GeneralSolosInterruptIsPlacedOutOfPlayEvenIfCanceled() {
        for (String id : List.of("200_13o", "200_13")) {
            var scn = battle(id, "cocky");
            scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
            int destiny = scn.GetLSBattleDestinyCount();
            start(scn, id.endsWith("o"));
            pick(scn, LS, scn.GetLSCard("cocky"));
            passUntil(scn, DS, scn.GetDSCard("sense"), "Draw destiny to cancel");
            scn.PrepareDSDestiny(1);
            scn.DSPlayCard(scn.GetDSCard("sense"));
            pick(scn, DS, scn.GetDSCard("vader"));
            settle(scn);
            assertEquals(destiny, scn.GetLSBattleDestinyCount());
            assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("cocky"));
        }
    }

    @Test
    public void GeneralSoloIsStoppedByCardsThatForbidTakingIntoHandFromReserveDeckTheOriginalIsNot() {
        for (String id : List.of("200_13o", "200_13")) {
            var scn = battle(id, "cocky");
            var flag = new com.gempukku.swccgo.logic.modifiers.SpecialFlagModifier(scn.GetDSCard("vader"), com.gempukku.swccgo.logic.modifiers.ModifierFlag.MAY_ONLY_TAKE_OR_DEPLOY_FROM_RESERVE_DURING_DEPLOY_PHASE);
            assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("solo"), "Reserve Deck"));
            scn.ApplyAdHocModifier(flag);
            scn.LSPass();
            scn.DSPass();
            stepUntil(scn, () -> !scn.IsActiveBattle());
            stepTo(scn, DS, Phase.CONTROL);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("solo"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            stepTo(scn, LS, Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
            assertEquals(id.endsWith("o"), offeredUntil(scn, LS, scn.GetLSCard("solo"), "Reserve Deck", () -> !scn.IsActiveBattle() || scn.IsReachedDamageSegment()));
        }
    }
}
