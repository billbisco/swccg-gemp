package com.gempukku.swccgo.cards.set1112.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1112_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bravo5", "14_57");
                    put("luke", "1_19");
                    put("ywing", "1_147");
                    put("ion", "2_81");
                    put("ackbarorder", "14_2");
                }},
                new HashMap<>() {{
                    put("dofine", "1112_31");
                    put("flagship", "14_114");
                    put("order", "14_67");
                    put("plainorder", "9_95");
                    put("gunray", "12_112");
                    put("haako", "12_117");
                    put("lott", "12_110");
                    put("naboo", "12_169");
                    put("ship", "1_301");
                }},
                40, 40,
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
    public void DaultayDofineStatsIconsAndPersonaAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dofine").getBlueprint();

        assertEquals("Daultay Dofine", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.DOFINE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private float attritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }


    @Test
    public void DaultayDofineAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var ship = scn.GetDSCard("ship");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, ship);
        int unpiloted = scn.GetPower(ship);
        scn.BoardAsPilot(ship, dofine);
        assertEquals(unpiloted + 3, scn.GetPower(ship));
    }

    @Test
    public void DaultayDofineMakesBlockadeFlagshipImmuneToAttritionLessThanNineFromAnywhere() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");
        var ship = scn.GetDSCard("ship");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, flagship, ship);
        assertEquals(0, attritionImmunity(scn, flagship), scn.epsilon);

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dofine);
        assertEquals(9, attritionImmunity(scn, flagship), scn.epsilon);
        assertEquals(0, attritionImmunity(scn, ship), scn.epsilon);
    }

    @Test
    public void DaultayDofinePilotingWithTheedPalaceAdmiralsOrderProtectsBlockadeFlagshipFromWeapons() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");
        var order = scn.GetDSCard("order");
        var ship = scn.GetDSCard("ship");
        var ywing = scn.GetLSCard("ywing");
        var ion = scn.GetLSCard("ion");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, flagship, ship, ywing);
        scn.AttachCardsTo(ywing, ion);
        scn.BoardAsPilot(flagship, dofine);
        scn.MoveCardsToDSSideOfTable(order);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(naboo);
        scn.LSUseCardAction(ion, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(ship));
        assertFalse(scn.LSHasCardChoiceAvailable(flagship));
    }

    @Test
    public void DaultayDofinePilotingWithoutAnAdmiralsOrderDoesNotProtectBlockadeFlagshipFromWeapons() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");
        var ship = scn.GetDSCard("ship");
        var ywing = scn.GetLSCard("ywing");
        var ion = scn.GetLSCard("ion");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, flagship, ship, ywing);
        scn.AttachCardsTo(ywing, ion);
        scn.BoardAsPilot(flagship, dofine);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(naboo);
        scn.LSUseCardAction(ion, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(flagship));
    }

    @Test
    public void DaultayDofineNotPilotingBlockadeFlagshipDoesNotProtectItFromWeapons() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");
        var order = scn.GetDSCard("order");
        var ship = scn.GetDSCard("ship");
        var ywing = scn.GetLSCard("ywing");
        var ion = scn.GetLSCard("ion");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, flagship, ship, ywing);
        scn.AttachCardsTo(ywing, ion);
        scn.BoardAsPassenger(flagship, dofine);
        scn.MoveCardsToDSSideOfTable(order);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(naboo);
        scn.LSUseCardAction(ion, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(flagship));
    }

    @Test
    public void DaultayDofineKeepsBlockadeFlagshipPowerFromBeingReducedOnlyWithYourTheedPalaceAdmiralsOrder() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");
        var order = scn.GetDSCard("order");
        var plainorder = scn.GetDSCard("plainorder");
        var bravo5 = scn.GetLSCard("bravo5");
        var luke = scn.GetLSCard("luke");
        var ackbarorder = scn.GetLSCard("ackbarorder");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, flagship, bravo5);
        scn.BoardAsPilot(flagship, dofine);
        assertEquals(9, scn.GetPower(flagship));

        //test1: no Admiral's Order: Bravo 5 reduces it
        scn.BoardAsPilot(bravo5, luke);
        assertEquals(8, scn.GetPower(flagship)); //test1

        //test2: opponent's [Theed Palace] Admiral's Order does not count
        scn.MoveCardsToLSSideOfTable(ackbarorder);
        assertEquals(8, scn.GetPower(flagship)); //test2
        scn.MoveCardsToTopOfOwnLostPile(ackbarorder);

        //test3: your Admiral's Order without the [Theed Palace] icon does not count
        scn.MoveCardsToDSSideOfTable(plainorder);
        assertEquals(8, scn.GetPower(flagship)); //test3
        scn.MoveCardsToTopOfOwnLostPile(plainorder);

        //test4: your [Theed Palace] Admiral's Order
        scn.MoveCardsToDSSideOfTable(order);
        assertEquals(9, scn.GetPower(flagship)); //test4
    }

    @Test
    public void DaultayDofineTakesGunrayOrHaakoIntoHandFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var gunray = scn.GetDSCard("gunray");
        var haako = scn.GetDSCard("haako");
        var lott = scn.GetDSCard("lott");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dofine);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(gunray, haako, lott);
        scn.DSUseCardAction(dofine, "Take Gunray or Haako into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); //not Lott Dod
        scn.DSChooseCard(haako);
        scn.PassAllResponses();
        assertInHand(haako);
        assertInZone(Zone.RESERVE_DECK, gunray);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(dofine));

        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(dofine));
    }
}
