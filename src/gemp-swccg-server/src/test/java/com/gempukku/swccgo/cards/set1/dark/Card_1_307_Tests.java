package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_307_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bantha", "1_307");
                    put("tusken", "1_196");
                    put("trooper", "1_194");
                    put("eisley", "1_295");
                    put("cantina", "1_290");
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
    public void BanthaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bantha").getBlueprint();

        assertEquals("Bantha", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CREATURE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.VEHICLE_SITE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BANTHA);
        }});
    }

    @Test
    public void BanthaHasAbilityOfOneHalfAndCarriesTwoPassengers() {
        var scn = GetScenario();
        var bantha = scn.GetDSCard("bantha");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: ability; test2: passenger capacity; test3: no pilot
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, bantha);
        assertEquals(0.5, scn.game().getModifiersQuerying().getAbility(scn.gameState(), bantha), scn.epsilon); //test1
        assertEquals(2, scn.GetPassengerCapacity(bantha)); //test2
        assertEquals(0, scn.game().getGameState().getAvailablePilotCapacity(scn.game().getModifiersQuerying(), bantha, trooper)); //test3
    }

    @Test
    public void BanthaAddsOneToPowerOfTuskenRaidersAtSameExteriorSite() {
        var scn = GetScenario();
        var bantha = scn.GetDSCard("bantha");
        var tusken = scn.GetDSCard("tusken");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        //test1: same exterior site; test2: other characters; test3: different site; test4: same interior site
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(dsSite, bantha, tusken, trooper);
        assertEquals(2, scn.GetPower(tusken)); //test1
        assertEquals(1, scn.GetPower(trooper)); //test2
        scn.MoveCardsToLocation(cantina, tusken);
        assertEquals(1, scn.GetPower(tusken)); //test3
        int inCantina = scn.GetPower(tusken);
        scn.MoveCardsToLocation(cantina, bantha);
        assertEquals(inCantina, scn.GetPower(tusken)); //test4
    }

    @Test
    public void BanthaMovesAsReactToBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var bantha = scn.GetDSCard("bantha");
        var trooper = scn.GetDSCard("trooper");
        var eisley = scn.GetDSCard("eisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, trooper, luke);
        scn.MoveCardsToLocation(dsSite, bantha);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSInitiateBattle(eisley);
        scn.PassForceUseResponses();
        scn.DSUseCardAction(bantha);
        scn.DSChooseCard(eisley);
        scn.PassAllResponses();
        assertAtLocation(eisley, bantha);
        assertTrue(scn.IsParticipatingInBattle(bantha));
    }

    @Test
    public void BanthaMovesAsReactToForceDrain() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var bantha = scn.GetDSCard("bantha");
        var eisley = scn.GetDSCard("eisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, luke);
        scn.MoveCardsToLocation(dsSite, bantha);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.LSForceDrainAt(eisley);
        scn.DSUseCardAction(bantha);
        scn.DSChooseCard(eisley);
        scn.PassAllResponses();
        assertAtLocation(eisley, bantha);
    }
}
