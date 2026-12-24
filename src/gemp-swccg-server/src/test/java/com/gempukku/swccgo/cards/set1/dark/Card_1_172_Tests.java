package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_172_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_153");
                }},
                new HashMap<>() {{
                    put("evazan", "1_172");
                    put("vader", "1_168");
                    put("gun", "1_317");
                    put("disarmed", "1_214");
                    put("stormtrooper", "1_194");
                    put("tieScout", "1_305");
                    put("rendili", "7_287");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DrEvazanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("evazan").getBlueprint();

        assertEquals("Dr. Evazan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void DrEvazanAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("rendili"));
        scn.MoveCardsToLocation(scn.GetDSCard("rendili"), scn.GetDSCard("tieScout"));
        scn.BoardAsPilot(scn.GetDSCard("tieScout"), scn.GetDSCard("evazan"));
        assertEquals(3, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetDSCard("tieScout")), scn.epsilon);
    }

    /** A stormtrooper hits Luke with a blaster; Evazan is there or at another site. */
    private VirtualTableScenario HitLuke(boolean evazanPresent) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLocation(evazanPresent ? site : scn.GetLSStartingLocation(), scn.GetDSCard("evazan"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("gun"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("gun"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void DrEvazanMayOperateOnCharacterJustHit() {
        for (boolean operate : new boolean[]{true, false}) {
            var scn = HitLuke(true);
            assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("evazan")));
            assertTrue(scn.GetLSCard("luke").isHit());
            if (operate) {
                scn.DSUseCardAction(scn.GetDSCard("evazan"));
                scn.DSChooseCard(scn.GetLSCard("luke"));
            }
            scn.PassAllResponses();
            assertEquals(!operate, scn.GetLSCard("luke").getZone().isInPlay());
        }
    }

    @Test
    public void DrEvazanMayNotOperateOnCharacterHitElsewhere() {
        var scn = HitLuke(false);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("evazan")));
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void DrEvazanMayOperateOnCharacterJustDisarmed() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, scn.GetDSCard("stormtrooper"), scn.GetDSCard("evazan"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("gun"));
        scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("disarmed"));
        scn.DSChooseCard(luke);
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("evazan")));
        scn.DSUseCardAction(scn.GetDSCard("evazan"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.getZone().isInPlay());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
