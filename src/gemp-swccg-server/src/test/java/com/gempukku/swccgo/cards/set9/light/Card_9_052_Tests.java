package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.*;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Insertion Planning */
public class Card_9_052_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_52"); // Insertion Planning
                    put("scout", "3_16"); // Rebel Scout
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("bike", "8_169"); // Speeder Bike
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("speeder", "1_310"); // Ubrikkian 9000 Z001
                    put("bunker", "8_160"); // Endor: Bunker
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("farm", "1_294"); // Tatooine: Lars' Moisture Farm
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "8_92"); // Biker Scout Trooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("8_164"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void InsertionPlanningStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Insertion Planning", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** This Light Side character battles Vader, with the Interrupt in hand. */
    private VirtualTableScenario GetBattleScenario(String character, String site) {
        var scn = GetScenario();
        var location = site == null ? scn.GetDSStartingLocation() : scn.GetDSCard(site);
        scn.StartGame();
        if (site != null)
            scn.MoveLocationToTable(location);
        scn.MoveCardsToLocation(location, scn.GetLSCard(character), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        scn.PassBattleStartResponses();
        scn.DSPass();
        return scn;
    }

    @Test
    public void InsertionPlanningSubtractsThreeFromOpponentsTotalBattleDestiny() {
        var scn = GetBattleScenario("scout", null);
        scn.LSPlayCard(scn.GetLSCard("card"), "Subtract 3");
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertEquals(5 + 1 - 3, scn.GetDSTotalDestiny()); // Vader adds 1 to each of his battle destiny draws
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void InsertionPlanningNeedsYourScoutInTheBattle() {
        var scn = GetBattleScenario("han", null);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void InsertionPlanningNeedsABattleAtAnExteriorSite() {
        var scn = GetBattleScenario("scout", "bunker");
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    /** Tarkin (ability 3) moves in this vehicle from Mos Eisley to this Light Side character at Lars' Moisture Farm. */
    private VirtualTableScenario GetMoveScenario(String vehicle, String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveLocationToTable(scn.GetDSCard("farm"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard(vehicle));
        scn.BoardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("tarkin"));
        scn.MoveCardsToLocation(scn.GetDSCard("farm"), scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.MOVE);
        return scn;
    }

    private void MoveToLightSite(VirtualTableScenario scn, String vehicle) {
        scn.DSMoveCard(scn.GetDSCard(vehicle), scn.GetDSCard("farm"));
        scn.PassForceUseResponses();
        scn.PassResponses("MOVING");
        assertAtLocation(scn.GetDSCard("farm"), scn.GetDSCard(vehicle));
    }

    private void TargetTarkin(VirtualTableScenario scn) {
        MoveToLightSite(scn, "bike");
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
    }

    @Test
    public void InsertionPlanningPlacesCharacterInUsedPileWhenDestinyPlusTwoExceedsAbility() {
        var scn = GetMoveScenario("bike", "scout");
        scn.PrepareLSDestiny(2); // 2 + 2 > 3
        TargetTarkin(scn);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tarkin"), scn.GetLSCard("card"));
        assertAtLocation(scn.GetDSCard("farm"), scn.GetDSCard("bike"));
    }

    @Test
    public void InsertionPlanningCharacterStaysWhenDestinyPlusTwoEqualsAbility() {
        var scn = GetMoveScenario("bike", "scout");
        scn.PrepareLSDestiny(1); // 1 + 2 = 3
        TargetTarkin(scn);
        assertTrue(scn.IsAboard(scn.GetDSCard("bike"), scn.GetDSCard("tarkin")));
    }

    @Test
    public void InsertionPlanningCharacterStaysWhenTheDestinyDrawFails() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var trooper = scn.GetDSCard("trooper"); // ability 1
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveLocationToTable(scn.GetDSCard("farm"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), bike);
        scn.BoardAsPilot(bike, trooper);
        scn.MoveCardsToLocation(scn.GetDSCard("farm"), scn.GetLSCard("scout"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        MoveToLightSite(scn, "bike");
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(bike, trooper));
    }

    @Test
    public void InsertionPlanningNeedsYourScoutAtTheSiteTheVehicleMovesTo() {
        var scn = GetMoveScenario("bike", "han");
        MoveToLightSite(scn, "bike");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void InsertionPlanningMayNotTargetACharacterAboardAnEnclosedVehicle() {
        var scn = GetMoveScenario("speeder", "scout");
        MoveToLightSite(scn, "speeder");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
