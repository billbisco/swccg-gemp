package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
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

/** Lando Calrissian */
public class Card_5_099_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lando", "5_5"); // Lando Calrissian
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("bay", "5_169"); // Cloud City: East Platform (Docking Bay)
                    put("tower", "5_172"); // Cloud City: Security Tower
                    put("sabacc", "6_156"); // Jabba's Palace Sabacc
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("car", "5_178"); // Cloud Car
                    put("trooper", "1_194"); // Stormtrooper
                    put("card", "5_99"); // Lando Calrissian
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LandoCalrissianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lando Calrissian", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
        }});
    }

    @Test
    public void LandoCalrissianDeploysOnlyOnCloudCity() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tower"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("tower"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tower"), scn.GetDSCard("card"));
    }

    @Test
    public void LandoCalrissianAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("car"));
        scn.BoardAsPilot(scn.GetDSCard("car"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("car")));
    }

    /** Dark Side's sabacc total after Lando's text is used with this choice; the cards are 5 and 4. */
    private int Total(String choice) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sabacc"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSDestiny(5), scn.GetDSDestiny(4));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSPlayCard(scn.GetDSCard("sabacc"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponsesUntil("Do you want to draw another sabacc card?");
        scn.LSChooseNo();
        scn.DSChooseNo();
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"), choice);
        for (int i = 0; i < 4 && scn.GetCurrentDecision().getText().contains("ptional responses") && scn.GetDSSabaccTotal() == 5 + 4; ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn.GetDSSabaccTotal();
    }

    @Test
    public void LandoCalrissianMayAddOrSubtractOneWhenPlayingSabacc() {
        assertEquals(5 + 4 + 1, Total("Add 1"));
        assertEquals(5 + 4 - 1, Total("Subtract 1"));
    }

    @Test
    public void LandoCalrissianCanBeReplacedByOpponentWithALightSideLandoAtASite() {
        var scn = GetScenario();
        scn.StartGame();
        var tower = scn.GetDSCard("tower");
        scn.MoveLocationToTable(tower);
        scn.MoveCardsToLocation(tower, scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lando"));
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("lando"), "Convert");
        scn.LSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(tower, scn.GetLSCard("lando"));
        assertFalse(scn.GetDSCard("card").getZone().isInPlay());
    }
}
