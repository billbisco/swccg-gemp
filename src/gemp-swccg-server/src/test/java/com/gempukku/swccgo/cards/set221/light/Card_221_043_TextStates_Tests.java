package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.choose.StealCardAndAttachFromTableEffect;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** A Jedi's Fury (221_43): older texts. 221_43o1 is the Players Committee errata E1. */
public class Card_221_043_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start(String id, boolean hisDestiny) {
        var scn = game(cards("fury", id, "destiny", "221_66", "luke", "9_24", "saber", "9_90", "han", "1_11", "bottom", "1_28"), cards("vader", "1_168", "st", "1_194"));
        scn.StartGame();
        if (hisDestiny) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("destiny"));
        scn.MoveCardsToLSHand(scn.GetLSCard("fury"));
        return scn;
    }

    @Test
    public void AJedisFuryOlderTexts() {
        var o = start("221_43o", false).GetLSCard("fury");
        assertTextState(o, "221_43", "Printed", LocalDate.of(2023, 6, 18));
        assertGameText("If His Destiny on table, choose: USED: If a character of ability > 4 was just 'hit' during battle, opponent loses 1 Force. OR Peek at the bottom card of your Force Pile; may move it to the top of that pile. LOST: Cancel game text of a Dark Jedi with Luke for remainder of turn.", o);
        assertEquals(CardSubtype.USED_OR_LOST, o.getBlueprint().getCardSubtype());
        var e1 = start("221_43o1", false).GetLSCard("fury");
        assertTextState(e1, "221_43", "PC-E1", LocalDate.of(2024, 12, 30));
        assertGameText("USED: Peek at the bottom card of your Force Pile; may move it to the top of that pile. LOST: Steal Luke's Lightsaber into hand (immune to Weapon Of A Sith). OR If His Destiny on table, cancel game text of a Dark Jedi with Luke for remainder of turn.", e1);
        assertEquals(CardSubtype.USED_OR_LOST, e1.getBlueprint().getCardSubtype());
    }

    @Test
    public void AJedisFuryOlderTextsMoveBottomCardOfForcePileToTop() {
        for (String id : List.of("221_43o", "221_43o1")) {
            for (boolean hisDestiny : new boolean[]{true, false}) {
                var scn = start(id, hisDestiny);
                scn.SkipToLSTurn(Phase.CONTROL);
                scn.EnsureLSForcePile(4);
                var pile = scn.gameState().getForcePile(LS);
                var bottom = pile.get(pile.size() - 1);
                boolean playable = hisDestiny || id.equals("221_43o1");
                assertEquals(playable, scn.LSCardPlayAvailable(scn.GetLSCard("fury"), "Peek"));
                if (!playable) continue;
                scn.LSPlayCard(scn.GetLSCard("fury"), "Peek");
                for (int i = 0; i < 20 && !scn.LSDecisionAvailable("Move card to top"); i++) step(scn);
                scn.LSChooseYes();
                scn.PassAllResponses();
                assertEquals(bottom, scn.GetTopOfLSForcePile());
                assertInZone(Zone.USED_PILE, scn.GetLSCard("fury"));
            }
        }
    }

    private boolean playableAfterHit(String target) {
        var scn = start("221_43o", true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("st"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        ready(scn, LS, Phase.BATTLE, 5);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        for (int i = 0; i < 30; i++) {
            if (offered(scn, LS, scn.GetLSCard("fury"), "loses 1 Force")) {
                int lost = scn.GetDSLostPileCount();
                scn.LSPlayCard(scn.GetLSCard("fury"), "loses 1 Force");
                for (int k = 0; k < 20 && scn.GetDSLostPileCount() == lost; k++) step(scn);
                assertEquals(lost + 1, scn.GetDSLostPileCount());
                return true;
            }
            if (!scn.GetCurrentDecision().getText().contains("ptional")) break;
            step(scn);
        }
        assertTrue(scn.GetDSCard(target).isHit());
        return false;
    }

    @Test
    public void AJedisFuryPrintedMakesOpponentLoseOneForceWhenCharacterOfAbilityMoreThanFourWasHit() {
        assertTrue(playableAfterHit("vader"));
        assertFalse(playableAfterHit("st"));
    }

    @Test
    public void AJedisFuryOlderTextsCancelGameTextOfDarkJediWithLukeOnlyWithHisDestiny() {
        for (String id : List.of("221_43o", "221_43o1")) {
            for (boolean hisDestiny : new boolean[]{true, false}) {
                var scn = start(id, hisDestiny);
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
                ready(scn, LS, Phase.CONTROL, 3);
                assertEquals(hisDestiny, scn.LSCardPlayAvailable(scn.GetLSCard("fury"), "Cancel game text"));
                if (!hisDestiny) continue;
                scn.LSPlayCard(scn.GetLSCard("fury"), "Cancel game text");
                if (mayChoose(scn, LS, scn.GetDSCard("vader"))) scn.LSChooseCard(scn.GetDSCard("vader"));
                scn.PassAllResponses();
                assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), scn.GetDSCard("vader")));
                assertInZone(Zone.LOST_PILE, scn.GetLSCard("fury"));
            }
        }
    }

    @Test
    public void AJedisFuryErrataOneStealsLukesLightsaberIntoHand() {
        for (String id : List.of("221_43o1", "221_43o")) {
            var scn = start(id, true);
            var saber = scn.GetLSCard("saber");
            var vader = scn.GetDSCard("vader");
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
            scn.AttachCardsTo(scn.GetLSCard("luke"), saber);
            scn.SkipToPhase(Phase.CONTROL);
            scn.ExecuteAdHocEffect(DS, vader, new StealCardAndAttachFromTableEffect(new TopLevelGameTextAction(vader, DS, vader.getCardId()), saber, vader));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(vader, saber));
            assertEquals(DS, saber.getOwner());
            ready(scn, LS, Phase.CONTROL, 3);
            assertEquals(id.equals("221_43o1"), scn.LSCardPlayAvailable(scn.GetLSCard("fury"), "Steal"));
            if (id.equals("221_43o")) continue;
            scn.LSPlayCard(scn.GetLSCard("fury"), "Steal");
            if (mayChoose(scn, LS, saber)) scn.LSChooseCard(saber);
            scn.PassAllResponses();
            assertInHand(saber);
            assertEquals(LS, saber.getOwner());
        }
    }
}
