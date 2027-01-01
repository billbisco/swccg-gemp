package com.gempukku.swccgo.cards.set107.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_107_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("thunderflare", "107_6");
                    put("battery", "1_323");
                    put("destroyer", "1_302");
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
    public void ThunderflareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("thunderflare").getBlueprint();

        assertEquals("Thunderflare", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SECOND_ANTHOLOGY, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private int ForceUsedToDeployBattery(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var battery = scn.GetDSCard("battery");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), starship);
        scn.MoveCardsToDSHand(battery);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(battery);
        scn.DSChooseCard(starship);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(starship, battery));
        return force - scn.GetDSForcePileCount();
    }

    private void Fire(VirtualTableScenario scn, PhysicalCardImpl starship, int expectedForce) {
        var xwing = scn.GetLSCard("xwing");
        var battery = scn.GetDSCard("battery");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), starship, xwing);
        scn.AttachCardsTo(starship, battery);
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(battery, "Fire");
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertEquals(force - expectedForce, scn.GetDSForcePileCount());
    }

    @Test
    public void ThunderflarePermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), thunderflare);
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(9, scn.GetPower(thunderflare));
    }

    @Test
    public void ThunderflareTurbolaserBatteryDeploysFreeAboard() {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");

        assertEquals(0, ForceUsedToDeployBattery(scn, thunderflare));
    }

    @Test
    public void ThunderflareTurbolaserBatteryIsNotFreeAboardAnotherStarship() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");

        assertEquals(3, ForceUsedToDeployBattery(scn, destroyer));
    }

    @Test
    public void ThunderflareTurbolaserBatteryFiresFreeAboard() {
        var scn = GetScenario();
        var thunderflare = scn.GetDSCard("thunderflare");

        Fire(scn, thunderflare, 0);
    }

    @Test
    public void ThunderflareTurbolaserBatteryDoesNotFireFreeAboardAnotherStarship() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");

        Fire(scn, destroyer, 2);
    }
}
