package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_6_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rayc", "6_34");
                    put("xwing", "1_147");
                    put("ywing", "1_147");
                    put("squadron", "1_146");
                    put("rycar", "1_63");
                    put("field", "4_81");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("roll", "1_270");
                    put("sector", "4_155");
                    put("tiePilot", "1_180");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void RaycRyjerdStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rayc").getBlueprint();

        assertEquals("Rayc Ryjerd", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void RaycRyjerdAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var rayc = scn.GetLSCard("rayc");
        var ywing = scn.GetLSCard("ywing");
        var rycar = scn.GetLSCard("rycar");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ywing);
        int power = scn.GetPower(ywing);
        scn.BoardAsPilot(ywing, rayc);
        assertEquals(power + 2, scn.GetPower(ywing));
        scn.AttachCardsTo(rayc, rycar);
        assertEquals(power + 4, scn.GetPower(ywing));
    }

    private VirtualTableScenario DrawAnAsteroidSectorForAsteroidDestiny(boolean raycPiloting) {
        var scn = GetScenario();
        var field = scn.GetLSCard("field");
        var ywing = scn.GetLSCard("ywing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(field);
        scn.MoveCardsToLocation(field, ywing, scn.GetDSCard("tie"));
        if (raycPiloting)
            scn.BoardAsPilot(ywing, scn.GetLSCard("rayc"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("sector"));
        scn.DSUseCardAction(ywing, "asteroid");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void RaycRyjerdKeepsHisStarfighterFromBeingLostToAnAsteroidSector() {
        var scn = DrawAnAsteroidSectorForAsteroidDestiny(true);
        assertAtLocation(scn.GetLSCard("field"), scn.GetLSCard("ywing"));
        scn = DrawAnAsteroidSectorForAsteroidDestiny(false);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("ywing"));
    }

    @Test
    public void RaycRyjerdMakesStarfighterHePilotsImmuneToTallonRoll() {
        var scn = GetScenario();
        var rayc = scn.GetLSCard("rayc");
        var ywing = scn.GetLSCard("ywing");
        var squadron = scn.GetLSCard("squadron");
        var tie = scn.GetDSCard("tie");
        var roll = scn.GetDSCard("roll");
        var tiePilot = scn.GetDSCard("tiePilot");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, ywing, squadron, tie);
        scn.BoardAsPilot(tie, tiePilot);
        scn.BoardAsPilot(ywing, rayc);
        scn.MoveCardsToDSHand(roll);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(roll);
        scn.DSChooseCard(tie);
        assertTrue(scn.DSHasCardChoiceAvailable(squadron));
        assertTrue(scn.DSHasCardChoiceNotAvailable(ywing));
    }
}
