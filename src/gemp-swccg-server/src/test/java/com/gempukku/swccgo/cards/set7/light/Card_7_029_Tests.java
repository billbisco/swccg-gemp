package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("naytaan", "7_29");
                    put("red9", "7_148");
                    put("red2", "2_70");
                    put("clakdor", "2_60");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LieutenantNaytaanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("naytaan").getBlueprint();

        assertEquals("Lieutenant Naytaan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.REBEL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void LieutenantNaytaanAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var naytaan = scn.GetLSCard("naytaan");
        var red2 = scn.GetLSCard("red2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, red2);
        scn.BoardAsPilot(red2, naytaan);
        assertEquals(red2.getBlueprint().getPower() + 2, scn.GetPower(red2), scn.epsilon);
    }

    /** Light Side battles at Dantooine with Naytaan piloting; returns its total power once destinies are drawn. */
    private float TotalPowerInBattle(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var naytaan = scn.GetLSCard("naytaan");
        var destroyer = scn.GetDSCard("destroyer");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, starship, destroyer);
        scn.BoardAsPilot(starship, naytaan);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        scn.PassDestinyDrawResponses();
        return scn.GetLSTotalPower();
    }

    @Test
    public void LieutenantNaytaanAddsOneDestinyToTotalPowerOnlyWhenPilotingRed9() {
        var scn = GetScenario();
        var red9 = scn.GetLSCard("red9");

        scn.StartGame();
        float power = TotalPowerInBattle(scn, red9);
        assertEquals(scn.GetPower(red9) + 3, power, scn.epsilon);
    }

    @Test
    public void LieutenantNaytaanDoesNotAddDestinyToPowerWhenPilotingAnotherStarship() {
        var scn = GetScenario();
        var red2 = scn.GetLSCard("red2");

        scn.StartGame();
        float power = TotalPowerInBattle(scn, red2);
        assertEquals(scn.GetPower(red2), power, scn.epsilon);
    }

    @Test
    public void LieutenantNaytaanAddsOneToYourForceDrainsAtClakdorVIISystem() {
        var scn = GetScenario();
        //test1: at the system +1
        //test2: not elsewhere
        var naytaan = scn.GetLSCard("naytaan");
        var red2 = scn.GetLSCard("red2");
        var clakdor = scn.GetLSCard("clakdor");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(clakdor);
        scn.MoveCardsToLocation(clakdor, corvette);
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), clakdor, scn.LS);
        scn.MoveCardsToLocation(clakdor, red2);
        scn.BoardAsPilot(red2, naytaan);
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), clakdor, scn.LS), scn.epsilon); //test1
        scn.MoveCardsToLocation(dsLocation, corvette);
        float other = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsLocation, scn.LS);
        scn.MoveCardsToLocation(dsLocation, red2);
        assertEquals(other, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsLocation, scn.LS), scn.epsilon); //test2
    }
}
