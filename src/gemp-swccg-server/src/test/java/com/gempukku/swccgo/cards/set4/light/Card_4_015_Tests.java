package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r5", "2_15");
                    put("threepio", "1_5");
                    put("rebel", "1_28");
                    put("disarm", "1_152");
                    put("arm", "4_15");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("rifle", "1_312");
                    put("dsr5", "2_101");
                }},
                30, 30,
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
    public void RetractableArmStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("arm").getBlueprint();

        assertEquals("Retractable Arm", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, bp.getUniqueness());
        assertEquals(4, bp.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<>() {{
            add(Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void RetractableArmDeploysOnlyOnYourRUnitDroidWhichGainsThiefSkill() {
        var scn = GetScenario();
        var r5 = scn.GetLSCard("r5");
        var threepio = scn.GetLSCard("threepio");
        var arm = scn.GetLSCard("arm");
        var dsr5 = scn.GetDSCard("dsr5");

        scn.StartGame();
        //test1: your R-unit; test2: not another droid or opponent's R-unit; test3: thief
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, r5, threepio, dsr5);
        scn.MoveCardsToLSHand(arm);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.HasKeyword(r5, Keyword.THIEF));
        scn.LSDeployCard(arm);
        assertTrue(scn.LSHasCardChoiceAvailable(r5)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(threepio, dsr5)); //test2
        scn.LSChooseCard(r5);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(r5, arm));
        assertTrue(scn.HasKeyword(r5, Keyword.THIEF)); //test3
    }

    private void Steal(VirtualTableScenario scn, PhysicalCardImpl arm, int destiny) {
        var r5 = scn.GetLSCard("r5");
        var rebel = scn.GetLSCard("rebel");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, r5, rebel, stormtrooper);
        scn.AttachCardsTo(r5, arm);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(arm, "Steal");
        scn.LSChooseCard(rifle);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void RetractableArmStealsWeaponPresentWhenDestinyIsMoreThanTwoAndMayTransferItForFree() {
        var scn = GetScenario();
        var r5 = scn.GetLSCard("r5");
        var rebel = scn.GetLSCard("rebel");
        var arm = scn.GetLSCard("arm");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        //test1: stolen to the droid; test2: transferred for free to your character present
        Steal(scn, arm, 3);
        assertTrue(scn.IsAttachedTo(r5, rifle)); //test1
        assertEquals(VirtualTableScenario.LS, rifle.getOwner());
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(arm, "Transfer");
        scn.LSChooseCard(rifle);
        scn.LSChooseCard(rebel);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(rebel, rifle)); //test2
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void RetractableArmDoesNotStealWhenDestinyIsTwoAndMayTryOncePerControlPhase() {
        var scn = GetScenario();
        var arm = scn.GetLSCard("arm");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        //test1: destiny 2 is not enough; test2: only once each control phase
        Steal(scn, arm, 2);
        assertTrue(scn.IsAttachedTo(stormtrooper, rifle)); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(arm, "Steal")); //test2
    }
}
