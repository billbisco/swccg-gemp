package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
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

/** BG-J38 */
public class Card_6_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_7"); // BG-J38
                    put("grimtaash", "2_49"); // Grimtaash
                    put("savrip", "1_55"); // Mantellian Savrip
                    put("helpMe", "1_86"); // Help Me Obi-Wan Kenobi
                    put("hologameboard", "2_63"); // Dejarik Hologameboard
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("molator", "1_225"); // Molator
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BGJ38StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("BG-J38", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MAINTENANCE);
        }});
    }

    /** Light Side draws this card for the only battle destiny drawn in a battle at Marketplace; BG-J38 is at Chasm Walkway. */
    private VirtualTableScenario GetLightBattleDestinyScenario(String destinyCard) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        if (destinyCard != null)
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(destinyCard));
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
        scn.DSPass();
        return scn;
    }

    @Test
    public void BGJ38MayAddTwoToYourDejarikDrawnForBattleDestiny() {
        var scn = GetLightBattleDestinyScenario("grimtaash");
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(2 + 2, scn.GetLSTotalDestiny());
    }

    @Test
    public void BGJ38MayAddTwoToYourHologramDrawnForBattleDestiny() {
        var scn = GetLightBattleDestinyScenario("helpMe");
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(3 + 2, scn.GetLSTotalDestiny());
    }

    @Test
    public void BGJ38AddingToDestinyMayBeDeclined() {
        var scn = GetLightBattleDestinyScenario("grimtaash");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSTotalDestiny());
    }

    @Test
    public void BGJ38DoesNotAddToOtherCardsDrawnForBattleDestiny() {
        var scn = GetLightBattleDestinyScenario(null);
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void BGJ38DoesNotAddToOpponentsDejarikDrawnForBattleDestiny() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("molator"));
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSExpectDecision("DESTINY_DRAWN");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    /** Luke fires a blaster at Tarkin (defense value 3) and draws Grimtaash (destiny 2) for weapon destiny. */
    private VirtualTableScenario GetWeaponDestinyScenario() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("tarkin"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("grimtaash"));
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
        scn.DSPass();
        return scn;
    }

    @Test
    public void BGJ38MayAddTwoToYourDejarikDrawnForWeaponDestiny() {
        var scn = GetWeaponDestinyScenario();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tarkin").isHit());
    }

    @Test
    public void BGJ38WeaponDestinyIsUnchangedWhenDeclined() {
        var scn = GetWeaponDestinyScenario();
        scn.LSDecline();
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("tarkin").isHit());
    }

    /** Power each side's dejarik at the holosite gains from BG-J38 being at this place. */
    private int GetDejarikPowerChange(boolean yours, boolean youControl, boolean atHolosite) {
        int[] power = new int[2];
        for (int i = 0; i < 2; ++i) {
            var scn = GetScenario();
            var holosite = scn.GetLSCard("hologameboard");
            var dejarik = yours ? scn.GetLSCard("savrip") : scn.GetDSCard("molator");
            scn.StartGame();
            scn.MoveLocationToTable(holosite);
            scn.MoveCardsToLocation(holosite, dejarik);
            dejarik.setDejarikHologramAtHolosite(true);
            if (youControl)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1));
            if (i == 1)
                scn.MoveCardsToLocation(atHolosite ? holosite : scn.GetDSStartingLocation(), scn.GetLSCard("card"));
            power[i] = scn.GetPower(dejarik);
        }
        return power[1] - power[0];
    }

    @Test
    public void BGJ38AddsOneToPowerOfYourDejarikAtHolositeWhileAtASiteYouControl() {
        assertEquals(1, GetDejarikPowerChange(true, true, false));
    }

    @Test
    public void BGJ38DoesNotAddToPowerOfOpponentsDejarik() {
        assertEquals(0, GetDejarikPowerChange(false, true, false));
    }

    @Test
    public void BGJ38DoesNotAddToPowerWhileAtASiteYouDoNotControl() {
        assertEquals(0, GetDejarikPowerChange(true, false, false));
    }
}
