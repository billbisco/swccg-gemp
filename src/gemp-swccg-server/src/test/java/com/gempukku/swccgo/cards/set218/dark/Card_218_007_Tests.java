package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("forget", "6_64");
                    put("artoo", "2_14");
                    put("luke", "1_19");
                    put("worse", "1_90");
                    put("nabrun", "1_97");
                    put("projection", "6_56");
                    put("fades", "9_38");
                    put("briefing", "2_67");
                    put("ruins", "2_68");
                    put("rebel", "1_28");
                    put("malfunction", "215_18");
                    put("chewie", "2_3");
                    put("village", "8_73");
                    put("trail", "8_75");
                    put("desert", "7_119");
                }},
                new HashMap<>()
                {{
                    put("orders", "218_7");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("cantina", "1_290");
                    put("fett", "108_5");
                    put("farm", "1_294");
                    put("wastes", "1_293");
                }},
                10,
                10,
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
    public void ADarkTimeForTheRebellionAndTarkinsOrdersStatsAndKeywordsAreCorrect() {
        /**
         * Title: A Dark Time For The Rebellion & Tarkin's Orders
         * Side: Dark
         * Type: Interrupt
         * Subtype: Used Interrupt
         * Uniqueness: Unique
         * Destiny: 5
         * Game Text: For remainder of turn, opponent may not cancel your battle destiny draws or character weapon
         *              destiny draws. OR If you have two battlegrounds on table (and opponent does not), for
         *              remainder of turn, your total power in battles is +1 for each opponent’s non-battleground
         *              location on table. OR Cancel It Could Be Worse or Nabrun Leids. OR If opponent does not
         *              occupy a battleground site (or if Menace Fades on table), cancel Projection Of A Skywalker.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("orders").getBlueprint();

        assertEquals("A Dark Time For The Rebellion & Tarkin's Orders", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersStopsOpponentFromCancelingBattleDestinyDraws() {
        var scn = GetScenario();

        var forget = scn.GetLSCard("forget");
        var artoo = scn.GetLSCard("artoo");
        var luke = scn.GetLSCard("luke");
        var orders = scn.GetDSCard("orders");
        var vader = scn.GetDSCard("vader");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSHand(forget);
        scn.MoveCardsToLocation(chasm, luke, artoo, vader);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPlayCardAndPassResponses(orders, "Affect");
        scn.LSPass();
        scn.DSInitiateBattle(chasm);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PrepareDSDestiny(3);
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertFalse(scn.LSCardPlayAvailable(forget));
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersLetsOpponentCancelBattleDestinyDrawsWhenNotPlayed() {
        var scn = GetScenario();

        var forget = scn.GetLSCard("forget");
        var artoo = scn.GetLSCard("artoo");
        var luke = scn.GetLSCard("luke");
        var orders = scn.GetDSCard("orders");
        var vader = scn.GetDSCard("vader");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(forget);
        scn.MoveCardsToLocation(chasm, luke, artoo, vader);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chasm);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PrepareDSDestiny(3);
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertTrue(scn.LSCardPlayAvailable(forget));
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersStopsOpponentFromCancelingWeaponCardDestinyDraws() {
        var scn = GetScenario();

        var malfunction = scn.GetLSCard("malfunction");
        var chewie = scn.GetLSCard("chewie");
        var orders = scn.GetDSCard("orders");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSHand(malfunction);
        scn.MoveCardsToLocation(chasm, chewie, trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPlayCardAndPassResponses(orders, "Affect");
        scn.LSPass();
        scn.DSInitiateBattle(chasm);
        scn.PassAllResponses();
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(chewie);
        scn.PassForceUseResponses();
        scn.PrepareDSDestiny(3);
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertFalse(scn.LSCardPlayAvailable(malfunction));
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersStopsOpponentFromCancelingPermanentWeaponDestinyDraws() {
        var scn = GetScenario();

        var malfunction = scn.GetLSCard("malfunction");
        var chewie = scn.GetLSCard("chewie");
        var orders = scn.GetDSCard("orders");
        var fett = scn.GetDSCard("fett");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSHand(malfunction);
        scn.MoveCardsToLocation(chasm, chewie, fett);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPlayCardAndPassResponses(orders, "Affect");
        scn.LSPass();
        scn.DSInitiateBattle(chasm);
        scn.PassAllResponses();
        scn.DSUseCardAction(fett);
        scn.DSChooseCard(chewie);
        scn.PassForceUseResponses();
        scn.PrepareDSDestiny(3);
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertFalse(scn.LSCardPlayAvailable(malfunction));
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersLetsOpponentCancelWeaponDestinyDrawsWhenNotPlayed() {
        var scn = GetScenario();

        var malfunction = scn.GetLSCard("malfunction");
        var chewie = scn.GetLSCard("chewie");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToLSHand(malfunction);
        scn.MoveCardsToLocation(chasm, chewie, trooper);
        scn.AttachCardsTo(trooper, rifle);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chasm);
        scn.PassAllResponses();
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(chewie);
        scn.PassForceUseResponses();
        scn.PrepareDSDestiny(3);
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        assertTrue(scn.LSCardPlayAvailable(malfunction));
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersAddsToTotalPowerForEachOpponentsNonBattleground() {
        var scn = GetScenario();

        var briefing = scn.GetLSCard("briefing");
        var ruins = scn.GetLSCard("ruins");
        var luke = scn.GetLSCard("luke");
        var orders = scn.GetDSCard("orders");
        var cantina = scn.GetDSCard("cantina");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(briefing);
        scn.MoveLocationToTable(ruins);
        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLocation(chasm, luke, vader);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPlayCardAndPassResponses(orders, "total power");
        scn.LSPass();
        scn.DSInitiateBattle(chasm);
        scn.PassAllResponses();
        //Vader's 6, plus 1 for each of the two sites on Yavin 4
        assertEquals(8, scn.GetDSTotalPower());
        assertEquals(3, scn.GetLSTotalPower());
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersDoesNotAddToTotalPowerWithoutTwoBattlegrounds() {
        var scn = GetScenario();

        var briefing = scn.GetLSCard("briefing");
        var orders = scn.GetDSCard("orders");

        scn.StartGame();

        scn.MoveLocationToTable(briefing);
        scn.MoveCardsToDSHand(orders);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(orders, "total power"));
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersDoesNotAddToTotalPowerWhenOpponentHasTwoBattlegrounds() {
        var scn = GetScenario();

        var briefing = scn.GetLSCard("briefing");
        var village = scn.GetLSCard("village");
        var orders = scn.GetDSCard("orders");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveLocationToTable(briefing);
        scn.MoveLocationToTable(village);
        scn.MoveCardsToDSHand(orders);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(orders, "total power"));
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersCancelsNabrunLeids() {
        var scn = GetScenario();

        var nabrun = scn.GetLSCard("nabrun");
        var rebel = scn.GetLSCard("rebel");
        var orders = scn.GetDSCard("orders");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSHand(nabrun);
        scn.MoveCardsToLocation(chasm, rebel);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(chasm);
        scn.LSChooseCard(scn.GetDSCard("starting-location"));
        scn.PrepareLSDestiny(1);
        scn.LSChooseCard(rebel);
        scn.PassDestinyDrawResponses();
        scn.LSChooseYes();
        scn.PassForceUseResponses();
        scn.DSPlayCard(orders);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, nabrun);
        assertAtLocation(chasm, rebel);
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersCancelsItCouldBeWorse() {
        var scn = GetScenario();

        var worse = scn.GetLSCard("worse");
        var orders = scn.GetDSCard("orders");
        var trooper = scn.GetDSCard("trooper");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSHand(worse);
        scn.MoveCardsToLocation(chasm, trooper);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(chasm);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.LSPlayCard(worse);
        scn.LSDecided(1);
        scn.PassForceUseResponses();
        scn.DSPlayCard(orders);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, worse);
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersCancelsProjectionOnTableWhenOpponentOccupiesNoBattlegroundSite() {
        var scn = GetScenario();

        var projection = scn.GetLSCard("projection");
        var rebel = scn.GetLSCard("rebel");
        var orders = scn.GetDSCard("orders");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSSideOfTable(projection);
        //test1: opponent occupies a battleground site
        scn.MoveCardsToLocation(chasm, rebel);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(orders, "Cancel"));
        //test2: opponent does not
        scn.MoveCardsToLSHand(rebel);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(orders, "Cancel");
        scn.DSChooseCard(projection);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, projection);
        assertInZone(Zone.USED_PILE, orders);
    }

    @Test
    public void ADarkTimeForTheRebellionAndTarkinsOrdersCancelsProjectionWhileMenaceFadesOnTable() {
        var scn = GetScenario();

        var projection = scn.GetLSCard("projection");
        var rebel = scn.GetLSCard("rebel");
        var fades = scn.GetLSCard("fades");
        var orders = scn.GetDSCard("orders");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveCardsToDSHand(orders);
        scn.MoveCardsToLSSideOfTable(projection, fades);
        scn.MoveCardsToLocation(chasm, rebel);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(orders, "Cancel"));
    }
}
