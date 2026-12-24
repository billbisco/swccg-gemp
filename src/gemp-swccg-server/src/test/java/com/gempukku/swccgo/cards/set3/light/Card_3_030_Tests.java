package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** Hoth Survival Gear */
public class Card_3_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_30"); // Hoth Survival Gear
                    put("leia", "1_17"); // Leia Organa
                    put("utris", "5_10"); // Trooper Utris M'Toc
                    put("talz", "1_31"); // Talz
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("soldier", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("hoth", "3_143"); // Hoth
                    put("perimeter", "3_144"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("storm", "3_104"); // Ice Storm
                    put("frostbite", "3_101"); // Frostbite
                    put("exposure", "3_124"); // Exposure
                    put("sunsdown", "1_230"); // Sunsdown
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HothSurvivalGearStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hoth Survival Gear", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Leia, who wears the Gear, and Talz without it are at an exterior Hoth marker site. */
    private VirtualTableScenario GetGearOnHoth(String... atHothSystem) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
        for (String name : atHothSystem)
            scn.AttachCardsTo(scn.GetDSCard("hoth"), scn.GetDSCard(name));
        scn.MoveCardsToLocation(scn.GetDSCard("perimeter"), scn.GetLSCard("leia"), scn.GetLSCard("talz"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void HothSurvivalGearDeploysForFreeOnYourRebelOrWarriorOnly() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("utris"), scn.GetLSCard("talz"), scn.GetDSCard("soldier"));
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("utris")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("talz"), scn.GetDSCard("soldier")));
        scn.LSChooseCard(scn.GetLSCard("utris"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("utris"), card));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void HothSurvivalGearAddsOneToPowerAndForfeitWhileOnHoth() {
        var scn = GetGearOnHoth();
        assertEquals(3 + 1, scn.GetPower(scn.GetLSCard("leia")));
        assertEquals(6 + 1, scn.GetForfeit(scn.GetLSCard("leia")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("talz")));
        assertEquals(4, scn.GetForfeit(scn.GetLSCard("talz")));
    }

    @Test
    public void HothSurvivalGearAddsNothingWhileNotOnHoth() {
        var scn = GetGearOnHoth();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("leia")));
    }

    @Test
    public void HothSurvivalGearAddsNothingAboardStarshipAtHothSystem() {
        var scn = GetGearOnHoth();
        scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetLSCard("falcon"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("leia"), scn.GetLSCard("card")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
    }

    @Test
    public void HothSurvivalGearMakesWearerImmuneToIceStorm() {
        var scn = GetGearOnHoth();
        scn.MoveCardsToDSHand(scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("storm"));
        scn.DSChooseCard(scn.GetDSCard("perimeter"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("talz").isMissing());
        assertFalse(scn.GetLSCard("leia").isMissing());
    }

    @Test
    public void HothSurvivalGearMakesWearerImmuneToFrostbite() {
        var scn = GetGearOnHoth("sunsdown", "frostbite");
        scn.SkipToLSTurn(Phase.DRAW);
        int lost = scn.GetLSLostPileCount();
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void HothSurvivalGearMakesWearerImmuneToExposure() {
        var scn = GetGearOnHoth("sunsdown");
        scn.MoveCardsToDSHand(scn.GetDSCard("exposure"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("exposure"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("talz"));
        assertAtLocation(scn.GetDSCard("perimeter"), scn.GetLSCard("leia"));
    }
}
