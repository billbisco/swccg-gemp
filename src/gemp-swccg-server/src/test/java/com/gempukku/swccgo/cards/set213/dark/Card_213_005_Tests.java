package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Eighth Brother */
public class Card_213_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "213_5"); // Eighth Brother
                    put("fifth", "213_6"); // Fifth Brother
                    put("ninth", "213_11"); // Ninth Sister
                    put("mosEisley", "1_295"); // Tatooine: Mos Eisley
                    put("hatred", "1_249"); // Imperial Barrier
                    put("avenger", "4_172"); // TIE Avenger
                    put("tatooine", "1_289"); // Tatooine
                    put("trooper", "1_194"); // Stormtrooper
                    put("saber", "1_314"); // Dark Jedi Lightsaber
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
    public void EighthBrotherStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Eighth Brother", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INQUISITOR);
        }});
        assertEquals(Species.TERRELIAN_JANGO_JUMPER, card.getSpecies());
    }

    @Test
    public void EighthBrotherAddsTwoToPowerOfStarshipHePilots() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var avenger = scn.GetDSCard("avenger");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, avenger);
        scn.BoardAsPilot(avenger, card);
        assertEquals(2 + 2, scn.GetPower(avenger));
    }

    @Test
    public void EighthBrotherDeploysAsReactToSiteOfHatredCard() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        InitiateBattle(scn, true);
        scn.DSUseCardAction(card);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card);
    }

    @Test
    public void EighthBrotherDoesNotReactWithoutHatredCard() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var mosEisley = scn.GetDSCard("mosEisley");

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, card);
        InitiateBattle(scn, false);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); // no response was offered
    }

    @Test
    public void EighthBrotherMovesAsReactToSiteOfHatredCard() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, card);
        InitiateBattle(scn, true);
        scn.DSUseCardAction(card);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card);
    }

    @Test
    public void EighthBrotherReturnsYourInquisitorHereAndCardsOnItToHandDuringMovePhase() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var fifth = scn.GetDSCard("fifth");
        var ninth = scn.GetDSCard("ninth");
        var trooper = scn.GetDSCard("trooper");
        var saber = scn.GetDSCard("saber");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, fifth, trooper);
        scn.MoveCardsToLocation(lsSite, ninth);
        scn.AttachCardsTo(fifth, saber);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(card, "Return");
        assertTrue(scn.DSHasCardChoicesAvailable(card, fifth));
        assertTrue(scn.DSHasCardChoicesNotAvailable(trooper, ninth));
        scn.DSChooseCard(fifth);
        scn.PassAllResponses();
        assertInHand(fifth, saber);
        scn.LSPass();
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(card, "Return"));
    }

    @Test
    public void EighthBrotherDoesNotReturnOpponentsInquisitor() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var fifth = scn.GetDSCard("fifth");
        var ninth = scn.GetDSCard("ninth");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, fifth, ninth);
        fifth.setOwner(VirtualTableScenario.LS);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(card, "Return");
        assertTrue(scn.DSHasCardChoicesAvailable(card, ninth));
        assertTrue(scn.DSHasCardChoiceNotAvailable(fifth));
    }

    @Test
    public void EighthBrotherReturnsNobodyWhileAlone() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(card, "Return"));
    }

    private void InitiateBattle(VirtualTableScenario scn, boolean withHatredCard) {
        var luke = scn.GetLSCard("luke");
        var hatred = scn.GetDSCard("hatred");
        var dsSite = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsSite, luke, scn.GetDSCard("trooper"));
        if (withHatredCard) {
            scn.StackCardsFaceDownOn(luke, hatred);
            hatred.setHatredCard(true);
        }
        scn.EnsureDSForcePile(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
    }
}
