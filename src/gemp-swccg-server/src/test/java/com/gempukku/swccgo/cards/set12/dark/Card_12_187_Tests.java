package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_187_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                }},
                new HashMap<>() {{
                    put("battery", "12_187");
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("kessel", "1_288");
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
    public void LaserCannonBatteryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("battery").getBlueprint();

        assertEquals("Laser Cannon Battery", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_CAPITALS);
        }});
    }

    @Test
    public void LaserCannonBatteryDeploysOnlyOnYourCapitalStarship() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");
        var battery = scn.GetDSCard("battery");
        var destroyer = scn.GetDSCard("destroyer");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(battery);
        scn.MoveCardsToLocation(dsLocation, destroyer, tie, corvette);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(battery);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, battery));
    }

    /** The battery fires at the target using X Force; the Star Destroyer has started the battle. */
    private void Fire(VirtualTableScenario scn, PhysicalCardImpl target, int destiny, int x) {
        var battery = scn.GetDSCard("battery");
        var destroyer = scn.GetDSCard("destroyer");
        var dsLocation = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsLocation, destroyer, target);
        scn.AttachCardsTo(destroyer, battery);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.DSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(battery);
        scn.DSChooseCard(target);
        assertEquals(0, scn.DSGetChoiceMin());
        assertEquals(3, scn.DSGetChoiceMax());
        scn.DSDecided(x);
        scn.PassAllResponses();
        assertEquals(force - x, scn.GetDSForcePileCount());
    }

    @Test
    public void LaserCannonBatteryHitsWithoutSubtractionStarshipWithoutManeuver() {
        var scn = GetScenario();
        //destiny 3 + X 2 > armor 4: hit, and opponent loses 1 Force
        var corvette = scn.GetLSCard("corvette");

        Fire(scn, corvette, 3, 2); //StartGame
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(corvette.isHit());
        assertEquals(1, scn.GetLSLostPileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void LaserCannonBatteryMissesIfDestinyPlusXEqualsDefenseValue() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");

        Fire(scn, corvette, 4, 0); //StartGame
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(corvette.isHit());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void LaserCannonBatterySubtractsTwoAgainstStarshipWithManeuver() {
        var scn = GetScenario();
        //destiny 6 - 2 + X 0 = maneuver 4
        var xwing = scn.GetLSCard("xwing");

        Fire(scn, xwing, 6, 0); //StartGame
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(xwing.isHit());
    }

    @Test
    public void LaserCannonBatteryHitsStarshipWithManeuverIfDestinyMinusTwoPlusXIsGreater() {
        var scn = GetScenario();
        //destiny 6 - 2 + X 1 > maneuver 4
        var xwing = scn.GetLSCard("xwing");

        Fire(scn, xwing, 6, 1); //StartGame
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(xwing.isHit());
    }

    @Test
    public void LaserCannonBatteryMayDeployAsReact() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var battery = scn.GetDSCard("battery");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(battery);
        scn.MoveCardsToLocation(dsLocation, destroyer, xwing);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(dsLocation, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(battery, "react");
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(destroyer, battery));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void LaserCannonBatteryMayNotDeployAsReactAwayFromBattle() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var battery = scn.GetDSCard("battery");
        var destroyer = scn.GetDSCard("destroyer");
        var tie = scn.GetDSCard("tie");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToDSHand(battery);
        scn.MoveCardsToLocation(dsLocation, tie, xwing);
        scn.MoveCardsToLocation(kessel, destroyer);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(dsLocation, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(battery));
    }
}
