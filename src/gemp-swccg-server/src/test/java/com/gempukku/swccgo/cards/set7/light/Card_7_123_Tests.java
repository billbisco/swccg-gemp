package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertFalse;

public class Card_7_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rendezvous", "7_123");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("tie", "1_304");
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
    public void RendezvousPointStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rendezvous").getBlueprint();

        assertEquals("Rendezvous Point", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.SPACE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RendezvousPointYourStarshipsDeployForTwoLessAndMayNotForceDrain() {
        var scn = GetScenario();
        var rendezvous = scn.GetLSCard("rendezvous");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        //test1: X-wing deploys for 2 - 2; test2: neither player may Force drain here
        scn.MoveLocationToTable(rendezvous);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(rendezvous);
        scn.PassAllResponses();
        assertAtLocation(rendezvous, xwing);
        assertEquals(force, scn.GetLSForcePileCount()); //test1
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSForceDrainAvailable(rendezvous)); //test2
    }

    @Test
    public void RendezvousPointYourStarshipsAreHyperspeedPlusTwoMovingToOrFromHere() {
        var scn = GetScenario();
        var rendezvous = scn.GetLSCard("rendezvous");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        //test1: parsec 13 to 7 or 13 to 6 needs more than the X-wing's hyperspeed of 5
        scn.MoveLocationToTable(rendezvous);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(rendezvous, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        System.out.println("DBG " + tatooine.getBlueprint().getParsec());
        scn.LSUseCardAction(xwing, "hyperspeed");
        scn.LSChooseCard(tatooine);
        scn.PassAllResponses();
        assertAtLocation(tatooine, xwing);
    }
}
