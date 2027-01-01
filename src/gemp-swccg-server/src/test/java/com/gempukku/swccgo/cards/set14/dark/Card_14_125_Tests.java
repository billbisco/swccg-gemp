package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_125_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("tt9", "14_125");
                    put("aat", "14_121");
                    put("stap", "14_123");
                    put("stap2", "14_123");
                    put("stap3", "14_123");
                    put("infantry", "14_71");
                    put("scout", "8_171");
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
    public void TT9StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tt9").getBlueprint();

        assertEquals("TT-9", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MTT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.VEHICLE);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void TT9HasRoomForFourPassengersAndThreeSTAPs() {
        var scn = GetScenario();
        //test1: 4 passengers
        //test2: a STAP may board until there are three
        var tt9 = scn.GetDSCard("tt9");
        var stap = scn.GetDSCard("stap");
        var stap2 = scn.GetDSCard("stap2");
        var stap3 = scn.GetDSCard("stap3");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tt9);
        assertEquals(4, scn.GetPassengerCapacity(tt9)); //test1
        scn.BoardAsVehicle(tt9, stap, stap2);
        assertEquals(1, scn.gameState().getAvailableVehicleCapacity(tt9)); //test2
        scn.BoardAsVehicle(tt9, stap3);
        assertEquals(0, scn.gameState().getAvailableVehicleCapacity(tt9));
    }

    @Test
    public void TT9MayNotCarryAnotherCombatVehicle() {
        var scn = GetScenario();
        //only a STAP is offered room aboard
        var tt9 = scn.GetDSCard("tt9");
        var stap = scn.GetDSCard("stap");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tt9);
        scn.MoveCardsToDSHand(stap, scout);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);
        scn.DSDeployCard(stap);
        assertTrue(scn.DSHasCardChoiceAvailable(tt9));
        scn.DSChooseCard(dsLocation);
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCard(scout);
        assertFalse(scn.DSHasCardChoiceAvailable(tt9));
    }

    @Test
    public void TT9DeploysSTAPToSameSiteFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        //test1: only a STAP
        //test2: to the same site, once this turn
        //test3: again next turn
        var tt9 = scn.GetDSCard("tt9");
        var stap = scn.GetDSCard("stap");
        var stap2 = scn.GetDSCard("stap2");
        var stap3 = scn.GetDSCard("stap3");
        var infantry = scn.GetDSCard("infantry");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tt9);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToDSHand(stap2, stap3);
        scn.MoveCardsToTopOfDSReserveDeck(stap, infantry);
        scn.DSUseCardAction(tt9);
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(stap);
        scn.DSChooseCard(dsLocation);
        scn.PassAllResponses();
        assertAtLocation(dsLocation, stap); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(tt9));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(tt9)); //test3
    }

    @Test
    public void TT9IsImmuneToAttritionLessThanThreeOrFiveIfYourAATOrSTAPPresent() {
        var scn = GetScenario();
        //test1: less than 3 alone, also with one at another site
        //test2: less than 5 with an AAT
        //test3: less than 5 with a STAP
        var tt9 = scn.GetDSCard("tt9");
        var aat = scn.GetDSCard("aat");
        var stap = scn.GetDSCard("stap");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tt9);
        scn.MoveCardsToLocation(lsLocation, aat, stap);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tt9), scn.epsilon); //test1
        scn.MoveCardsToLocation(dsLocation, aat);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tt9), scn.epsilon); //test2
        scn.MoveCardsToLocation(lsLocation, aat);
        scn.MoveCardsToLocation(dsLocation, stap);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tt9), scn.epsilon); //test3
    }
}
