package com.gempukku.swccgo.cards.set110.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** IG-88 In IG-2000 */
public class Card_110_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "110_8"); // IG-88 In IG-2000
                    put("ion", "1_318"); // Ion Cannon
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IG88InIG2000StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("IG-88 In IG-2000", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getHyperspeed(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, java.util.List.of(com.gempukku.swccgo.common.ModelType.TRILON_AGGRESSOR));
    }

    @Test
    public void IG88InIG2000PermanentPilotAddsTwoToPowerAndThreeToManeuver() {
        var scn = GetScenario();
        var ship = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ship);
        assertEquals(3 + 2, scn.GetPower(ship));
        assertEquals(3 + 3, scn.GetManeuver(ship));
    }

    @Test
    public void IG88InIG2000MayAddTwoPassengers() {
        var scn = GetScenario();
        var ship = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ship);
        assertEquals(2, scn.GetPassengerCapacity(ship));
    }

    /** IG-88 In IG-2000 is with an X-wing at Dantooine; its permanent pilot has no ability. */
    private VirtualTableScenario GetBattleScenario(boolean darkInitiates) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        if (darkInitiates) {
            scn.SkipToDSTurn(Phase.BATTLE);
            assertTrue(scn.DSCanInitiateBattle(system)); // without ability
            scn.DSInitiateBattle(system);
        } else {
            scn.MoveCardsToLocation(system, scn.GetDSCard("tie")); // presence, but less than 4 ability
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(system);
        }
        scn.PassBattleStartResponses();
        return scn;
    }

    @Test
    public void IG88InIG2000MayInitiateBattleAndAddsOneBattleDestinyWhenItDoes() {
        assertEquals(1, GetBattleScenario(true).GetDSBattleDestinyCount());
    }

    @Test
    public void IG88InIG2000AddsNoBattleDestinyInABattleOpponentInitiates() {
        assertEquals(0, GetBattleScenario(false).GetDSBattleDestinyCount());
    }

    @Test
    public void IG88InIG2000IonCannonMayDeployAboard() {
        var scn = GetScenario();
        var ship = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ship, scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ion"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("ion"));
        assertTrue(scn.DSHasCardChoiceAvailable(ship));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
        scn.DSChooseCard(ship);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ship, scn.GetDSCard("ion")));
    }
}
