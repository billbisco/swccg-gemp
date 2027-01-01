package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.cards.textstates.TextStateScenarios;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.actions.TriggerAction;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.game.AbstractActionProxy;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of WED-1016 'Techie' Droid (3_24o; docs/legacy-versions.md "Text states").
 * As printed it does not cover related cloud sectors (added by the errata).
 */
public class Card_3_024_TextStates_Tests extends TextStateTestBase {
    @Test
    public void WED1016TechieDroidPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of("card", "3_24o"), Map.of());
        var card = scn.GetLSCard("card");
        assertTextState(card, "3_24", "Printed",
                "While at an exterior planet site or docking bay, once per turn may lose 1 Force to cause a 'hit' starship or vehicle at same or adjacent site or related system to go to your Used Pile rather than your Lost Pile.",
                LocalDate.of(1996, 11, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(3, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(0, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    /** WED-1016 is at a Bespin docking bay; Light Side forfeits a 'hit' X-wing at the Bespin system or at a related cloud sector. */
    private static VirtualTableScenario xwingForfeited(String id, boolean atSector) {
        var scn = ground(Map.of("techie", id, "xwing", "1_144", "bespin", "5_76", "clouds", "5_85", "bay", "5_83", "pilot", "1_27"), Map.of("destroyer", "1_301", "tie", "1_300", "tie2", "1_303", "tiePilot", "1_180", "tiePilot2", "1_180"));
        var place = scn.GetLSCard(atSector ? "clouds" : "bespin");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("clouds"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("techie"));
        scn.MoveCardsToLocation(place, xwing, scn.GetDSCard("tie"), scn.GetDSCard("tie2"));
        scn.BoardAsPilot(xwing, scn.GetLSCard("pilot"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("tiePilot"));
        scn.ApplyAdHocModifier(new PowerModifier(scn.GetDSCard("tie"), scn.GetDSCard("tie"), 8));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(place);
        xwing.setHit(true);
        scn.SkipToDamageSegment(false);
        passResponsesUntil(scn, scn::AwaitingLSBattleDamagePayment);
        scn.LSChooseCard(xwing);
        scn.LSChooseYes();
        return scn;
    }

    private static boolean maySave(VirtualTableScenario scn) {
        return passResponsesUntil(scn, () -> lightMay(scn, scn.GetLSCard("techie"), "Used Pile"));
    }

    @Test
    public void TechieDroidPrintedCoversTheRelatedSystemButNotACloudSector() {
        assertTrue(maySave(xwingForfeited("3_24o", false)));
        assertFalse(maySave(xwingForfeited("3_24o", true)));
        assertTrue(maySave(xwingForfeited("3_24", true)));
    }

    @Test
    public void TechieDroidDecipherErrataTextIsCorrect() {
        var scn = ground(Map.of("card", "3_24d", "bare", "3_24"), Map.of());
        assertTextState(scn.GetLSCard("card"), "3_24", "D-E1",
                "While at an exterior planet site or docking bay, once per turn may lose 1 Force to place a 'hit' starship or vehicle at same site, adjacent site, related system or related cloud sector in Used Pile instead of Lost Pile.",
                LocalDate.of(1998, 11, 1), LocalDate.of(2020, 11, 25));
        assertEquals("While at an exterior planet site or docking bay, once per turn may lose 1 Force to place a 'hit' starship or vehicle at same site, adjacent site, related system or related cloud sector in Used Pile instead of Lost Pile when forfeited.",
                scn.GetLSCard("bare").getBlueprint().getGameText());
        assertTrue(maySave(xwingForfeited("3_24d", true)));
    }

    /** A 'hit' X-wing is lost without being forfeited (by an added test action); may the droid save it? */
    private static boolean maySaveLostXwing(String id) {
        var scn = ground(Map.of("techie", id, "xwing", "1_144", "bespin", "5_76", "bay", "5_83", "pilot", "1_27"), Map.of());
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("techie"));
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("pilot"));
        scn.SkipToLSTurn(Phase.CONTROL);
        xwing.setHit(true);
        scn.ApplyAdHocAction(new AbstractActionProxy() {
            @Override
            public List<TriggerAction> getRequiredAfterTriggers(SwccgGame game, EffectResult effectResult) {
                if (!TriggerConditions.isStartOfYourPhase(game, effectResult, Phase.DEPLOY, VirtualTableScenario.LS)) {
                    return null;
                }
                var action = new RequiredGameTextTriggerAction(xwing, xwing.getCardId());
                action.setText("Lose the X-wing");
                action.appendEffect(new LoseCardFromTableEffect(action, xwing));
                return List.of(action);
            }
        });
        boolean offered = TextStateScenarios.offeredBefore(scn, VirtualTableScenario.LS, scn.GetLSCard("techie"), "Used Pile", () -> lost(xwing));
        assertTrue(offered || lost(xwing));
        return offered;
    }

    @Test
    public void TechieDroidSavesOnlyAForfeitedStarshipButTheOlderTextsAnyLostOne() {
        assertFalse(maySaveLostXwing("3_24"));
        assertTrue(maySaveLostXwing("3_24o"));
        assertTrue(maySaveLostXwing("3_24d"));
    }
}
