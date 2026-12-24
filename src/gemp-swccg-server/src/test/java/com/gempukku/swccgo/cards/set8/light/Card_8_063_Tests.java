package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("charge", "8_63");
                    put("mine", "8_90");
                    put("blaster", "1_152");
                    put("luke", "1_19");
                    put("event", "8_43");
                    put("bunker", "8_70");
                }},
                new HashMap<>() {{
                    put("troopercharge", "1_274");
                    put("blasted", "5_132");
                    put("assault", "5_159");
                    put("presence", "1_240");
                    put("vader", "1_168");
                    put("naboo", "12_188");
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
    public void ThrowMeAnotherChargeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("charge").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ThrowMeAnotherChargeTakesOneAutomatedWeaponIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var charge = scn.GetLSCard("charge");
        var mine = scn.GetLSCard("mine");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        scn.MoveCardsToLSHand(charge);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(mine, blaster);
        scn.LSPlayCard(charge, "Take automated weapon");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(mine);
        scn.PassAllResponses();

        assertInZone(Zone.HAND, mine);
        assertInZone(Zone.USED_PILE, charge);
    }

        /** One Explosive Charge (+3) on Bunker and two draws of 6 and 3 make 12, one short of blowing it away. */
        private void AttemptWithTotalOfTwelve(VirtualTableScenario scn) {
            var bunker = scn.GetLSCard("bunker");
            scn.MoveLocationToTable(bunker);
            scn.MoveCardsToLocation(bunker, scn.GetLSCard("luke"));
            scn.AttachCardsTo(bunker, scn.GetLSCard("event"), scn.GetLSCard("mine"));
            scn.MoveCardsToLSHand(scn.GetLSCard("charge"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(3);
            scn.PrepareLSDestiny(6);
            scn.LSUseCardAction(scn.GetLSCard("event"));
            scn.PassDestinyDrawResponses();
            scn.PassDestinyDrawResponses();
        }

    @Test
    public void ThrowMeAnotherChargeAddsOneToDeactivateTheShieldGeneratorTotal() {
        var scn = GetScenario();
        var charge = scn.GetLSCard("charge");
        var bunker = scn.GetLSCard("bunker");
        var mine = scn.GetLSCard("mine");

        scn.StartGame();
        AttemptWithTotalOfTwelve(scn);
        scn.DSPass();
        scn.LSPlayCard(charge, "Add 1");
        scn.PassAllResponses();
        scn.LSChooseCard(mine);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();

        assertTrue(bunker.isBlownAway());
    }

    @Test
    public void ThrowMeAnotherChargeCancelsTrooperCharge() {
        var scn = GetScenario();
        var charge = scn.GetLSCard("charge");
        var luke = scn.GetLSCard("luke");
        var troopercharge = scn.GetDSCard("troopercharge");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(charge);
        scn.MoveCardsToDSHand(troopercharge);
        scn.MoveCardsToLocation(site, luke, scn.GetDSFiller(1));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(troopercharge);
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.LSPlayCard(charge, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, troopercharge);
        assertInZone(Zone.USED_PILE, charge);
        assertEquals(1, scn.GetPower(scn.GetDSFiller(1)));
    }

    @Test
    public void ThrowMeAnotherChargeCancelsBlastedDroid() {
        var scn = GetScenario();
        var charge = scn.GetLSCard("charge");
        var luke = scn.GetLSCard("luke");
        var blasted = scn.GetDSCard("blasted");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(charge);
        scn.MoveCardsToDSHand(blasted);
        scn.MoveCardsToLocation(site, luke, scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSFiller(1), naboo);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(blasted);
        scn.DSChooseCard(naboo);
        scn.LSPlayCard(charge, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, blasted);
        assertInZone(Zone.USED_PILE, charge);
        assertAtLocation(site, luke);
    }

    @Test
    public void ThrowMeAnotherChargeCancelsTrooperAssault() {
        var scn = GetScenario();
        var charge = scn.GetLSCard("charge");
        var luke = scn.GetLSCard("luke");
        var assault = scn.GetDSCard("assault");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(charge);
        scn.MoveCardsToDSHand(assault);
        scn.MoveCardsToLocation(site, luke, scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSPlayCard(assault);
        scn.LSPlayCard(charge, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, assault);
        assertInZone(Zone.USED_PILE, charge);
        assertEquals(1, scn.GetPower(scn.GetDSFiller(1)));
    }

    @Test
    public void ThrowMeAnotherChargeCancelsDarkJediPresence() {
        var scn = GetScenario();
        var charge = scn.GetLSCard("charge");
        var luke = scn.GetLSCard("luke");
        var presence = scn.GetDSCard("presence");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(charge);
        scn.MoveCardsToDSHand(presence);
        scn.MoveCardsToLocation(site, luke, vader, scn.GetDSFiller(1));
        scn.DSActivateForceCheat(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(presence);
        scn.DSChooseCard(vader);
        scn.PassForceUseResponses();
        scn.LSPlayCard(charge, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, presence);
        assertInZone(Zone.USED_PILE, charge);
        assertEquals(1, scn.GetPower(scn.GetDSFiller(1)));
    }
}
