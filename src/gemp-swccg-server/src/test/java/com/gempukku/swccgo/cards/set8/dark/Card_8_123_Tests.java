package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alien", "7_33");
                    put("alien2", "5_3");
                    put("operative", "7_1");
                    put("ewok", "8_16");
                    put("elom", "6_12");
                    put("alter", "1_71");
                    put("rebel", "1_28");
                    put("merchant", "7_15");
                }},
                new HashMap<>() {{
                    put("order", "8_123");
                    put("vader", "1_168");
                    put("greedo", "2_89");
                    put("pack", "1_219");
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
    public void EmpiresNewOrderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("order").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EmpiresNewOrderCancelsDroidMerchantGameText() {
        var scn = GetScenario();
        var alien = scn.GetLSCard("alien");
        var merchant = scn.GetLSCard("merchant");
        var order = scn.GetDSCard("order");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, merchant, alien);
        assertFalse(merchant.isGameTextCanceled());
        scn.MoveCardsToDSSideOfTable(order);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(merchant.isGameTextCanceled());
        assertFalse(alien.isGameTextCanceled());
    }

    /** With the Effect on table Vader battles these cards, Light Side forfeits them all and pays the damage left, and Dark Side retrieves this much Force. */
    private void VaderBattles(VirtualTableScenario scn, int retrieved, int damageLeft, PhysicalCardImpl... losers) {
        var order = scn.GetDSCard("order");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(order);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLocation(site, losers);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        for (var loser : losers)
        scn.LSPayBattleDamageFromCardInPlay(loser);
        if (damageLeft > 0)
        scn.LSPayBattleDamageFromReserveDeck(damageLeft);
        scn.PassAllResponses();
        for (var loser : losers)
        assertInZone(Zone.LOST_PILE, loser);
        scn.LSExpectDecision("Choose Battle action");
        assertEquals(3 - retrieved, scn.GetDSLostPileCount());
    }

    @Test
    public void EmpiresNewOrderRetrievesOneForceAfterBattleInWhichOpponentsAlienIsLost() {
        var scn = GetScenario();
        var alien = scn.GetLSCard("alien");

        scn.StartGame();
        VaderBattles(scn, 1, 6 - 1 - 3, alien);
    }

    @Test
    public void EmpiresNewOrderRetrievesOnlyOneForceForTwoAliensLost() {
        var scn = GetScenario();
        var alien = scn.GetLSCard("alien");
        var alien2 = scn.GetLSCard("alien2");

        scn.StartGame();
        VaderBattles(scn, 1, 0, alien, alien2);
    }

    @Test
    public void EmpiresNewOrderRetrievesTwoForceWhenAlienLostIsEwok() {
        var scn = GetScenario();
        var ewok = scn.GetLSCard("ewok");

        scn.StartGame();
        VaderBattles(scn, 2, 6 - 0 - 1, ewok);
    }

    @Test
    public void EmpiresNewOrderRetrievesTwoForceWhenAlienLostIsElom() {
        var scn = GetScenario();
        var elom = scn.GetLSCard("elom");

        scn.StartGame();
        VaderBattles(scn, 2, 0, elom);
    }

    @Test
    public void EmpiresNewOrderRetrievesTwoForceWhenAlienLostIsOperative() {
        var scn = GetScenario();
        var operative = scn.GetLSCard("operative");

        scn.StartGame();
        VaderBattles(scn, 2, 6 - 1 - 3, operative);
    }

    @Test
    public void EmpiresNewOrderRetrievesTwoForceWhenOneOfTwoAliensLostIsOperative() {
        var scn = GetScenario();
        var alien = scn.GetLSCard("alien");
        var operative = scn.GetLSCard("operative");

        scn.StartGame();
        VaderBattles(scn, 2, 0, operative, alien);
    }

    @Test
    public void EmpiresNewOrderRetrievesTwoForceWhenOperativeIsTheSecondOfTwoAliensLost() {
        var scn = GetScenario();
        var alien = scn.GetLSCard("alien");
        var operative = scn.GetLSCard("operative");

        scn.StartGame();
        VaderBattles(scn, 2, 0, alien, operative);
    }

    @Test
    public void EmpiresNewOrderRetrievesNothingWhenOnlyARebelIsLost() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        VaderBattles(scn, 0, 6 - 1 - 2, rebel);
    }

    @Test
    public void EmpiresNewOrderRetrievesNothingWhileAnAlienProvidesYourAbility() {
        var scn = GetScenario();
        //test1: Greedo is at another site
        var alien = scn.GetLSCard("alien");
        var greedo = scn.GetDSCard("greedo");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, greedo);
        VaderBattles(scn, 0, 6 - 1 - 3, alien);
    }

    @Test
    public void EmpiresNewOrderIsImmuneToAlter() {
        var scn = GetScenario();
        //test1: Jawa Pack may be targeted, this may not
        var alien = scn.GetLSCard("alien");
        var alter = scn.GetLSCard("alter");
        var order = scn.GetDSCard("order");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToDSSideOfTable(order, pack);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToLocation(chasm, alien);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(alter);
        assertTrue(scn.LSHasCardChoiceAvailable(pack)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(order));
    }
}
