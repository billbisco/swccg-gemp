package com.gempukku.swccgo.cards.set7.light;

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

import static org.junit.Assert.assertEquals;

/** Incom Engineer */
public class Card_7_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_22"); // Incom Engineer
                    put("engineer2", "7_22"); // Incom Engineer
                    put("luke", "1_19"); // Luke Skywalker
                    put("red3", "1_145"); // Red 3
                    put("xwing", "1_146"); // X-wing
                    put("speeder", "3_69"); // Snowspeeder
                    put("zfighter", "106_9"); // Z-95 Headhunter
                    put("falcon", "1_143"); // Millennium Falcon
                    put("awing", "9_62"); // A-wing
                    put("droid", "3_24"); // WED-1016 'Techie' Droid
                    put("yavin", "1_135"); // Yavin 4
                    put("bay", "1_136"); // Yavin 4: Docking Bay
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IncomEngineerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Incom Engineer", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Yavin 4 and its docking bay are on table with the Engineer at the docking bay. */
    private VirtualTableScenario GetEngineerAtDockingBay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("card"));
        return scn;
    }

    /** Your total battle destiny after drawing one battle destiny of 2 at Yavin 4 with the given pilot and starfighter. */
    private int GetTotalBattleDestiny(VirtualTableScenario scn, String ship, String pilot) {
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard(ship), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard(pilot));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(2);
        scn.LSInitiateBattle(scn.GetLSCard("yavin"));
        scn.SkipToDamageSegment(true);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void IncomEngineerAddsTwoToTotalBattleDestinyAtRelatedLocationWithYourXWing() {
        assertEquals(2 + 2, GetTotalBattleDestiny(GetEngineerAtDockingBay(), "red3", "luke"));
    }

    @Test
    public void IncomEngineerAddsNothingToTotalBattleDestinyWithoutIncomVehicleOrStarship() {
        assertEquals(2, GetTotalBattleDestiny(GetEngineerAtDockingBay(), "falcon", "luke"));
    }

    @Test
    public void IncomEngineerAddsNothingToTotalBattleDestinyAtUnrelatedLocation() {
        var scn = GetEngineerAtDockingBay();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2, GetTotalBattleDestiny(scn, "red3", "luke"));
    }

    @Test
    public void IncomEngineersDoNotAddToTotalBattleDestinyCumulatively() {
        var scn = GetEngineerAtDockingBay();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("engineer2"));
        assertEquals(2 + 2, GetTotalBattleDestiny(scn, "red3", "luke"));
    }

    private float GetImmunity(VirtualTableScenario scn, String name) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard(name));
    }

    @Test
    public void IncomEngineerMakesYourXWingT47AndZ95ImmuneToAttritionLessThanThreeAtSameAndRelatedLocations() {
        var scn = GetEngineerAtDockingBay();
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"), scn.GetLSCard("zfighter"), scn.GetLSCard("awing"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("speeder"));
        assertEquals(3, GetImmunity(scn, "xwing"), scn.epsilon);
        assertEquals(3, GetImmunity(scn, "zfighter"), scn.epsilon);
        assertEquals(3, GetImmunity(scn, "speeder"), scn.epsilon);
        assertEquals(0, GetImmunity(scn, "awing"), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("speeder"));
        assertEquals(0, GetImmunity(scn, "speeder"), scn.epsilon);
    }

    @Test
    public void IncomEngineerRaisesImmunityToLessThanFiveWhilePresentWithYourMaintenanceDroid() {
        var scn = GetEngineerAtDockingBay();
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("droid"));
        assertEquals(3, GetImmunity(scn, "xwing"), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("droid"));
        assertEquals(5, GetImmunity(scn, "xwing"), scn.epsilon);
    }
}
