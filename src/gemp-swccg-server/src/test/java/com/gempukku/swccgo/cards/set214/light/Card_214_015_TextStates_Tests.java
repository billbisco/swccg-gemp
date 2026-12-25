package com.gempukku.swccgo.cards.set214.light;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 214_15 against the current card. */
public class Card_214_015_TextStates_Tests {
    @Test
    public void AhsokasShotoLightsaberPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "214_15o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "214_15", "Printed", LocalDate.of(2021, 3, 18),
                "Deploy on Ahsoka or a non-[Episode I] Padawan. May target a character or creature for free. Draw two destiny. Target hit, and may not be used to satisfy attrition, if total destiny > defense value (if hit target is an Inquisitor, opponent also loses 1 Force).");
        assertEquals(5, card.getDestiny(), 0.01);
    }

    @Test
    public void AhsokasShotoLightsaberPrintedDeploysOnAhsokaOrANonEpisodeIPadawan() {
        for (String id : new String[]{"214_15o", "214_15"}) {
            var scn = started(cards("saber", id, "ahsoka", "211_59", "kanan", "203_6", "learner", "200_145", "jediLuke", "9_24"), cards());
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ahsoka"), scn.GetLSCard("kanan"), scn.GetLSCard("learner"), scn.GetLSCard("jediLuke"));
            scn.MoveCardsToHand(scn.GetLSCard("saber"));
            ready(scn, LS, 4, Phase.DEPLOY);
            scn.LSDeployCard(scn.GetLSCard("saber"));
            assertTrue(mayChoose(scn, LS, scn.GetLSCard("ahsoka")));
            assertTrue(mayChoose(scn, LS, scn.GetLSCard("kanan")));
            assertEquals(id.equals("214_15"), mayChoose(scn, LS, scn.GetLSCard("learner")));
            assertEquals(id.equals("214_15"), mayChoose(scn, LS, scn.GetLSCard("jediLuke")));
        }
    }

    /** Kanan hits the target; returns the cards Dark Side lost to Force loss. */
    private static int forceLost(String id, String target) {
        var scn = started(cards("saber", id, "kanan", "203_6"), cards("trooper", "1_194", "inquisitor", "213_6"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("kanan"), scn.GetDSCard(target));
        scn.AttachCardsTo(scn.GetLSCard("kanan"), scn.GetLSCard("saber"));
        battle(scn, LS, scn.GetDSStartingLocation());
        passUntil(scn, LS, scn.GetLSCard("saber"), "Fire");
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(6);
        int life = scn.GetDSLifeForceRemaining();
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        for (int i = 0; i < 40 && !scn.AwaitingDSWeaponsSegmentActions(); i++)
            step(scn);
        assertTrue(scn.GetDSCard(target).isHit());
        return life - scn.GetDSLifeForceRemaining();
    }

    @Test
    public void AhsokasShotoLightsaberPrintedCostsOpponentOneForceOnlyForAnInquisitor() {
        assertEquals(0, forceLost("214_15o", "trooper"));
        assertEquals(1, forceLost("214_15o", "inquisitor"));
        assertEquals(1, forceLost("214_15", "trooper"));
    }
}
