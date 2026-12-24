package com.gempukku.swccgo.cards.set1230.dark;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1230_052B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "8_2");
                    put("cantina", "1_128");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("wookiee", "1230_52");
                    put("boba", "108_5");
                    put("stormtrooper", "1_194");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wookiee").getBlueprint();
        assertEquals("Wounded Wookiee", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CardStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wookiee");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(2, scn.GetDestiny(card), scn.epsilon);
    }

    private VirtualTableScenario Hit(String target, int... destinies) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetLSCard("luke"), scn.GetLSCard("chewie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wookiee"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        for (int i = destinies.length - 1; i >= 0; i--)
            scn.PrepareDSDestiny(destinies[i]);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("boba"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("wookiee"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void WoundedWookieeAddsOneDestinyToTotalPowerAndTakesTheCardIntoHand() {
        var scn = Hit("luke", 3, 2);
        int power = scn.GetDSTotalPower();
        scn.DSPlayCard(scn.GetDSCard("wookiee"));
        scn.PassAllResponses();
        assertEquals(power + 3, scn.GetDSTotalPower());
        assertInHand(scn.GetDSDestiny(3));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSDestiny(2));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("wookiee"));
    }

    @Test
    public void WoundedWookieeAddsTwoDestinyWhenAWookieeWasHit() {
        var scn = Hit("chewie", 3, 2);
        int power = scn.GetDSTotalPower();
        scn.DSPlayCard(scn.GetDSCard("wookiee"));
        scn.PassAllResponses();
        assertEquals(power + 3 + 2, scn.GetDSTotalPower());
        assertInHand(scn.GetDSDestiny(3), scn.GetDSDestiny(2));
    }

    private VirtualTableScenario LostTwoToForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("wookiee"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("cantina"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        for (int i = 0; i < 20 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("wookiee"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("wookiee"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WoundedWookieeDrawsUpToTheForceJustLostToForceDrain() {
        var scn = LostTwoToForceDrain();
        int hand = scn.GetDSHandCount();
        assertEquals(2, scn.DSGetChoiceMax());
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(hand + 2, scn.GetDSHandCount());
    }

    @Test
    public void WoundedWookieeMayDrawFewer() {
        var scn = LostTwoToForceDrain();
        int hand = scn.GetDSHandCount();
        scn.DSDecided(1);
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
    }
}
