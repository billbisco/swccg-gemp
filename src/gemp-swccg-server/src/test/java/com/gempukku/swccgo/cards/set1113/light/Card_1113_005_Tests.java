package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1113_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spin", "1113_5");
                    put("luke", "1_19");
                    put("kessel", "1113_9");
                    put("dagobah", "4_084");
                    put("cantina", "1_128");
                    put("trooper", "1_28");
                    put("moments", "204_23");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("odds", "14_106");
                    put("worse", "5_139");
                    put("secondOdds", "14_106");
                }},
                10, 10,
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
    public void DarklighterSpinStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("spin").getBlueprint();

        assertEquals("Darklighter Spin", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DarklighterSpinDeploysBattlegroundSystemFromReserveDeck() {
        var scn = GetScenario();
        var spin = scn.GetLSCard("spin");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dagobah"));
        scn.MoveCardsToLSHand(spin);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(kessel);
        scn.LSPlayCard(spin, "Deploy a Virtual Set 13 site");
        scn.PassAllResponses();
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, kessel.getZone());
        assertInZone(Zone.USED_PILE, spin);
    }

    @Test
    public void DarklighterSpinCancelsAndRedrawsBattleDestinyOpponentJustModified() {
        for (boolean play : List.of(true, false)) {
            var scn = GetScenario();
            var spin = scn.GetLSCard("spin");
            drawBattleDestiny(scn);
            answerDraw(scn, scn.DS);
            scn.DSPlayCard(scn.GetDSCard("odds"), "Subtract 1");
            answerDraw(scn, scn.LS);
            assertTrue(scn.LSCardPlayAvailable(spin, "Cancel and redraw"));
            if (play)
                scn.LSPlayCard(spin, "Cancel and redraw");
            passUntil(scn, "battle destiny?");
            assertEquals(play ? 3 : 4, scn.GetLSTotalDestiny());
            assertEquals(play, scn.GetLSUsedPile().contains(spin));
        }
    }

    @Test
    public void DarklighterSpinSetsCanceledBattleDestinyToOccupiedBattlegrounds() {
        for (boolean play : List.of(true, false)) {
            var scn = GetScenario();
            drawBattleDestiny(scn);
            answerDraw(scn, scn.DS);
            scn.DSPlayCard(scn.GetDSCard("worse"), "Cancel");
            answerDraw(scn, scn.LS);
            assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("spin"), "Set canceled battle destiny to 2"));
            if (play)
                scn.LSPlayCard(scn.GetLSCard("spin"), "Set canceled battle destiny to 2");
            passUntil(scn, "battle destiny?");
            assertEquals(play ? 2 : 0, scn.GetLSTotalDestiny());
            assertEquals(play, scn.GetLSUsedPile().contains(scn.GetLSCard("spin")));
        }
    }

    /**
     * Battle at Light Side's site up to the moment Light Side's destiny is drawn and Dark Side may respond (no other
     * battle destiny is drawn before it).
     */
    private void drawBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl... ownResponse) {
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLSHand(scn.GetLSCard("spin"));
        scn.MoveCardsToLSHand(ownResponse);
        scn.MoveCardsToDSHand(scn.GetDSCard("odds"), scn.GetDSCard("secondOdds"), scn.GetDSCard("worse"));
        scn.EnsureDSForcePile(4);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        // drawn first, then the redraw
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(5);
        scn.LSChooseYes();
        passUntil(scn, "ABOUT_TO_DRAW_DESTINY_CARD");
    }

    private void passUntil(VirtualTableScenario scn, String text) {
        while (!scn.GetCurrentDecision().getText().contains(text))
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    private boolean isJustDrawn(VirtualTableScenario scn) {
        var text = scn.GetCurrentDecision().getText();
        return text.startsWith("DESTINY_DRAWN") || text.startsWith("Just drew");
    }

    /** Passes to the point where the given player answers the just drawn destiny. */
    private void answerDraw(VirtualTableScenario scn, String player) {
        for (int i = 0; i < 12 && !(scn.GetDecidingPlayer().equals(player) && isJustDrawn(scn)); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(player, scn.GetDecidingPlayer());
        assertTrue(isJustDrawn(scn));
    }

    @Test
    public void DarklighterSpinRedrawMayNotBeModified() {
        var scn = GetScenario();
        drawBattleDestiny(scn);
        answerDraw(scn, scn.DS);
        scn.DSPlayCard(scn.GetDSCard("odds"), "Subtract 1");
        answerDraw(scn, scn.LS);
        scn.LSPlayCard(scn.GetLSCard("spin"), "Cancel and redraw");
        passUntil(scn, "ABOUT_TO_DRAW_DESTINY_CARD");
        answerDraw(scn, scn.DS);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("worse"), "Cancel"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("secondOdds"), "Subtract 1"));
        passUntil(scn, "battle destiny?");
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void DarklighterSpinIsNotPlayedOnAnUnmodifiedOrOwnModifiedDraw() {
        var scn = GetScenario();
        var moments = scn.GetLSCard("moments");
        drawBattleDestiny(scn, moments);
        answerDraw(scn, scn.LS);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("spin")));
        scn.LSPlayCard(moments, "Add 3");
        answerDraw(scn, scn.LS);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("spin")));
        passUntil(scn, "battle destiny?");
        assertEquals(8, scn.GetLSTotalDestiny());
    }

    @Test
    public void DarklighterSpinFindsOnlyVirtualSet13Sites() {
        var scn = GetScenario();
        var spin = scn.GetLSCard("spin");
        scn.StartGame();
        scn.MoveCardsToLSHand(spin);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("kessel"), scn.GetLSCard("dagobah"), scn.GetLSCard("cantina"));
        scn.LSPlayCard(spin, "Deploy a Virtual Set 13 site");
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.GetLSCard("dagobah")));
        assertFalse(selectable(scn, scn.GetLSCard("cantina")));
    }

    private boolean selectable(VirtualTableScenario scn, PhysicalCardImpl card) {
        int i = scn.LSGetADParamAsList("blueprintId").indexOf(card.getBlueprintId(true));
        return i >= 0 && scn.LSGetADParamAsList("selectable").get(i).equals("true");
    }
}
