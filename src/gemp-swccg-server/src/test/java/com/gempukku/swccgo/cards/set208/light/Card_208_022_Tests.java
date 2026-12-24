package com.gempukku.swccgo.cards.set208.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("sighting", "208_22");
                    put("yavin", "1_135");
                    put("briefing", "2_67");
                    put("ruins", "2_68");
                    put("throne", "1_138");
                    put("warroom", "1_139");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("rebel3", "1_28");
                    put("rebel4", "1_28");
                    put("corvette", "1_140");
                    put("speeder", "3_69");
                    put("jawa", "1_12");
                    put("perimeter", "3_56");
                }},
                new HashMap<>()
                {{
                    put("walker", "3_155");
                    put("scout", "8_171");
                    put("cold", "3_113");
                    put("trooper", "1_194");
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
    public void WalkerSightingStatsAndKeywordsAreCorrect() {
        /**
         * Title: Walker Sighting
         * Side: Light
         * Type: Interrupt
         * Subtype: Used Interrupt
         * Uniqueness: Unique
         * Destiny: 3
         * Lore: “Echo station, 3TA. We have spotted Imperial walkers.” A Rebel tactic is to put as much ground as possible between walkers and Rebel troops, allowing time to prepare a defense.
         * Game Text: Cancel Too Cold For Speeders. OR Unless opponent’s AT-AT or AT-ST at a battleground site,
         *              retrieve 1 Force for each Rebel Base location you control (limit 3). OR Your Rebels and T-47s
         *              at sites where opponent has an AT-AT or AT-ST are power +2 for remainder of turn.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("sighting").getBlueprint();

        assertEquals("Walker Sighting", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.INTERRUPT, card.getCardCategory());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_8);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WalkerSightingCancelsTooColdForSpeedersOnTable() {
        var scn = GetScenario();

        var sighting = scn.GetLSCard("sighting");
        var cold = scn.GetDSCard("cold");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(cold);
        scn.MoveCardsToLSHand(sighting);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(sighting, "Cancel");
        scn.LSChooseCard(cold);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, cold);
        assertInZone(Zone.USED_PILE, sighting);
    }

    @Test
    public void WalkerSightingCancelsTooColdForSpeedersBeingPlayed() {
        var scn = GetScenario();

        var sighting = scn.GetLSCard("sighting");
        var cold = scn.GetDSCard("cold");

        scn.StartGame();

        scn.MoveCardsToDSHand(cold);
        scn.MoveCardsToLSHand(sighting);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(cold);
        scn.PassForceUseResponses();
        scn.LSPlayCard(sighting);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, cold);
    }

    @Test
    public void WalkerSightingRetrievesOneForceForEachRebelBaseLocationControlled() {
        var scn = GetScenario();

        var sighting = scn.GetLSCard("sighting");
        var briefing = scn.GetLSCard("briefing");
        var ruins = scn.GetLSCard("ruins");
        var jawa = scn.GetLSCard("jawa");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var rebel3 = scn.GetLSCard("rebel3");
        var yavin = scn.GetLSCard("yavin");
        var speeder = scn.GetLSCard("speeder");
        var corvette = scn.GetLSCard("corvette");
        var chasm = scn.GetLSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(briefing);
        scn.MoveLocationToTable(ruins);
        scn.MoveCardsToLocation(briefing, rebel);
        scn.MoveCardsToLocation(ruins, rebel2);
        scn.MoveCardsToLocation(chasm, rebel3);
        scn.MoveCardsToTopOfOwnLostPile(jawa, speeder, corvette);
        scn.MoveCardsToLSHand(sighting);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(sighting, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void WalkerSightingRetrievesAtMostThreeForce() {
        var scn = GetScenario();

        var sighting = scn.GetLSCard("sighting");
        var briefing = scn.GetLSCard("briefing");
        var ruins = scn.GetLSCard("ruins");
        var throne = scn.GetLSCard("throne");
        var warroom = scn.GetLSCard("warroom");
        var jawa = scn.GetLSCard("jawa");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var rebel3 = scn.GetLSCard("rebel3");
        var rebel4 = scn.GetLSCard("rebel4");
        var yavin = scn.GetLSCard("yavin");
        var speeder = scn.GetLSCard("speeder");
        var corvette = scn.GetLSCard("corvette");
        var perimeter = scn.GetLSCard("perimeter");

        scn.StartGame();

        scn.MoveLocationToTable(briefing);
        scn.MoveLocationToTable(ruins);
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(briefing, rebel);
        scn.MoveCardsToLocation(ruins, rebel2);
        scn.MoveCardsToLocation(throne, rebel3);
        scn.MoveCardsToLocation(perimeter, rebel4);
        scn.MoveCardsToTopOfOwnLostPile(jawa, speeder, corvette, yavin);
        scn.MoveCardsToLSHand(sighting);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(sighting, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void WalkerSightingCountsHothAndIgnoresUncontrolledLocations() {
        var scn = GetScenario();

        var sighting = scn.GetLSCard("sighting");
        var ruins = scn.GetLSCard("ruins");
        var perimeter = scn.GetLSCard("perimeter");
        var jawa = scn.GetLSCard("jawa");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var speeder = scn.GetLSCard("speeder");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveLocationToTable(ruins);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, rebel);
        scn.MoveCardsToLocation(ruins, rebel2, trooper);
        scn.MoveCardsToTopOfOwnLostPile(jawa, speeder);
        scn.MoveCardsToLSHand(sighting);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(sighting, "Retrieve");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void WalkerSightingDoesNotRetrieveWhileOpponentsWalkerAtBattlegroundSite() {
        var scn = GetScenario();

        var sighting = scn.GetLSCard("sighting");
        var briefing = scn.GetLSCard("briefing");
        var jawa = scn.GetLSCard("jawa");
        var rebel = scn.GetLSCard("rebel");
        var perimeter = scn.GetLSCard("perimeter");
        var walker = scn.GetDSCard("walker");

        scn.StartGame();

        scn.MoveLocationToTable(briefing);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(briefing, rebel);
        scn.MoveCardsToLocation(perimeter, walker);
        scn.MoveCardsToTopOfOwnLostPile(jawa);
        scn.MoveCardsToLSHand(sighting);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(sighting));
        //test: at a non-battleground site the walker does not matter
        scn.MoveCardsToLocation(scn.GetLSCard("briefing"), walker);
        scn.LSPass();
        scn.DSPass();
        scn.MoveLocationToTable(scn.GetLSCard("ruins"));
        scn.MoveCardsToLocation(scn.GetLSCard("ruins"), scn.GetLSCard("rebel2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(sighting, "Retrieve"));
    }

    @Test
    public void WalkerSightingDoesNotRetrieveWhileOpponentsScoutWalkerAtBattlegroundSite() {
        var scn = GetScenario();

        var sighting = scn.GetLSCard("sighting");
        var briefing = scn.GetLSCard("briefing");
        var jawa = scn.GetLSCard("jawa");
        var rebel = scn.GetLSCard("rebel");
        var perimeter = scn.GetLSCard("perimeter");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();

        scn.MoveLocationToTable(briefing);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(briefing, rebel);
        scn.MoveCardsToLocation(perimeter, scout);
        scn.MoveCardsToTopOfOwnLostPile(jawa);
        scn.MoveCardsToLSHand(sighting);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(sighting));
    }

    @Test
    public void WalkerSightingAddsTwoToPowerOfRebelsAndSnowspeedersWhereWalkerIs() {
        var scn = GetScenario();

        var sighting = scn.GetLSCard("sighting");
        var ruins = scn.GetLSCard("ruins");
        var perimeter = scn.GetLSCard("perimeter");
        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var speeder = scn.GetLSCard("speeder");
        var jawa = scn.GetLSCard("jawa");
        var walker = scn.GetDSCard("walker");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveLocationToTable(ruins);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(perimeter, rebel, speeder, jawa, walker, trooper);
        scn.MoveCardsToLocation(ruins, rebel2);
        scn.MoveCardsToLSHand(sighting);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int rebelPower = scn.GetPower(rebel);
        int speederPower = scn.GetPower(speeder);
        int jawaPower = scn.GetPower(jawa);
        scn.LSPlayCard(sighting, "power +2");
        scn.PassAllResponses();
        //test1: Rebels and T-47s there
        assertEquals(rebelPower + 2, scn.GetPower(rebel));
        assertEquals(speederPower + 2, scn.GetPower(speeder));
        //test2: other cards, other sites and opponent's cards
        assertEquals(jawaPower, scn.GetPower(jawa));
        assertEquals(1, scn.GetPower(rebel2));
        assertEquals(1, scn.GetPower(trooper));
        //test3: only this turn
        scn.SkipToDSTurn();
        assertEquals(rebelPower, scn.GetPower(rebel));
    }
}
