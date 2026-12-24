package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_145_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bike", "8_83");
                    put("luke", "1_19");
                    put("otherBike", "8_83");
                }},
                new HashMap<>() {{
                    put("tactics", "8_145");
                    put("bike", "8_169");
                    put("scout", "8_92");
                    put("bantha", "1_307");
                    put("walker", "3_157");
                    put("lone", "8_169");
                    put("vader", "1_168");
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
    public void HighSpeedTacticsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tactics").getBlueprint();

        assertEquals("High-speed Tactics", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String TARGET = "Target two";
    private static final String ADD_DESTINY = "Add one battle destiny";

    private VirtualTableScenario bikesAtSameSite() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("tactics"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bike"), scn.GetDSCard("bantha"), scn.GetLSCard("bike"), scn.GetDSCard("lone"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("otherBike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("luke"));
        return scn;
    }

    private VirtualTableScenario afterDestinyDraws(int darkDestiny, int lightDestiny) {
        var scn = bikesAtSameSite();
        var tactics = scn.GetDSCard("tactics");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(tactics, TARGET);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("bike")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("bantha"), scn.GetDSCard("lone")));
        scn.DSChooseCard(scn.GetDSCard("bike"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("bike")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("otherBike")));
        scn.PrepareDSDestiny(darkDestiny);
        scn.PrepareLSDestiny(lightDestiny);
        scn.DSChooseCard(scn.GetLSCard("bike"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void HighSpeedTacticsOpponentLosesVehicleWhenTheirDestinyIsLessThanYourDestinyPlusManeuver() {
        //1 + maneuver of 5 is more than 5
        var scn = afterDestinyDraws(1, 5);
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.ChooseCardBPFromSelection(scn.LS, scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("bike"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("tactics"));
    }

    @Test
    public void HighSpeedTacticsYouLoseVehicleWhenOpponentsDestinyIsMoreThanYourTotal() {
        //1 + maneuver of 5 is less than 7
        var scn = afterDestinyDraws(1, 7);
        scn.DSExpectDecision("Choose card to put on Lost Pile");
        scn.ChooseCardBPFromSelection(scn.DS, scn.GetDSCard("scout"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("bike"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bike"));
    }

    @Test
    public void HighSpeedTacticsNoVehicleIsLostWhenTotalsAreEqual() {
        var scn = afterDestinyDraws(1, 6);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"), scn.GetLSCard("bike"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("tactics"));
    }

    @Test
    public void HighSpeedTacticsMayNotTargetVehicleWithoutManeuver() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("tactics"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("walker"), scn.GetLSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("tactics")));
    }

    /** Whether the interrupt may be played for a battle destiny when the given character pilots the speeder bike. */
    private VirtualTableScenario bikeInBattlePilotedBy(String pilot) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("tactics"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bike"), scn.GetDSFiller(1), scn.GetLSCard("luke"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard(pilot));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void HighSpeedTacticsAddsOneBattleDestinyWithSpeederBikePilotedByBikerScout() {
        var scn = bikeInBattlePilotedBy("scout");
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("tactics"), ADD_DESTINY);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("tactics"));
    }

    @Test
    public void HighSpeedTacticsAddsNoBattleDestinyWithAnotherPilot() {
        var scn = bikeInBattlePilotedBy("vader");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("tactics")));
    }
}
