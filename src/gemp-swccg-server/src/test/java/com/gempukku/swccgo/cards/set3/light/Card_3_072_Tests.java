package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Atgar Laser Cannon */
public class Card_3_072_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_72"); // Atgar Laser Cannon
                    put("luke", "1_19"); // Luke Skywalker
                    put("guard", "1_26"); // Rebel Guard
                    put("eg4", "3_8"); // EG-4 (Eegee-Four)
                }},
                new HashMap<>() {{
                    put("scout", "3_156"); // Blizzard Scout 1
                    put("floater", "2_157"); // Mobquet A-1 Deluxe Floater
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AtgarLaserCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Atgar Laser Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.ARTILLERY, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LASER_CANNON);
        }});
    }

    @Test
    public void AtgarLaserCannonDeploysOnExteriorPlanetSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("card")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    /** Luke has fired the cannon at the given vehicle, drawing the given destiny. */
    private VirtualTableScenario GetFired(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("eg4"), scn.GetDSCard("scout"), scn.GetDSCard("floater"), scn.GetDSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("floater"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("scout"), scn.GetDSCard("floater")));
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void AtgarLaserCannonCrashesVehicleWhenDestinyPlusTwoExceedsArmor() {
        var scn = GetFired("scout", 3);
        assertTrue(scn.GetDSCard("scout").isCrashed());
    }

    @Test
    public void AtgarLaserCannonDoesNotCrashVehicleWhenDestinyPlusTwoEqualsArmor() {
        var scn = GetFired("scout", 2);
        assertFalse(scn.GetDSCard("scout").isCrashed());
    }

    @Test
    public void AtgarLaserCannonHitsVehicleWhenDestinyPlusOneExceedsManeuver() {
        var scn = GetFired("floater", 5);
        assertTrue(scn.GetDSCard("floater").isHit());
    }

    @Test
    public void AtgarLaserCannonDoesNotHitVehicleWhenDestinyPlusOneEqualsManeuver() {
        var scn = GetFired("floater", 4);
        assertFalse(scn.GetDSCard("floater").isHit());
    }

    @Test
    public void AtgarLaserCannonMayNotFireWithoutOwnWarriorPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("guard"), scn.GetLSCard("eg4"), scn.GetDSCard("scout"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(2);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Fire"));
    }
}
