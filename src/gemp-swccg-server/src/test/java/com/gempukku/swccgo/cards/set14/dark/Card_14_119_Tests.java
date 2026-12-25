package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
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

public class Card_14_119_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("craft", "14_119");
                    put("mtt", "14_122");
                    put("tatooine", "1_289");
                    put("bay", "1_291");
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
    public void TradeFederationLandingCraftStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("craft").getBlueprint();

        assertEquals("Trade Federation Landing Craft", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(2, card.getPilotCapacity());
        assertEquals(6, card.getVehicleCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.STARSHIP);
            add(Icon.TRADE_FEDERATION);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    @Test
    public void TradeFederationLandingCraftDeploysAndMovesLikeAStarfighter() {
        var scn = GetScenario();
        var craft = scn.GetDSCard("craft");
        var tatooine = scn.GetDSCard("tatooine");
        var bay = scn.GetDSCard("bay");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToDSHand(craft);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(craft);
        assertTrue(scn.DSHasCardChoicesAvailable(tatooine, bay));
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(craft, "Land");
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, craft);
    }

    @Test
    public void TradeFederationLandingCraftTakesAnMTTIntoHandWhileAtASiteOncePerDeployPhase() {
        var scn = GetScenario();
        var craft = scn.GetDSCard("craft");
        var mtt = scn.GetDSCard("mtt");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, craft);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(mtt);
        scn.DSUseCardAction(craft, "Take card into hand");
        scn.PassAllResponses();
        scn.DSChooseCard(mtt);
        scn.PassAllResponses();
        assertInHand(mtt);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(craft, "Take card into hand"));
    }

    @Test
    public void TradeFederationLandingCraftTakesNothingWhileAtASystem() {
        var scn = GetScenario();
        var craft = scn.GetDSCard("craft");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, craft);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(craft));
    }
}
