package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

/** Leia's Resistance Transport */
public class Card_213_058_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_58"); // Leia's Resistance Transport
                    put("holdo", "211_55"); // Vice Admiral Holdo
                    put("rose", "209_11"); // Rose Tico
                    put("poe", "204_8"); // Poe Dameron
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LeiasResistanceTransportStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Leia's Resistance Transport", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.RESISTANCE);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void LeiasResistanceTransportDeploysFemaleResistanceLeaderAboardForTwoLess() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var holdo = scn.GetLSCard("holdo");

        scn.StartGame();
        int used = DeployTransportWith(scn, "holdo");
        assertTrue(scn.IsAboard(card, holdo));
        assertEquals(3 - 2, used);
    }

    @Test
    public void LeiasResistanceTransportDeploysOtherFemaleResistanceCharacterAboardForItsFullCost() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var rose = scn.GetLSCard("rose");

        scn.StartGame();
        int used = DeployTransportWith(scn, "rose");
        assertTrue(scn.IsAboard(card, rose));
        assertEquals(1, used);
    }

    @Test
    public void LeiasResistanceTransportDeploysToDockingBayAndTakesOffLikeStarfighter() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var bay = scn.GetLSCard("bay");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertAtLocation(bay, card);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(card, "Take off");
        scn.LSChooseCard(tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, card);
    }

    @Test
    public void LeiasResistanceTransportHasPrintedCapacitiesAndAbilityOfTwo() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        assertEquals(2, scn.GetLSAbilityAtLocation(lsSite));
        assertEquals(2, card.getBlueprint().getPilotCapacity());
        assertEquals(5, card.getBlueprint().getPassengerCapacity());
    }

    private int DeployTransportWith(VirtualTableScenario scn, String passenger) {
        var card = scn.GetLSCard("card");
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("holdo"), scn.GetLSCard("rose"), scn.GetLSCard("poe"));
        scn.LSDeployCard(card);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard(passenger));
        scn.PassAllResponses();
        scn.LSChooseOption("Passenger");
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }
}
