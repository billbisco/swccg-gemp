package com.gempukku.swccgo.cards.set8.light;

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

/** BlasTech E-11B Blaster Rifle */
public class Card_8_085_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scout", "8_10"); // Endor Scout Trooper
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "8_85"); // BlasTech E-11B Blaster Rifle
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlasTechE11BBlasterRifleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("BlasTech E-11B Blaster Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER_RIFLE);
        }});
    }

    @Test
    public void BlasTechE11BBlasterRifleDeploysOnYourScoutWarriorForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("scout"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("scout"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    /** 1 Force for the first shot, 2 for each repeated one. Both admirals and moffs have a defense value of 3. */
    @Test
    public void BlasTechE11BBlasterRifleFiresRepeatedlyForTwoForceEachTime() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("scout"), scn.GetDSCard("motti"), scn.GetDSCard("tarkin"));
        scn.AttachCardsTo(scn.GetLSCard("scout"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(7);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("motti").isHit());
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.LSChooseYes(); // fire again
        scn.LSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("tarkin").isHit());
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }
}
