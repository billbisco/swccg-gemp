package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_48 against the current card. */
public class Card_216_048_TextStates_Tests {
    @Test
    public void WookieeWarriorPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_48o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_48", "Printed", LocalDate.of(2021, 9, 3),
                "During battle at a site, may add one destiny to total power. Once during battle, unless 'hit,' may lose this character to restore your 'hit' character here to normal.");
        assertEquals(2, card.getDestiny(), 0.01);
        assertEquals(4, card.getDeployCost(), 0.01);
        assertEquals(2, card.getPower(), 0.01);
        assertEquals(2, card.getAbility(), 0.01);
        assertEquals(4, card.getForfeit(), 0.01);
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(4, card.getSpecialDefenseValue(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.ALIEN, Icon.WARRIOR, Icon.EPISODE_I, Icon.VIRTUAL_SET_16));
    }

    private static VirtualTableScenario battle(String id) {
        var scn = started(cards("warrior", id, "rebel", "1_28"), cards("vader", "1_168"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("warrior"), scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        ready(scn, LS, 4, Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void WookieeWarriorPrintedAddsOneDestinyToTotalPowerOncePerBattle() {
        for (String id : new String[]{"216_48o", "216_48"}) {
            var scn = battle(id);
            var warrior = scn.GetLSCard("warrior");
            boolean offered = offeredUntil(scn, LS, warrior, "Add one destiny", () -> battleDecided(scn));
            assertEquals(id.equals("216_48o"), offered);
            if (offered) {
                scn.LSUseCardAction(warrior, "Add one destiny");
                assertFalse(offeredUntil(scn, LS, warrior, "Add one destiny", () -> battleDecided(scn)));
            }
        }
    }

    @Test
    public void WookieeWarriorPrintedMayBeLostToRestoreAHitCharacter() {
        //test1: during the weapons segment; test2: not while he is 'hit' himself
        for (boolean warriorHit : new boolean[]{false, true}) {
            var scn = started(cards("warrior", "216_48o", "rebel", "1_28"), cards("vader", "1_168"));
            var warrior = scn.GetLSCard("warrior");
            var rebel = scn.GetLSCard("rebel");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), warrior, rebel, scn.GetDSCard("vader"));
            rebel.setHit(true);
            if (warriorHit)
                warrior.setHit(true);
            ready(scn, LS, 4, Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
            boolean offered = offeredUntil(scn, LS, warrior, "Restore", () -> battleDecided(scn));
            assertEquals(!warriorHit, offered);
            if (offered) {
                scn.LSUseCardAction(warrior, "Restore");
                scn.LSChooseCard(rebel);
                for (int i = 0; i < 20 && rebel.isHit(); i++)
                    step(scn);
                assertInZone(Zone.LOST_PILE, warrior);
                assertFalse(rebel.isHit());
                assertAtLocation(scn.GetDSStartingLocation(), rebel);
            }
        }
    }
}
