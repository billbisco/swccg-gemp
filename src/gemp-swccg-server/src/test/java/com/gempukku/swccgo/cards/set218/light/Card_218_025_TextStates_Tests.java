package com.gempukku.swccgo.cards.set218.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

/** Master Luke (V) (218_25): older texts.  */
public class Card_218_025_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id) {
        var scn = game(cards("luke", id, "han", "1_11", "dunes", "1_130", "yavin", "1_136"), cards("thrawn", "10_40", "vigo", "10_45", "bossk", "10_53", "trooper", "1_194", "st2", "1_194"));
        scn.StartGame();
        return scn;
    }

    @Test
    public void MasterLukePrintedText() {
        var luke = start("218_25o").GetLSCard("luke");
        assertTextState(luke, "218_25", "Printed", LocalDate.of(2022, 4, 21));
        assertGameText("While at a site, unless opponent's character of ability > 3 here, reset opponent's total battle destiny here to 0. Once per game, may deploy a lightsaber on Luke from Lost Pile. Opponent's aliens deploy +1 to same and related Tatooine sites. Immune to attrition < 4.", luke);
    }

    private int darkDestiny(String id, String enemy) {
        var scn = start(id);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard(enemy), scn.GetDSCard("trooper"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        stepUntil(scn, scn::IsReachedDamageSegment);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void MasterLukePrintedResetsOpponentsTotalBattleDestinyEvenWhenNotAlone() {
        assertEquals(0, darkDestiny("218_25o", "vigo"));
        assertEquals(5, darkDestiny("218_25o", "thrawn"));
        assertEquals(5, darkDestiny("218_25", "vigo"));
    }

    private int bosskPays(String id, boolean lukeAtChasmWalkway) {
        // Luke at Tatooine: Dune Sea, Bossk to the related Tatooine: Marketplace; or both at Cloud City: Chasm Walkway
        var scn = start(id);
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(lukeAtChasmWalkway ? scn.GetLSStartingLocation() : scn.GetLSCard("dunes"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("bossk"));
        ready(scn, DS, Phase.DEPLOY, 6);
        return pays(scn, DS, scn.GetDSCard("bossk"), lukeAtChasmWalkway ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation());
    }

    @Test
    public void MasterLukePrintedMakesOpponentsAliensDeployPlusOneToRelatedTatooineSitesOnly() {
        assertEquals(3 + 1, bosskPays("218_25o", false));
        assertEquals(3, bosskPays("218_25o", true));
        assertEquals(3, bosskPays("218_25", false));
        assertEquals(3 + 1, bosskPays("218_25", true));
    }
}
