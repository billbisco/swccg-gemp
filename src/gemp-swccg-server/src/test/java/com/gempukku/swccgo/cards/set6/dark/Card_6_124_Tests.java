package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Taym Dren-garen */
public class Card_6_124_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rescue", "5_59"); // Off The Edge
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("bones", "2_122"); // Krayt Dragon Bones
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("raider", "1_196"); // Tusken Raider
                    put("raider2", "1_196"); // Tusken Raider
                    put("cell", "1_286"); // Death Star: Level 4 Military Corridor
                    put("card", "6_124"); // Taym Dren-garen
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TaymDrenGarenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Taym Dren-garen", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void TaymDrenGarenMakesTuskenRaidersPowerThreeAndAddsForfeitAtAudienceChamber() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("raider"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(1, scn.GetPower(scn.GetDSCard("raider")));
        assertEquals(1, scn.GetForfeit(scn.GetDSCard("raider")));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("card"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("raider")));
        assertEquals(1 + 2, scn.GetForfeit(scn.GetDSCard("raider")));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
        // "Power = 3" also with another Tusken Raider, which would add 1
        scn.MoveCardsToLocation(site, scn.GetDSCard("raider2"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("raider")));
    }

    /** Light Side draws a destiny of 1 with Off The Edge: Krayt Dragon Bones makes Dark Side lose 1 Force, unless canceled. */
    private VirtualTableScenario OpponentDraws(boolean onTatooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cell"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bones"));
        scn.MoveCardsToLocation(onTatooine ? scn.GetDSStartingLocation() : scn.GetDSCard("cell"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        return scn;
    }

    @Test
    public void TaymDrenGarenMayCancelAResultOfKraytDragonBonesOnTatooine() {
        var scn = OpponentDraws(true);
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel result");
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        var elsewhere = OpponentDraws(false);
        assertFalse(ResponseSteps.isOfferedInResponses(elsewhere, elsewhere.GetDSCard("card")));
        assertTrue(elsewhere.AwaitingDSForceLossPayment());
    }
}
