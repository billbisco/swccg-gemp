package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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

public class Card_5_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("threepio", "1_5");
                    put("artoo", "2_14");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("e3po", "5_97");
                    put("nikto", "6_115");
                    put("trooper", "1_194");
                    put("abyssin", "6_91");
                    put("vader", "1_168");
                    put("mara", "110_10");
                }},
                20,
                20,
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
    public void E3POStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("e3po").getBlueprint();

        assertEquals("E-3PO", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void E3POAddsOneToTotalPowerForEachAlienImperialPairPresent() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var e3po = scn.GetDSCard("e3po");
        var nikto = scn.GetDSCard("nikto");
        var trooper = scn.GetDSCard("trooper");
        var abyssin = scn.GetDSCard("abyssin");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: one pair; the second alien has no partner
        scn.MoveCardsToLocation(lsSite, e3po, nikto, abyssin, trooper, rebel);
        int power = scn.GetPower(e3po) + scn.GetPower(nikto) + scn.GetPower(abyssin) + scn.GetPower(trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        assertEquals(power + 1, scn.GetDSTotalPower()); //test1
    }

    @Test
    public void E3POAddsTwoToTotalPowerForTwoPairs() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var e3po = scn.GetDSCard("e3po");
        var nikto = scn.GetDSCard("nikto");
        var trooper = scn.GetDSCard("trooper");
        var abyssin = scn.GetDSCard("abyssin");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, e3po, nikto, abyssin, trooper, vader, rebel);
        int power = scn.GetPower(e3po) + scn.GetPower(nikto) + scn.GetPower(abyssin) + scn.GetPower(trooper) + scn.GetPower(vader);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        assertEquals(power + 2, scn.GetDSTotalPower());
    }

    @Test
    public void E3PODoesNotCountCharacterWhoIsBothAlienAndImperialAsPairAlone() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var e3po = scn.GetDSCard("e3po");
        var mara = scn.GetDSCard("mara");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: Mara Jade has no partner
        scn.MoveCardsToLocation(lsSite, e3po, mara, rebel);
        int power = scn.GetPower(e3po) + scn.GetPower(mara);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        assertEquals(power, scn.GetDSTotalPower()); //test1
    }

    @Test
    public void E3POInsultsOpponentsDroidExceptR2D2ForOneForceOncePerTurn() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var artoo = scn.GetLSCard("artoo");
        var e3po = scn.GetDSCard("e3po");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, e3po, threepio, artoo);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(e3po, "Insult");
        assertFalse(scn.DSHasCardChoiceAvailable(artoo));
        scn.DSChooseCard(threepio);
        scn.PassAllResponses();
        assertTrue(threepio.isGameTextCanceled());
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(e3po));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertFalse(threepio.isGameTextCanceled());
    }
}
