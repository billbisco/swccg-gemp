package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nooo", "5_58");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("ito", "2_93");
                    put("hypo", "2_112");
                    put("trooper", "1_194");
                    put("why", "5_162");
                    put("father", "5_118");
                    put("vader", "1_168");
                    put("epic", "5_129");
                    put("obsession", "101_6");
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
    public void NOOOOOOOOOOOOStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("nooo").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side asks a Hypo question about Light Side's hand and Light Side answers. */
    private void DSAsksHypoQuestion(VirtualTableScenario scn, String answer) {
        var nooo = scn.GetLSCard("nooo");
        var han = scn.GetLSCard("han");
        var ito = scn.GetDSCard("ito");
        var hypo = scn.GetDSCard("hypo");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(ito, hypo);
        scn.MoveCardsToLocation(site, ito, trooper);
        scn.CaptureCardWith(trooper, han);
        scn.MoveCardsToLSHand(nooo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(hypo, "Ask");
        scn.PassAllResponses();
        scn.DSChoose("OK");
        scn.LSChoose(answer);
    }

    @Test
    public void NOOOOOOOOOOOOMakesOpponentLoseThreeForceAfterAnsweringNoToHypoQuestion() {
        var scn = GetScenario();
        //test1: goes to Used Pile
        var nooo = scn.GetLSCard("nooo");

        scn.StartGame();
        DSAsksHypoQuestion(scn, "No");
        int lost = scn.GetDSLostPileCount();
        scn.DSPass();
        scn.LSPlayCard(nooo);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 3, scn.GetDSLostPileCount());
        assertInZone(Zone.USED_PILE, nooo); //test1
    }

    @Test
    public void NOOOOOOOOOOOOIsNotPlayableAfterAnsweringYesToHypoQuestion() {
        var scn = GetScenario();
        var nooo = scn.GetLSCard("nooo");

        scn.StartGame();
        DSAsksHypoQuestion(scn, "Yes");
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(nooo));
    }

    @Test
    public void NOOOOOOOOOOOOCancelsIAmYourFatherOnTable() {
        var scn = GetScenario();
        var nooo = scn.GetLSCard("nooo");
        var luke = scn.GetLSCard("luke");
        var father = scn.GetDSCard("father");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke);
        scn.AttachCardsTo(luke, father);
        scn.MoveCardsToLSHand(nooo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(nooo);
        scn.LSChooseCard(father);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, father, nooo);
    }

    @Test
    public void NOOOOOOOOOOOOCancelsWhyDidntYouTellMe() {
        var scn = GetScenario();
        var nooo = scn.GetLSCard("nooo");
        var luke = scn.GetLSCard("luke");
        var why = scn.GetDSCard("why");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, vader);
        scn.MoveCardsToLSHand(nooo);
        scn.MoveCardsToDSHand(why);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("Do you want to draw");
        scn.LSChooseYes();
        for (int i = 0; i < 40 && !scn.DSDecisionAvailable("Initial attrition calculated"); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(why);
        scn.LSPlayCard(nooo);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, why, nooo);
    }

    /** Vader wins an Epic Duel with Luke and Light Side chooses to cross Luke over. */
    private void LukeLosesEpicDuelAndCrosses(VirtualTableScenario scn) {
        var nooo = scn.GetLSCard("nooo");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var epic = scn.GetDSCard("epic");
        var obsession = scn.GetDSCard("obsession");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(epic);
        scn.MoveCardsToDSHand(obsession);
        scn.MoveCardsToLSHand(nooo);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(0);
        scn.DSUseCardAction(obsession, "Initiate epic duel");
        scn.DSChooseCard(vader);
        scn.DSChooseCard(luke);
        scn.PassAllResponsesUntil("Choose result");
        scn.LSChooseOption("Cross Luke");
    }

    @Test
    public void NOOOOOOOOOOOOMakesLukeLostInsteadOfCrossingToTheDarkSide() {
        var scn = GetScenario();
        var nooo = scn.GetLSCard("nooo");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        LukeLosesEpicDuelAndCrosses(scn);
        assertTrue(scn.LSCardPlayAvailable(nooo));
        scn.LSPlayCard(nooo);
        scn.PassAllResponses();
        assertFalse(luke.isCrossedOver());
        assertInZone(Zone.LOST_PILE, luke, nooo);
    }

    @Test
    public void NOOOOOOOOOOOODeclinedLetsLukeCross() {
        var scn = GetScenario();
        var nooo = scn.GetLSCard("nooo");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        LukeLosesEpicDuelAndCrosses(scn);
        scn.PassAllResponses();
        assertTrue(luke.isCrossedOver());
        assertInHand(nooo);
    }
}
