package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Hidden Base */
public class Card_7_136d_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dantooine2", "1_122");
                    put("kessel", "1_126");
                    put("tatooine", "1_127");
                    put("yavin", "1_135");
                    put("kashyyyk", "2_64");
                    put("ralltiir", "2_65");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                HiddenBaseSetup,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void HiddenBaseDecipherErrataStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hidden Base", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side starts with Hidden Base and picks Dantooine from the Reserve Deck as its indicator. */
    private static final StartingSetup HiddenBaseSetup = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("card", "7_136d"); // Hidden Base
                put("rendezvous", "7_123"); // Rendezvous Point
                put("dantooine", "1_122"); // Dantooine
            }};
        }

        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("dantooine"));
        }
    };

    @Test
    public void HiddenBaseDecipherErrataDeploysRendezvousPointAndPlacesPlanetSystemFaceDown() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("rendezvous"));
        assertEquals(1, scn.GetStackedCards(scn.GetLSCard("card")).size());
        assertFalse(scn.GetLSCard("card").isFlipped());
    }

    @Test
    public void HiddenBaseDecipherErrataMayDeployOneSystemFromReserveDeckEachDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("kessel"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy"));
    }

    @Test
    public void HiddenBaseDecipherErrataMayFlipOnlyAfterFiveBattlegroundSystemsAndHiddenBaseSystemAreDeployed() {
        //test1: the Hidden Base system and four battleground systems; test2: a fifth battleground system
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(GetHiddenBaseSystem(scn), scn.GetLSCard("kessel"), scn.GetLSCard("tatooine"), scn.GetLSCard("yavin"), scn.GetLSCard("kashyyyk"), scn.GetLSCard("ralltiir"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (var system : new PhysicalCardImpl[]{GetHiddenBaseSystem(scn), scn.GetLSCard("kessel"), scn.GetLSCard("tatooine"), scn.GetLSCard("yavin"), scn.GetLSCard("kashyyyk")}) {
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Flip"));
            scn.LSDeployCard(system);
            scn.PassAllResponses();
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Flip")); //test1
        scn.LSDeployCard(scn.GetLSCard("ralltiir"));
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Flip"); //test2
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("card").isFlipped());
    }

    /** The Dantooine that was not placed face down. */
    private PhysicalCardImpl GetHiddenBaseSystem(VirtualTableScenario scn) {
        return scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("dantooine")) ? scn.GetLSCard("dantooine2") : scn.GetLSCard("dantooine");
    }
}
