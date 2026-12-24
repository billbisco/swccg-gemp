package com.gempukku.swccgo.cards.set220.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Zuckuss (V): the first published text (220_5o) against today's card (220_5). */
public class Card_220_005_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario battle(String id, boolean lom, int light, int dark) {
        var scn = table(cards("luke=1_19"), cards("zuckuss=" + id, "lom=109_6", "storm=1_194"));
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("zuckuss"), scn.GetDSCard("storm"), scn.GetLSCard("luke"));
        if (lom) scn.MoveCardsToLocation(site, scn.GetDSCard("lom"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 2; i++) { scn.PrepareLSDestiny(light); scn.PrepareDSDestiny(dark); }
        return scn;
    }

    @Test
    public void ZuckussOriginalTextAndStats() {
        var card = identity("220_5o", "Printed", "[Pilot] 2. Power and defense value +2 with 4-LOM. Once during battle, if opponent just drew weapon or battle destiny, may draw destiny; reset opponent's destiny number to your drawn destiny number. Immune to attrition < 3.",
                Icon.ALIEN, Icon.DAGOBAH, Icon.PILOT, Icon.WARRIOR, Icon.VIRTUAL_SET_20);
        characterStats(card, 3, 3, 4, 4);
    }

    @Test
    public void ZuckussOriginalIsPowerAndDefenseValuePlusTwoWith4LOM() {
        for (String id : new String[]{"220_5o", "220_5"}) {
            boolean old = id.endsWith("o");
            var scn = battle(id, true, 1, 1);
            assertEquals(old ? 5 : 3, scn.GetPower(scn.GetDSCard("zuckuss")));
            assertEquals(old ? 6 : 4, scn.GetDefense(scn.GetDSCard("zuckuss")));
            scn = battle(id, false, 1, 1);
            assertEquals(3, scn.GetPower(scn.GetDSCard("zuckuss")));
            assertEquals(4, scn.GetDefense(scn.GetDSCard("zuckuss")));
            assertEquals(old ? 3 : 2, immunity(scn, scn.GetDSCard("zuckuss")), E);
        }
    }

    @Test
    public void ZuckussOriginalResetsOpponentsBattleDestinyToHisDrawnDestinyOnceDuringBattle() {
        //test1: 5 becomes 2; test2: declined it stays 5; test3: once
        for (boolean reset : new boolean[]{true, false}) {
            var scn = battle("220_5o", false, 5, 2);
            passUntil(scn, DS, scn.GetDSCard("zuckuss"), "Draw destiny and reset");
            if (reset) scn.DSUseCardAction(scn.GetDSCard("zuckuss"), "Draw destiny and reset");
            assertEquals(reset ? 2 : 5, battleDestiny(scn, LS)); //test1 //test2
            if (reset) refuse(offeredUntil(scn, DS, scn.GetDSCard("zuckuss"), "Draw destiny and reset", () -> !scn.IsActiveBattle())); //test3
        }
    }

    @Test
    public void ZuckussOriginalDoesNotUseTopCardOfOpponentsLostPile() {
        var scn = battle("220_5o", false, 5, 2);
        refuse(offeredUntil(scn, DS, scn.GetDSCard("zuckuss"), "Reset destiny", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle()));
        var bare = battle("220_5", false, 5, 2);
        bare.MoveCardsToTopOfLSLostPile(bare.GetLSFiller(1));
        assertTrue(offeredUntil(bare, DS, bare.GetDSCard("zuckuss"), "Reset destiny", () -> bare.IsReachedDamageSegment() || !bare.IsActiveBattle()));
    }
}
