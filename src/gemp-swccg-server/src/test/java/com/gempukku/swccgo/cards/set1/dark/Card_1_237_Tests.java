package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_237_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rifle", "1_153");
                    put("corvette", "1_140");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("collateral", "1_237");
                    put("rifle2", "1_312");
                    put("destroyer", "1_302");
                    put("kessel", "1_288");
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
    public void CollateralDamageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("collateral").getBlueprint();

        assertEquals("Collateral Damage", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side initiates battle; Dark Side is the first to respond. */
    private void InitiateBattle(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(location, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.DSAnyDecisionsAvailable());
    }

    @Test
    public void CollateralDamageOpponentChoosesCharacterToLoseIfDestinyIsLessThanNumberOfCharacters() {
        var scn = GetScenario();
        //test1: destiny 1 against two characters: opponent chooses which one is lost
        //test2: only that one is lost, and the Interrupt is a Lost one
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var collateral = scn.GetDSCard("collateral");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(collateral);
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToLocation(dsLocation, luke, trooper, scn.GetDSFiller(1));
        scn.AttachCardsTo(luke, rifle);
        InitiateBattle(scn, dsLocation);
        scn.DSPlayCard(collateral, "Make opponent's character lost");
        scn.PrepareDSDestiny(1);
        scn.PassAllResponses();
        scn.LSExpectDecision("to be lost");
        assertTrue(scn.LSHasCardChoicesAvailable(luke, trooper)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSFiller(1)));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper); //test2
        assertAtLocation(dsLocation, luke, scn.GetDSFiller(1));
        assertInZone(Zone.LOST_PILE, collateral);
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void CollateralDamageDoesNothingIfDestinyEqualsNumberOfCharacters() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var collateral = scn.GetDSCard("collateral");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(collateral);
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToLocation(dsLocation, luke, trooper, scn.GetDSFiller(1));
        scn.AttachCardsTo(trooper, rifle);
        InitiateBattle(scn, dsLocation);
        scn.DSPlayCard(collateral);
        scn.PrepareDSDestiny(2);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertAtLocation(dsLocation, luke, trooper);
        assertInZone(Zone.LOST_PILE, collateral);
    }

    @Test
    public void CollateralDamageCountsOnlyOpponentsCharacters() {
        var scn = GetScenario();
        //two opponent's characters and three of yours: destiny 2 is not less than 2
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var collateral = scn.GetDSCard("collateral");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(collateral);
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToLocation(dsLocation, luke, trooper, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.AttachCardsTo(trooper, rifle);
        InitiateBattle(scn, dsLocation);
        scn.DSPlayCard(collateral);
        scn.PrepareDSDestiny(2);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertAtLocation(dsLocation, luke, trooper);
    }

    @Test
    public void CollateralDamageMayBePlayedWhenYouInitiateBattle() {
        var scn = GetScenario();
        //test1: not before a battle has begun
        //test2: also in a battle you started
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var collateral = scn.GetDSCard("collateral");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(collateral);
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToLocation(dsLocation, luke, trooper, scn.GetDSFiller(1));
        scn.AttachCardsTo(trooper, rifle);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(collateral)); //test1
        scn.DSUseCardAction(dsLocation, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(collateral)); //test2
    }

    @Test
    public void CollateralDamageRequiresOpponentToHaveTwoCharacters() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var collateral = scn.GetDSCard("collateral");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(collateral);
        scn.MoveCardsToLocation(dsLocation, luke, scn.GetDSFiller(1));
        scn.AttachCardsTo(luke, rifle);
        InitiateBattle(scn, dsLocation);
        assertFalse(scn.DSCardPlayAvailable(collateral));
    }

    @Test
    public void CollateralDamageRequiresOpponentToHaveWeapon() {
        var scn = GetScenario();
        //a weapon of yours does not count
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var collateral = scn.GetDSCard("collateral");
        var rifle2 = scn.GetDSCard("rifle2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(collateral);
        scn.MoveCardsToLocation(dsLocation, luke, leia, scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSFiller(1), rifle2);
        InitiateBattle(scn, dsLocation);
        assertFalse(scn.DSCardPlayAvailable(collateral));
    }

    @Test
    public void CollateralDamageMayNotBePlayedAtSystem() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var corvette = scn.GetLSCard("corvette");
        var leia = scn.GetLSCard("leia");
        var collateral = scn.GetDSCard("collateral");
        var destroyer = scn.GetDSCard("destroyer");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveCardsToDSHand(collateral);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, corvette, destroyer);
        scn.BoardAsPassenger(corvette, luke, leia);
        scn.AttachCardsTo(luke, rifle);
        InitiateBattle(scn, kessel);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.DSCardPlayAvailable(collateral));
    }
}
