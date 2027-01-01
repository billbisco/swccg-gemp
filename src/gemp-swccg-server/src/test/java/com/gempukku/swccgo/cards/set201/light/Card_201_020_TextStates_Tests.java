package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dash In Rogue 12: the first published text (201_20o, printed as Dash In Rogue 10) against today's card (201_20). */
public class Card_201_020_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario battle(String id, boolean speeder) {
        var scn = table(cards("dash=" + id, "speeder=3_69", "luke=1_19"), cards("vader=1_168"), StartingSetup.LSStartingLocation("1_136"), StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSShields, StartingSetup.NoDSShields);
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("dash"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (speeder) scn.MoveCardsToLocation(site, scn.GetLSCard("speeder"));
        stepTo(scn, LS, Phase.BATTLE);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(6);
        scn.LSInitiateBattle(site);
        return scn;
    }

    @Test
    public void DashInRogue12OriginalText() {
        var card = identity("201_20o", "Printed", "May add 1 pilot. Permanent pilot is •Dash, who provides ability of 3. During battle, if with another T-47 and about to draw a battle destiny, may draw two and choose one. Immune to attrition < 4.",
                Icon.VEHICLE, Icon.PILOT, Icon.VIRTUAL_SET_1);
        assertTrue(GameUtils.getFullName(card).startsWith("Dash In Rogue 10"));
        assertEquals("Dash In Rogue 12", card.getTitle());
    }

    private boolean mayDrawTwo(VirtualTableScenario scn) {
        return offeredUntil(scn, LS, scn.GetLSCard("dash"), "Draw two battle destiny", () -> scn.IsReachedDamageSegment() || !scn.IsActiveBattle());
    }

    @Test
    public void DashInRogue12OriginalDrawsTwoBattleDestinyAndChoosesOneWithAnotherT47() {
        var scn = battle("201_20o", true);
        assertTrue(mayDrawTwo(scn));
        scn.LSUseCardAction(scn.GetLSCard("dash"), "Draw two battle destiny");
        pick(scn, LS, scn.GetLSDestiny(2));
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSTotalDestiny());
        assertFalse(mayDrawTwo(battle("201_20o", false)));
        assertFalse(mayDrawTwo(battle("201_20", true)));
    }

    @Test
    public void DashInRogue12OriginalDoesNotProtectOtherT47sFromWeapons() {
        for (String id : List.of("201_20o", "201_20")) {
            var scn = table(cards("dash=" + id, "speeder=3_69"), cards("storm=1_194", "gun=1_317"));
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("dash"), scn.GetLSCard("speeder"), scn.GetDSCard("storm"));
            scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
            scn.DSActivateForceCheat(3);
            stepTo(scn, DS, Phase.BATTLE);
            scn.DSInitiateBattle(site);
            passUntil(scn, DS, scn.GetDSCard("gun"), "Fire");
            scn.DSUseCardAction(scn.GetDSCard("gun"), "Fire");
            for (int i = 0; i < 10 && !mayChoose(scn, DS, scn.GetLSCard("dash")); i++) step(scn);
            assertEquals(id.endsWith("o"), mayChoose(scn, DS, scn.GetLSCard("speeder")));
        }
    }
}
