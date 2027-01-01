package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.DrawDestinyEffect;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Imperial Domination (V), printed text of the slip: any destiny, two battle destiny at most, suspended. */
public class Card_1104_039_TextStates_Tests {
    @Test
    public void ImperialDominationPrintedTextTakesAnImperialDrawnForAnyDestinyIntoHandOncePerTurn() {
        for (String id : new String[]{"1104_39o", "1104_39"}) {
            var scn = scenario("D:domination=" + id, "D:bast=1_165", "D:tagge=1_178", "D:trooper=1_194", "L:x=1_28");
            var domination = scn.GetDSCard("domination");
            var bast = scn.GetDSCard("bast");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(domination);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
            scn.SkipToPhase(Phase.CONTROL);
            boolean original = id.endsWith("o");
            assertEquals(id, original, drawDestinyOutsideBattle(scn, domination, bast));
            if (original) {
                assertEquals(Zone.HAND, bast.getZone());
                assertFalse("once per turn", drawDestinyOutsideBattle(scn, domination, scn.GetDSCard("tagge")));
            }
            else
                assertEquals(Zone.USED_PILE, zone(bast));
        }
    }

    /** Dark Side draws destiny in its own phase; takes the drawn card into hand if Imperial Domination offers it. */
    private static boolean drawDestinyOutsideBattle(VirtualTableScenario scn, PhysicalCardImpl source, PhysicalCardImpl top) {
        again(scn, scn.DS);
        scn.MoveCardsToTopOfDSReserveDeck(top);
        scn.DSExecuteAdHocEffect(source, new DrawDestinyEffect(new TopLevelGameTextAction(source, source.getCardId()), scn.DS) {
            @Override
            protected void destinyDraws(SwccgGame game, List<PhysicalCard> destinyCardDraws, List<Float> destinyDrawValues, Float totalDestiny) {
            }
        });
        boolean taken = false;
        for (int i = 0; i < 30; ++i) {
            String player = scn.GetDecidingPlayer();
            if (offered(scn, player, source, "Take Imperial into hand")) {
                scn.DSUseCardAction(source, "Take Imperial into hand");
                taken = true;
            }
            else if (scn.GetAwaitingDecision(player).getText().startsWith("Choose Control action"))
                break;
            else
                scn.PlayerPass(player);
        }
        return taken;
    }

    @Test
    public void ImperialDominationPrintedTextLimitsBothPlayersToTwoBattleDestinyUnlessSuspended() {
        for (boolean suspended : new boolean[]{false, true}) {
            for (String id : new String[]{"1104_39o", "1104_39"}) {
                var scn = scenario("D:domination=" + id, "D:vader=1_168", "L:luke=1_19", "L:leia=1_17", "L:cantina=1_128");
                var site = scn.GetLSStartingLocation();
                scn.StartGame();
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("domination"));
                scn.MoveLocationToTable(scn.GetLSCard("cantina"));
                scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
                if (suspended) // two locations against one
                    scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("leia"));
                scn.ApplyAdHocModifier(new AddsBattleDestinyModifier(scn.GetDSCard("vader"), 3));
                scn.ApplyAdHocModifier(new AddsBattleDestinyModifier(scn.GetLSCard("luke"), 3));
                scn.SkipToPhase(Phase.BATTLE);
                scn.DSInitiateBattle(site);
                stepUntil(scn, () -> scn.AwaitingDSWeaponsSegmentActions());
                boolean limited = id.endsWith("o") && !suspended;
                assertEquals(id + " suspended: " + suspended, limited, scn.GetDSBattleDestinyLimit() == 2);
                assertEquals(id + " suspended: " + suspended, limited, scn.GetLSBattleDestinyLimit() == 2);
            }
        }
    }

    @Test
    public void ImperialDominationPrintedTextIsPlacedInLostPileWithAnyNonImperialStarship() {
        for (String id : new String[]{"1104_39o", "1104_39"}) {
            // A Trade Federation starship is neither Imperial nor Independent
            var scn = scenario("D:domination=" + id, "D:ship=12_185", "D:tatooine=1_289", "L:x=1_28");
            var domination = scn.GetDSCard("domination");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(domination);
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("ship"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(id, id.endsWith("o") ? Zone.LOST_PILE : Zone.SIDE_OF_TABLE, zone(domination));
        }
    }
}
