package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_29 against the current card. */
public class Card_216_029_TextStates_Tests {
    @Test
    public void GroguPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_29o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_29", "Printed", LocalDate.of(2021, 9, 3),
                "While defending a battle, Interrupts may not be played unless they are [Immune to Sense]. Opponent may not target Grogu with weapons unless each of your Mandalorians and non-[Episode I] Jedi present are 'hit.' Immune to attrition < 3.");
        assertEquals(2, card.getDestiny(), 0.01);
        assertEquals(4, card.getDeployCost(), 0.01);
        assertEquals(2, card.getPower(), 0.01);
        assertEquals(4, card.getAbility(), 0.01);
        assertEquals(6, card.getForfeit(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.ALIEN, Icon.VIRTUAL_SET_16));
    }

    private static VirtualTableScenario battle(String id, String initiator) {
        var scn = started(cards("grogu", id, "infantry", "216_30", "luke", "1_19"), cards("charge", "1_274", "st1", "1_194", "vader", "1_168", "saber", "1_324"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("grogu"), scn.GetLSCard("infantry"), scn.GetDSCard("st1"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToHand(scn.GetDSCard("charge"));
        if (initiator.equals(LS))
            ready(scn, DS, 4, Phase.DRAW);
        ready(scn, initiator, 4, Phase.BATTLE);
        scn.InitiateBattle(initiator, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void GroguPrintedStopsInterruptsWhileDefendingABattle() {
        for (String id : new String[]{"216_29o", "216_29"}) {
            for (String initiator : new String[]{DS, LS}) {
                var scn = battle(id, initiator);
                boolean mayPlay = id.equals("216_29") || initiator.equals(LS);
                assertEquals(id + initiator, mayPlay, offeredUntil(scn, DS, scn.GetDSCard("charge"), "", () -> battleDecided(scn)));
            }
        }
    }

    @Test
    public void GroguPrintedMayBeTargetedByWeaponsOnlyIfYourMandaloriansAreHit() {
        for (String id : new String[]{"216_29o", "216_29"}) {
            for (boolean hit : new boolean[]{false, true}) {
                var scn = battle(id, DS);
                scn.GetLSCard("infantry").setHit(true);
                if (!hit)
                    scn.GetLSCard("infantry").setHit(false);
                passUntil(scn, DS, scn.GetDSCard("saber"), "Fire");
                scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
                assertTrue(mayChoose(scn, DS, scn.GetLSCard("infantry")));
                assertEquals(hit || id.equals("216_29"), mayChoose(scn, DS, scn.GetLSCard("grogu")));
            }
        }
    }

    @Test
    public void GroguPrintedDoesNotDownloadFoundling() {
        for (String id : new String[]{"216_29o", "216_29"}) {
            var scn = started(cards("grogu", id), cards());
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("grogu"));
            stepTo(scn, LS, Phase.DEPLOY);
            assertEquals(id.equals("216_29"), scn.LSCardActionAvailable(scn.GetLSCard("grogu"), "Foundling"));
        }
    }
}
