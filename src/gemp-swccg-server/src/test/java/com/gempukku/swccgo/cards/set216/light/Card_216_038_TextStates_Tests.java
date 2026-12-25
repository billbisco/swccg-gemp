package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_38 against the current card. */
public class Card_216_038_TextStates_Tests {
    @Test
    public void MasterYodaPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "216_38o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "216_38", "Printed", LocalDate.of(2021, 9, 3),
                "While 'communing': You may not deploy Jedi Knights or [Maintenance] cards; [Dagobah] Luke is deploy -1 and power and defense value +1; once per turn, may [download] a battleground with two [Dark Side]; once per game, may retrieve 1 Force.");
        assertEquals(1, card.getDestiny(), 0.01);
        assertEquals(5, card.getDeployCost(), 0.01);
        assertEquals(2, card.getPower(), 0.01);
        assertEquals(7, card.getAbility(), 0.01);
        assertEquals(9, card.getForfeit(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.JEDI_MASTER, Icon.VIRTUAL_SET_16));
    }

    private static VirtualTableScenario communing(String id) {
        var scn = started(cards("yoda", id, "communing", "216_24", "hanBlaster", "108_1", "lando", "13_27", "dagobahLuke", "4_1", "depa", "12_4"), cards());
        scn.MoveCardsToSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("yoda"));
        return scn;
    }

    @Test
    public void MasterYodaPrintedAllowsPermanentWeaponCards() {
        for (String id : new String[]{"216_38o", "216_38"}) {
            var scn = communing(id);
            scn.MoveCardsToHand(scn.GetLSCard("hanBlaster"), scn.GetLSCard("lando"));
            ready(scn, LS, 10, Phase.DEPLOY);
            assertEquals(id.equals("216_38o"), scn.LSDeployAvailable(scn.GetLSCard("hanBlaster")));
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("lando")));
        }
    }

    @Test
    public void MasterYodaPrintedHelpsDagobahLukeAndDoesNotLimitImmunity() {
        for (String id : new String[]{"216_38o", "216_38"}) {
            var scn = communing(id);
            var luke = scn.GetLSCard("dagobahLuke");
            int bonus = id.equals("216_38o") ? 1 : 0;
            assertEquals(5 - bonus, scn.GetDeployCost(luke));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetLSCard("depa"));
            assertEquals(5 + bonus, scn.GetPower(luke));
            assertEquals(5 + bonus, scn.GetDefense(luke));
            scn.ApplyAdHocModifier(new com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier(luke, 6));
            assertTrue(scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke) >= (bonus == 1 ? 6 : 0));
            if (bonus == 0)
                assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), 0.01);
        }
    }
}
