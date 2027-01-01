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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dual Laser Cannon (printed) */
public class Card_3_074o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_74o"); // ?
                    put("rogue", "3_66"); // Rogue 1
                    put("pilot", "1_27"); // Rebel Pilot
                    put("other", "1_150"); // Sandcrawler
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("scout", "3_156"); // Blizzard Scout 1
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DualLaserCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dual Laser Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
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
    public void DualLaserCannonPrintedUsesTwoForceToDeployOnT47() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rogue"), scn.GetLSCard("other"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("other")));
        scn.LSChooseCard(scn.GetLSCard("rogue"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("rogue"), scn.GetLSCard("card")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    /** The weapon has been fired at the given target, drawing the given destiny. Boba Fett has ability 3 and armor 5. */
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int... destinies) {
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rogue"), target);
        scn.BoardAsPilot(scn.GetLSCard("rogue"), scn.GetLSCard("pilot"));
        scn.AttachCardsTo(scn.GetLSCard("rogue"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        for (int destiny : destinies) scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void DualLaserCannonPrintedHitsCharacterWhenDestinyExceedsAbilityNotDefenseValue() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("boba"), scn, 5);
        assertTrue(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void DualLaserCannonPrintedMissesCharacterWhenDestinyDoesNotExceedAbility() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("boba"), scn, 4);
        assertFalse(scn.GetDSCard("boba").isHit());
    }

    @Test
    public void DualLaserCannonPrintedHitsVehicleWhenDestinyExceedsArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("scout"), scn, 3);
        assertTrue(scn.GetDSCard("scout").isHit());
    }

    @Test
    public void DualLaserCannonPrintedMissesVehicleWhenDestinyDoesNotExceedArmorOrManeuver() {
        var scn = GetScenario();
        scn.StartGame();
        GetFired(scn.GetDSCard("scout"), scn, 2);
        assertFalse(scn.GetDSCard("scout").isHit());
    }
}
