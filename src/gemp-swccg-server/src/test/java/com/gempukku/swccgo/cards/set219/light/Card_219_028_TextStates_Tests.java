package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Artoo (V) (219_28): older texts.  */
public class Card_219_028_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start() {
        var scn = game(cards("artoo", "219_28o", "threepio", "1_5", "luke", "1_19", "anakin", "200_2", "han", "1_11", "aggression", "200_35", "plan", "13_8"),
                cards("crew", "1_266", "vader", "1_168", "top", "1_302", "deep", "1_301"));
        scn.StartGame();
        return scn;
    }

    @Test
    public void ArtooPrintedText() {
        var artoo = start().GetLSCard("artoo");
        assertTextState(artoo, "219_28", "Printed", LocalDate.of(2022, 8, 10));
        assertGameText("Once per game, may use 1 Force to shuffle opponent's Reserve Deck or place opponent's just-played Interrupt out of play. If in battle with Anakin or Luke, may draw one destiny and subtract that amount from opponent's attrition.", artoo);
        assertEquals(6, artoo.getBlueprint().getAlternateDestiny(), 0);
    }

    @Test
    public void ArtooPrintedShufflesReserveDeckOrPlacesInterruptOutOfPlayButNotBothInAGame() {
        var scn = start();
        var artoo = scn.GetLSCard("artoo");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), artoo);
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        ready(scn, LS, Phase.CONTROL, 3);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(artoo, "Shuffle opponent's Reserve Deck");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(artoo, "Shuffle"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        assertFalse(offeredBefore(scn, LS, artoo, "out of play", () -> !scn.GetCurrentDecision().getText().contains("ptional")));
    }

    @Test
    public void ArtooPrintedPlacesInterruptOutOfPlay() {
        var scn = start();
        var artoo = scn.GetLSCard("artoo");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), artoo);
        scn.MoveCardsToDSHand(scn.GetDSCard("crew"));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        scn.LSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("crew"));
        useWhenOffered(scn, LS, artoo, "out of play");
        stepUntil(scn, () -> scn.GetDSCard("crew").getZone() == Zone.OUT_OF_PLAY);
    }

    @Test
    public void ArtooPrintedDrawsDestinyToSubtractFromOpponentsAttritionWithAnakinOrLukeOnly() {
        for (String companion : List.of("luke", "anakin", "threepio")) {
            var scn = start();
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("artoo"), scn.GetLSCard("han"), scn.GetLSCard(companion), scn.GetDSCard("vader"));
            ready(scn, DS, Phase.BATTLE, 3);
            scn.DSInitiateBattle(site);
            scn.PrepareDSDestiny(6);
            scn.PrepareLSDestiny(3);
            boolean offered = offeredBefore(scn, LS, scn.GetLSCard("artoo"), "Reduce opponent's attrition", () -> !scn.IsActiveBattle() || scn.IsReachedDamageSegment());
            assertEquals(!companion.equals("threepio"), offered);
            if (offered) {
                // each draw of destiny here comes from the prepared Reserve Deck
                int before = (int) scn.gameState().getBattleState().getAttritionTotal(scn.game(), LS);
                scn.PrepareLSDestiny(3);
                scn.LSUseCardAction(scn.GetLSCard("artoo"), "Reduce opponent's attrition");
                scn.PassDestinyDrawResponses();
                for (int i = 0; i < 20 && (int) scn.gameState().getBattleState().getAttritionTotal(scn.game(), LS) == before; i++) step(scn);
                assertEquals(before - 3, (int) scn.gameState().getBattleState().getAttritionTotal(scn.game(), LS));
            }
        }
    }

    @Test
    public void ArtooPrintedDoesNotPlayADefensiveShield() {
        var scn = start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("aggression"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("aggression"), scn.GetLSCard("plan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("artoo"));
        ready(scn, LS, Phase.DEPLOY, 3);
        scn.LSDeployCard(scn.GetLSCard("artoo"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        assertFalse(offeredBefore(scn, LS, scn.GetLSCard("artoo"), "Shield", scn::AwaitingDSDeployPhaseActions));
    }
}
