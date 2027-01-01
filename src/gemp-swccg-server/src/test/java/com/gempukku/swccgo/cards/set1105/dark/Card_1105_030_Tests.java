package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1105_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "1_152");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("close", "1105_30");
                    put("vader", "1_168");
                    put("reinforcements", "1_251");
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
    public void CloseCallStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("close").getBlueprint();

        assertEquals("Close Call", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CloseCallIsPlayableFromHand() {
        var scn = GetScenario();
        var close = scn.GetDSCard("close");

        scn.StartGame();
        scn.MoveCardsToDSHand(close);
        assertInHand(close);
        assertEquals("Close Call", close.getBlueprint().getTitle());
        assertTrue(close.getBlueprint().hasVirtualSuffix());
    }

    /** Vader (who adds 1 to each of his battle destiny draws) battles Obi-Wan at Marketplace. */
    private void battleWithCloseCallInHand(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetLSCard("obi"), scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("close"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void CloseCallUsedRedrawsYourBattleDestiny() {
        var scn = GetScenario();
        var close = scn.GetDSCard("close");
        battleWithCloseCallInHand(scn);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(1);
        scn.DSChooseYes();
        assertTrue(offered(scn, scn.DS, close, "re-draw"));
        scn.DSPlayCard(close, "re-draw");
        scn.PassAllResponses();
        assertEquals(6, scn.GetDSTotalDestiny());
        assertTrue(scn.GetDSUsedPile().contains(close));
    }

    @Test
    public void CloseCallUsedRedrawsOpponentsBattleDestiny() {
        var scn = GetScenario();
        var close = scn.GetDSCard("close");
        battleWithCloseCallInHand(scn);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseNo();
        scn.PassAllResponses();
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(6);
        scn.LSChooseYes();
        assertTrue(offered(scn, scn.DS, close, "re-draw"));
        scn.DSPlayCard(close, "re-draw");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSTotalDestiny());
    }

    @Test
    public void CloseCallLostSubtractsThreeFromAJustDrawnBattleDestiny() {
        var scn = GetScenario();
        var close = scn.GetDSCard("close");
        battleWithCloseCallInHand(scn);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseNo();
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.LSChooseYes();
        assertTrue(offered(scn, scn.DS, close, "Subtract 3"));
        scn.DSPlayCard(close, "Subtract 3");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSTotalDestiny());
        assertTrue(scn.GetDSLostPile().contains(close));
    }

    private void obiWanFiresABlasterAtVader(VirtualTableScenario scn, int destiny) {
        battleWithCloseCallInHand(scn);
        scn.DSPass();
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
    }

    @Test
    public void CloseCallLostSubtractsThreeFromAWeaponDestiny() {
        var scn = GetScenario();
        var close = scn.GetDSCard("close");
        obiWanFiresABlasterAtVader(scn, 7);
        assertTrue(offered(scn, scn.DS, close, "Subtract 3"));
        scn.DSPlayCard(close, "Subtract 3");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("vader").isHit());
    }

    @Test
    public void CloseCallUsedRedrawsAWeaponDestinyDuringBattle() {
        var scn = GetScenario();
        var close = scn.GetDSCard("close");
        obiWanFiresABlasterAtVader(scn, 7);
        assertTrue(offered(scn, scn.DS, close, "re-draw"));
        scn.DSPlayCard(close, "re-draw");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("vader").isHit());
    }

    @Test
    public void CloseCallWeaponDestinyHitsWhenItIsNotPlayed() {
        var scn = GetScenario();
        obiWanFiresABlasterAtVader(scn, 7);
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("vader").isHit());
    }

    @Test
    public void CloseCallDoesNotAnswerAnOrdinaryDestinyOutsideBattle() {
        var scn = GetScenario();
        var close = scn.GetDSCard("close");
        var reinforcements = scn.GetDSCard("reinforcements");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(close, reinforcements);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        int used = scn.GetDSUsedPileCount();
        scn.DSPlayCard(reinforcements);
        assertFalse(offered(scn, scn.DS, close, ""));
        assertTrue(scn.GetDSUsedPileCount() > used + 1);
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
