package com.gempukku.swccgo.cards.set5.dark;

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

public class Card_5_096o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("desanne", "5_96o");
                    put("tatooine", "1_289");
                    put("lambda", "8_168");
                    put("craft", "14_119");
                    put("sentinel", "7_307");
                    put("other", "1_304");
                    put("devastator", "1_301");
                    put("scout", "3_156");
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
    public void CommanderDesanneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("desanne").getBlueprint();

        assertEquals("Commander Desanne", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    @Test
    public void CommanderDesanneAddsTwoToPowerOfAStarship() {
        var scn = GetScenario();
        var desanne = scn.GetDSCard("desanne");
        var tatooine = scn.GetDSCard("tatooine");
        var devastator = scn.GetDSCard("devastator");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        scn.BoardAsPilot(devastator, desanne);
        assertEquals(11, scn.GetPower(devastator));
    }

    @Test
    public void CommanderDesanneDoesNotAddToPowerOfAVehicle() {
        var scn = GetScenario();
        var desanne = scn.GetDSCard("desanne");
        var scout = scn.GetDSCard("scout");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scout);
        scn.BoardAsPilot(scout, desanne);
        assertEquals(3, scn.GetPower(scout));
    }

    private int GetLandingCost(boolean desanneAtSite) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("craft"));
        scn.MoveCardsToLocation(desanneAtSite ? site : scn.GetLSStartingLocation(), scn.GetDSCard("desanne"));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("craft"), "Land");
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetDSCard("craft"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CommanderDesanneMakesLandingToSameLocationFree() {
        assertEquals(1, GetLandingCost(false));
        assertEquals(0, GetLandingCost(true));
    }

    @Test
    public void CommanderDesanneTakesALambdaShuttleOrLandingCraftIntoHandDuringControlPhase() {
        var scn = GetScenario();
        var desanne = scn.GetDSCard("desanne");
        var lambda = scn.GetDSCard("lambda");
        var craft = scn.GetDSCard("craft");
        var sentinel = scn.GetDSCard("sentinel");
        var other = scn.GetDSCard("other");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, desanne);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(lambda, craft, sentinel, other);
        scn.DSUseCardAction(desanne, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount());
        scn.DSChooseCard(lambda);
        scn.PassAllResponses();
        assertInHand(lambda);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(desanne));
    }
}
