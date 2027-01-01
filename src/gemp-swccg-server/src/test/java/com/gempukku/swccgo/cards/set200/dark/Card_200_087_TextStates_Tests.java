package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ponda Baba (V): the first published text (200_87o) and its first errata (200_87o1) against today's card (200_87). */
public class Card_200_087_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id, String... light) {
        var scn = table(cards("luke=1_19", "jedi=9_24", "saber=1_155", "trooper=1_28", "han=1_11"), cards("ponda=" + id, "evazan=1_172", "abyssin=6_91", "storm=1_194"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ponda"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        return scn;
    }

    @Test
    public void PondaBabaOlderTexts() {
        String shared = "[Pilot] 2. Game text of non-Jedi Luke (or a lightsaber he is using) may not target aliens here. During battle, if with a smuggler, may add ";
        var card = identity("200_87o", "Printed", shared + "a destiny to attrition (+2 if with your smuggler) or make that smuggler forfeit = 0.",
                Icon.ALIEN, Icon.PILOT, Icon.WARRIOR, Icon.VIRTUAL_SET_0);
        characterStats(card, 2, 2, 2, 3);
        identity("200_87o1", "PC-E1", shared + "one destiny to attrition or make that smuggler forfeit = 0.", Icon.ALIEN, Icon.PILOT, Icon.WARRIOR, Icon.VIRTUAL_SET_0);
    }

    @Test
    public void PondaBabaOlderTextsKeepAllGameTextOfNonJediLukeFromTargetingAliensHere() {
        //test1: any of Luke's own game text; test2: not a Jedi Luke; test3: only aliens
        for (String id : List.of("200_87o", "200_87o1", "200_87")) {
            var scn = start(id, "luke");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("abyssin"), scn.GetDSCard("storm"));
            assertEquals(id.equals("200_87"), Filters.canBeTargetedBy(scn.GetLSCard("luke")).accepts(scn.game(), scn.GetDSCard("abyssin"))); //test1
            assertTrue(Filters.canBeTargetedBy(scn.GetLSCard("luke")).accepts(scn.game(), scn.GetDSCard("storm"))); //test3
            scn = start(id, "jedi");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("abyssin"));
            assertTrue(Filters.canBeTargetedBy(scn.GetLSCard("jedi")).accepts(scn.game(), scn.GetDSCard("abyssin"))); //test2
        }
    }

    @Test
    public void PondaBabaOlderTextsKeepNonJediLukeFromSwingingLightsaberAtAliens() {
        for (String id : List.of("200_87o", "200_87o1")) {
            var scn = start(id, "luke");
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("abyssin"), scn.GetDSCard("storm"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSActivateForceCheat(4);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("storm")));
            assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("abyssin")));
        }
    }

    private int attrition(String id, boolean yourSmuggler) {
        var scn = yourSmuggler ? start(id, "trooper") : start(id, "trooper", "han");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(yourSmuggler ? "evazan" : "storm"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("ponda"), "destiny to attrition");
        scn.PassAllResponses();
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            if (scn.GetDecidingPlayer().equals(DS)) scn.PrepareDSDestiny(3);
            step(scn);
        }
        assertTrue(scn.IsActiveBattle());
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void PondaBabaOriginalAddsTwoMoreToAttritionWithYourSmuggler() {
        assertEquals(6 + 2, attrition("200_87o", true));
        assertEquals(6, attrition("200_87o1", true));
        assertEquals(attrition("200_87o1", false), attrition("200_87o", false)); //opponent's smuggler
    }

    @Test
    public void PondaBabaOriginalMakesSmugglerForfeitZeroInstead() {
        var scn = start("200_87o", "han");
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("ponda"), "forfeit");
        pick(scn, DS, scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("han")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ponda"), "attrition"));
    }
}
