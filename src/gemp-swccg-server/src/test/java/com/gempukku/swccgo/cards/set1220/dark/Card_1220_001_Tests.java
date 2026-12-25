package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("alderaan", "1_121");
                    put("hit", "7_99");
                    put("artoo", "6_3");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("ozzel", "1220_1");
                    put("devastator", "1_301");
                    put("tatooine", "1_289");
                    put("avenger", "4_166");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("charming", "1_236");
                    put("attack", "7_248");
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
    public void AdmiralOzzelStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ozzel").getBlueprint();

        assertEquals("Admiral Ozzel", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
            add(Keyword.DEATH_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.OZZEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AdmiralOzzelDeploysToStartingSite() {
        var scn = GetScenario();
        var ozzel = scn.GetDSCard("ozzel");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(ozzel);
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(ozzel));
        scn.DSPlayCard(ozzel);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, ozzel.getAtLocation());
    }

    @Test
    public void AdmiralOzzelAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var ozzel = scn.GetDSCard("ozzel");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        scn.BoardAsPilot(devastator, ozzel);
        assertEquals(11, scn.GetPower(devastator));
    }

    @Test
    public void AdmiralOzzelFirstBattleDestinyAtBattlegroundSystemMayNotBeCanceled() {
        var scn = GetScenario();
        var ozzel = scn.GetDSCard("ozzel");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator, xwing);
        scn.BoardAsPilot(devastator, ozzel);
        scn.BoardAsPilot(xwing, luke);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(tatooine);
        scn.PassAllResponses();
        assertTrue(scn.game().getModifiersQuerying().mayNotCancelBattleDestinyDraws(
                scn.gameState(), scn.DS, scn.LS, false));
    }

    /** A battle at the Alderaan system (each of the Dark Side's battle destiny draws -1); Ozzel is at the Tatooine system. */
    private VirtualTableScenario BattleAtAlderaan(boolean ozzelPiloting) {
        var scn = GetScenario();
        var alderaan = scn.GetLSCard("alderaan");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("devastator"));
        scn.MoveCardsToLocation(alderaan, scn.GetDSCard("avenger"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("avenger"), scn.GetDSCard("tarkin"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        if (ozzelPiloting) {
            scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("ozzel"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("hit"));
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToDSHand(scn.GetDSCard("charming"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(alderaan);
        scn.PassBattleStartResponses();
        // Two battle destiny draws
        scn.DSPlayCard(scn.GetDSCard("charming"));
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        // Drawn in the opposite order: 5, then 2
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(5);
        return scn;
    }

    private void DrawUntilJustDrawn(VirtualTableScenario scn) {
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    private void FinishDraw(VirtualTableScenario scn) {
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
    }

    @Test
    public void AdmiralOzzelFirstBattleDestinyDrawInAnyBattleMayNotBeReducedButTheSecondMay() {
        var scn = BattleAtAlderaan(true);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(5 + 2 - 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void AdmiralOzzelNotPilotingDoesNotProtectBattleDestiny() {
        var scn = BattleAtAlderaan(false);
        scn.DSChooseYes();
        DrawUntilJustDrawn(scn);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("hit")));
        scn.PassAllResponses();
        assertEquals(5 - 1 + 2 - 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void AdmiralOzzelOpponentWhoCancelsLaterBattleDestinyLosesOneForce() {
        var scn = BattleAtAlderaan(true);
        var hit = scn.GetLSCard("hit");
        scn.DSChooseYes();
        DrawUntilJustDrawn(scn);
        assertFalse(scn.LSCardPlayAvailable(hit));
        FinishDraw(scn);
        DrawUntilJustDrawn(scn);
        assertTrue(scn.LSCardPlayAvailable(hit));
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(hit);
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        // The lost Interrupt and the 1 Force
        assertEquals(lost + 2, scn.GetLSLostPileCount());
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void AdmiralOzzelOpponentLosesNothingForCancelingWhileOzzelIsNotPiloting() {
        var scn = BattleAtAlderaan(false);
        var hit = scn.GetLSCard("hit");
        scn.DSChooseYes();
        DrawUntilJustDrawn(scn);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(hit);
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertEquals(2 - 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void AdmiralOzzelProtectsTheOpponentsFirstBattleDestinyToo() {
        var scn = BattleAtAlderaan(true);
        var attack = scn.GetDSCard("attack");
        scn.MoveCardsToDSHand(attack);
        scn.EnsureDSForcePile(4);
        scn.DSChooseNo();
        scn.PassAllResponses();
        scn.LSChooseYes();
        DrawUntilJustDrawn(scn);
        assertTrue(scn.DSDecisionAvailable("DESTINY_DRAWN"));
        assertFalse(scn.DSCardPlayAvailable(attack));
    }

    @Test
    public void AdmiralOzzelFirstBattleDestinyMayNotBeReducedByOpponentsAction() {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("ozzel"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"),
                scn.GetLSCard("artoo"), scn.GetLSCard("threepio"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(4);
        scn.DSChooseYes();
        DrawUntilJustDrawn(scn);
        scn.LSUseCardAction(scn.GetLSCard("artoo"));
        scn.PassAllResponses();
        // Darth Vader adds 1
        assertEquals(4 + 1, scn.GetDSTotalDestiny());
    }
}
