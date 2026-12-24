package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sando", "13_41");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("traffic", "1_66");
                    put("eg4", "3_8"); // EG-4: prints "*" for destiny
                }},
                new HashMap<>() {{
                    put("colo", "13_60");
                    put("vader", "1_168");
                    put("alter", "1_234");
                    put("trooper", "1_194");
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
    public void SandoAquaMonsterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sando").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SandoAquaMonsterCancelsColoClawFishOnTable() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");
        var colo = scn.GetDSCard("colo");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(colo);
        scn.MoveCardsToLSHand(sando);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(sando);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, sando);
        assertInZone(Zone.LOST_PILE, colo);
    }

    @Test
    public void SandoAquaMonsterCancelsColoClawFishAsItIsDeployed() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");
        var colo = scn.GetDSCard("colo");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(sando);
        scn.MoveCardsToDSHand(colo);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(colo);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, colo);
    }

    @Test
    public void SandoAquaMonsterDrawsDestinyAndStacksItFaceUpOnlyWhileNoCardHere() {
        var scn = GetScenario();
        //test1: the drawn card is placed face up here
        //test2: the action is not offered while a card is here
        var sando = scn.GetLSCard("sando");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(sando);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(6);
        var drawn = scn.GetTopOfLSReserveDeck();
        scn.LSUseCardAction(sando);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(sando, drawn)); //test1
        assertEquals(Zone.STACKED, drawn.getZone());
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(sando)); //test2
    }

    @Test
    public void SandoAquaMonsterStacksDrawnCardWithoutPrintedDestinyNumber() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");
        var eg4 = scn.GetLSCard("eg4");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(sando);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(eg4);
        scn.LSUseCardAction(sando);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(sando, eg4));
    }

    /** Luke battles Vader with a card on the monster. */
    private void StartBattleWithCardHere(VirtualTableScenario scn, PhysicalCardImpl stacked) {
        var sando = scn.GetLSCard("sando");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLSSideOfTable(sando);
        scn.StackCardsOn(sando, stacked);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
    }

    @Test
    public void SandoAquaMonsterCardMayBeUsedInsteadOfDrawingBattleDestiny() {
        var scn = GetScenario();
        //test1: the card's destiny number is the battle destiny
        //test2: no card leaves the Reserve Deck
        //test3: the card goes to the Lost Pile
        var sando = scn.GetLSCard("sando");

        scn.StartGame();
        var stacked = scn.GetLSDestiny(6);
        StartBattleWithCardHere(scn, stacked);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int reserve = scn.GetLSReserveDeckCount();
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(sando, "Substitute destiny");
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(6, scn.GetLSTotalDestiny()); //test1
        assertEquals(reserve, scn.GetLSReserveDeckCount()); //test2
        assertInZone(Zone.LOST_PILE, stacked); //test3
    }

    @Test
    public void SandoAquaMonsterCardStaysWhenYouDeclineToUseIt() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");

        scn.StartGame();
        var stacked = scn.GetLSDestiny(6);
        StartBattleWithCardHere(scn, stacked);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSTotalDestiny());
        assertTrue(scn.IsStackedOn(sando, stacked));
    }

    @Test
    public void SandoAquaMonsterCardMayBeUsedInsteadOfDrawingWeaponDestiny() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var stacked = scn.GetLSDestiny(6);
        StartBattleWithCardHere(scn, stacked);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.AttachCardsTo(luke, blaster);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(trooper);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(sando, "Substitute destiny");
        scn.PassAllResponses();
        assertTrue(trooper.isHit());
        assertInZone(Zone.LOST_PILE, stacked);
    }

    @Test
    public void SandoAquaMonsterCardMayNotBeUsedForOpponentsBattleDestiny() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");

        scn.StartGame();
        var stacked = scn.GetLSDestiny(6);
        StartBattleWithCardHere(scn, stacked);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.LSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSExpectDecision("ABOUT_TO_DRAW");
        assertFalse(scn.LSCardActionAvailable(sando));
    }

    @Test
    public void SandoAquaMonsterIsImmuneToAlter() {
        var scn = GetScenario();
        var sando = scn.GetLSCard("sando");
        var traffic = scn.GetLSCard("traffic");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(sando, traffic);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter);
        assertTrue(scn.DSHasCardChoiceAvailable(traffic));
        assertFalse(scn.DSHasCardChoiceAvailable(sando));
    }
}
