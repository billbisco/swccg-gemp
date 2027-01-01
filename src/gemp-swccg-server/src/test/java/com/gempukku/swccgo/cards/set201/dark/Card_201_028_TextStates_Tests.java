package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Despair (V): the first published text (201_28o) and its first errata (201_28o1) against today's card (201_28). */
public class Card_201_028_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("luke=1_19", "leia=1_17", "trooper=1_28"), cards("despair=" + (id == null ? "201_28" : id), "prize=10_42", "boba=5_91", "vader=1_168", "chamber=6_162", "scum=6_149", "tower=5_172", "storm=1_194"));
        if (id != null) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("despair"));
        return scn;
    }

    @Test
    public void DespairOlderTexts() {
        identity("201_28o", "Printed", "Deploy on table. Opponent's characters deploy +1 to same site as Jabba's Prize. When you capture a character, opponent loses 1 Force. Your Force drains at same battleground site as Jabba's Prize are +1. My Favorite Decoration may not be placed out of play. [Immune to Alter.]",
                Icon.EFFECT, Icon.CLOUD_CITY, Icon.VIRTUAL_SET_1);
        identity("201_28o1", "PC-E1", "Deploy on table. My Favorite Decoration may not be placed out of play. At same site as Jabba's Prize, opponent's characters deploy +1 and your Force drains are +1. While Jabba's Prize with Scum And Villainy, your total power in all battles is +3. [Immune to Alter.]",
                Icon.EFFECT, Icon.CLOUD_CITY, Icon.VIRTUAL_SET_1);
    }

    @Test
    public void DespairOlderTextsWorkAtTheSiteOfJabbasPrize() {
        //test1: deploy +1; test2: Force drain +1 at a battleground; test3: at Security Tower (no battleground) only the first errata
        for (String id : List.of("201_28o", "201_28o1")) {
            for (boolean battleground : new boolean[]{true, false}) {
                var plain = start(null);
                var scn = start(id);
                for (var each : List.of(plain, scn)) {
                    each.MoveLocationToTable(each.GetDSCard("tower"));
                    each.MoveCardsToLocation(battleground ? each.GetDSStartingLocation() : each.GetDSCard("tower"), each.GetDSCard("prize"));
                }
                var site = battleground ? scn.GetDSStartingLocation() : scn.GetDSCard("tower");
                var plainSite = battleground ? plain.GetDSStartingLocation() : plain.GetDSCard("tower");
                assertEquals(3 + 1, deployCost(scn, scn.GetLSCard("luke"), site), E); //test1
                assertEquals(3, deployCost(scn, scn.GetLSCard("luke"), scn.GetLSStartingLocation()), E);
                int bonus = battleground || id.endsWith("o1") ? 1 : 0;
                assertEquals(drain(plain, plainSite, DS) + bonus, drain(scn, site, DS), E); //test2 //test3
            }
        }
    }

    private int lostToCapture(String id) {
        var scn = start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetLSCard("luke"));
        stepTo(scn, DS, Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        var action = new com.gempukku.swccgo.logic.actions.TopLevelGameTextAction(scn.GetDSCard("boba"), DS, scn.GetDSCard("boba").getCardId());
        action.appendEffect(new com.gempukku.swccgo.logic.effects.CaptureCharacterOnTableEffect(action, scn.GetLSCard("luke")));
        scn.carryOutEffectInPhaseActionByPlayer(DS, action);
        for (int i = 0; i < 40 && !scn.GetLSCard("luke").isCaptive(); i++) {
            if (scn.DSCaptureDecisionAvailable()) scn.DSChooseSeizeCaptive();
            else step(scn);
        }
        assertTrue(scn.GetLSCard("luke").isCaptive());
        settle(scn);
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void DespairOriginalMakesOpponentLoseOneForceWhenYouCaptureACharacter() {
        assertEquals(1, lostToCapture("201_28o"));
        assertEquals(0, lostToCapture("201_28o1"));
        assertEquals(0, lostToCapture("201_28"));
    }

    private int power(String id) {
        var scn = start(id);
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("scum"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("prize"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        return scn.GetDSTotalPower();
    }

    @Test
    public void DespairFirstErrataAddsThreeToTotalPowerWithScumAndVillainyTheOriginalDoesNot() {
        assertEquals(6, power("201_28o"));
        assertEquals(6 + 3, power("201_28o1"));
    }

    @Test
    public void DespairTodayCountsAnyFrozenCaptiveTheOlderTextsOnlyJabbasPrize() {
        for (String id : List.of("201_28o", "201_28o1", "201_28")) {
            var plain = start(null);
            var scn = start(id);
            for (var each : List.of(plain, scn)) {
                each.MoveCardsToLocation(each.GetDSStartingLocation(), each.GetDSCard("boba"), each.GetLSCard("luke"));
                each.CaptureCardWith(each.GetDSCard("boba"), each.GetLSCard("luke"));
                each.FreezeCard(each.GetLSCard("luke"));
            }
            assertEquals(drain(plain, plain.GetDSStartingLocation(), DS) + (id.equals("201_28") ? 1 : 0), drain(scn, scn.GetDSStartingLocation(), DS), E);
        }
    }
}
