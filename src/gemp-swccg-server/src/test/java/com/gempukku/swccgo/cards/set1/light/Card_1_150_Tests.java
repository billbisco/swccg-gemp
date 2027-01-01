package com.gempukku.swccgo.cards.set1.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sandcrawler */
public class Card_1_150_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_150"); // Sandcrawler
                    put("jawa", "1_12"); // Jawa
                    put("tiinn", "15_15"); // Tiinn
                    put("mos", "1_133"); // Tatooine: Mos Eisley
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("deathstar", "1_124"); // Death Star: Docking Bay 327
                    put("naboobay", "12_82"); // Naboo: Theed Palace Docking Bay
                    put("driver", "6_10"); // Devaronian
                }},
                new HashMap<>() {{
                    put("jawa", "1_182"); // Jawa
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SandcrawlerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sandcrawler", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.SANDCRAWLER);
        }});
        assertEquals(1, card.getPilotCapacity());
        assertEquals(7, card.getPassengerCapacity());
    }

    @Test
    public void SandcrawlerDeploysOnlyToTatooineSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mos"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("mos")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("mos"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("mos"), scn.GetLSCard("card"));
    }

    @Test
    public void SandcrawlerMayNotMoveToMobileSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetLSCard("naboobay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("driver"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(6);
        scn.LSUseCardAction(scn.GetLSCard("bay"), "transit");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("naboobay")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("deathstar")));
    }

    @Test
    public void SandcrawlerAddsOneToForfeitOfEachJawaAtSameExteriorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mos"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSCard("mos"), scn.GetLSCard("card"), scn.GetLSCard("jawa"), scn.GetDSCard("jawa"), scn.GetLSCard("driver"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("tiinn"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("driver"));
        assertEquals(1 + 1, scn.GetForfeit(scn.GetLSCard("jawa")));
        assertEquals(1 + 1, scn.GetForfeit(scn.GetDSCard("jawa")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("tiinn")));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("driver")));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("card"), scn.GetLSCard("jawa"));
        assertEquals(1, scn.GetForfeit(scn.GetLSCard("jawa")));
    }
}
