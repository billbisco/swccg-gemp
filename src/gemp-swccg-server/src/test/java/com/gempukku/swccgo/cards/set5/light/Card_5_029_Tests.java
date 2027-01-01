package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fury", "5_29");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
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
    public void UncontrollableFuryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fury").getBlueprint();

        assertEquals("Uncontrollable Fury", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void UncontrollableFuryDeploysOnVaderOnlyAndMakesHimPowerPlusTwo() {
        var scn = GetScenario();
        var fury = scn.GetLSCard("fury");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(fury);
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, tarkin, luke);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(6, scn.GetPower(vader));

        scn.LSDeployCard(fury);
        assertTrue(scn.LSHasCardChoiceAvailable(vader));
        assertTrue(scn.LSHasCardChoicesNotAvailable(tarkin, luke));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(vader, fury));
        assertEquals(8, scn.GetPower(vader));
        assertEquals(4, scn.GetPower(tarkin));
    }

    /** Dark Side battles with Vader and Tarkin, drawing a 3; Light Side draws a 4. */
    private VirtualTableScenario battleAfterDestinyDraws(boolean withFury) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetLSCard("luke"));
        if (withFury) {
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetLSCard("fury"));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(4);
        return scn;
    }

    @Test
    public void UncontrollableFuryStopsVaderAddingOneToBattleDestiny() {
        var withoutFury = battleAfterDestinyDraws(false);
        withoutFury.SkipBattleDestinyDraws(true);
        assertEquals(4, withoutFury.GetDSTotalDestiny());

        var withFury = battleAfterDestinyDraws(true);
        withFury.SkipBattleDestinyDraws(true);
        assertEquals(3, withFury.GetDSTotalDestiny());
    }

    private boolean tarkinMayCancelDestiny(boolean withFury) {
        var scn = battleAfterDestinyDraws(withFury);
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision(withFury ? "DESTINY_DRAWN" : "Just drew");
        return scn.DSCardActionAvailable(scn.GetDSCard("tarkin"), "Cancel");
    }

    @Test
    public void UncontrollableFuryStopsTarkinCancelingDestiny() {
        assertTrue(tarkinMayCancelDestiny(false));
        assertFalse(tarkinMayCancelDestiny(true));
    }

    private VirtualTableScenario furyOnVaderDuringDarkTurn(String lightCharacter) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(lightCharacter));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetLSCard("fury"));
        return scn;
    }

    /** Passes from the draw phase until the end-of-turn loss, if any, is waiting to be paid or the turn is over. */
    private int forceLostAtEndOfTurn(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.DRAW);
        int lost = scn.GetDSLostPileCount();
        scn.PassDrawActions();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void UncontrollableFuryMakesOpponentLoseTwoForceAtEndOfOpponentsTurnOnly() {
        var scn = furyOnVaderDuringDarkTurn("luke");
        assertEquals(2, forceLostAtEndOfTurn(scn));

        
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(0, forceLostAtEndOfTurn(scn));
        assertEquals(scn.DS, scn.GetCurrentPlayer());
        assertEquals(2, forceLostAtEndOfTurn(scn));
    }

    @Test
    public void UncontrollableFuryCausesNoLossWithoutYourCharacterOfAbilityMoreThanThree() {
        assertEquals(0, forceLostAtEndOfTurn(furyOnVaderDuringDarkTurn("rebel")));
    }

    @Test
    public void UncontrollableFuryCausesLossIfYourCharacterWasOnTableEarlierThatTurn() {
        var scn = furyOnVaderDuringDarkTurn("luke");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        assertEquals(2, forceLostAtEndOfTurn(scn));

        scn.SkipToDSTurn(Phase.ACTIVATE);
        assertEquals(0, forceLostAtEndOfTurn(scn));
    }

    @Test
    public void UncontrollableFuryCausesNoLossInTurnVaderBattled() {
        var scn = furyOnVaderDuringDarkTurn("luke");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(0, forceLostAtEndOfTurn(scn));
    }
}
