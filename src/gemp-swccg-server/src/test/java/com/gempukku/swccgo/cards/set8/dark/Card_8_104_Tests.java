package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Lieutenant Watts */
public class Card_8_104_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("atst", "8_172"); // Tempest Scout 1
                    put("scout", "8_173"); // Tempest Scout 2
                    put("cannon", "8_178"); // AT-ST Dual Cannon
                    put("marquand", "8_106"); // Major Marquand
                    put("card", "8_104"); // Lieutenant Watts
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
    public void LieutenantWattsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lieutenant Watts", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void LieutenantWattsAddsTwoToPowerOfCombatVehicleHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("atst"));
        scn.BoardAsPilot(scn.GetDSCard("atst"), scn.GetDSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetDSCard("atst")));
    }
    private boolean HitsLuke(String vehicle, boolean withMarquand, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var ride = scn.GetDSCard(vehicle);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ride, scn.GetLSCard("luke"));
        scn.BoardAsPilot(ride, scn.GetDSCard("card"));
        if (withMarquand) scn.BoardAsPilot(ride, scn.GetDSCard("marquand"));
        scn.AttachCardsTo(ride, scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }
    @Test
    public void LieutenantWattsAddsOneToWeaponDestinyOfCombatVehicleHePilots() {
        //the cannon adds 1 against a character; Luke's defense value is 4
        assertTrue(HitsLuke("atst", false, 3));
        assertFalse(HitsLuke("atst", false, 2));
    }
    @Test
    public void LieutenantWattsAddsTwoToWeaponDestinyOnTempestScoutTwo() {
        assertTrue(HitsLuke("scout", false, 2));
        assertFalse(HitsLuke("scout", false, 1));
    }
    @Test
    public void LieutenantWattsAddsTwoToWeaponDestinyWhenPresentWithMarquand() {
        assertTrue(HitsLuke("atst", true, 2));
        assertFalse(HitsLuke("atst", true, 1));
    }
}
