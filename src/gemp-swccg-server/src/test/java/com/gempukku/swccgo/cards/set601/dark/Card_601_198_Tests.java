package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Defensive Fire (V) */
public class Card_601_198_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("card", "601_198"); // Defensive Fire (V)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DefensiveFireVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Defensive Fire", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Light Side (or Dark Side) starts a battle against a stormtrooper with an Imperial Blaster and Vader with his lightsaber. */
    private VirtualTableScenario Initiate(boolean lightInitiates, boolean withBlaster) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        if (withBlaster)
            scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        if (lightInitiates) {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(3);
            scn.LSInitiateBattle(site);
        }
        else {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
        }
        return scn;
    }

    /** A weapon destiny of 3 counts as 5 against Luke's defense value of 4, and the blaster may fire again in the battle. */
    @Test
    public void DefensiveFireVFiresAWeaponForFreeAndItMayFireAgain() {
        var scn = Initiate(true, true);
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("saber")));
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("blaster"), "Fire"));
    }

    @Test
    public void DefensiveFireVNeedsAWeaponThatIsNoLightsaberAndOpponentsBattle() {
        var noBlaster = Initiate(true, false);
        assertFalse(ResponseSteps.isOfferedInResponses(noBlaster, noBlaster.GetDSCard("card")));
        var yours = Initiate(false, true);
        assertFalse(ResponseSteps.isOfferedInResponses(yours, yours.GetDSCard("card")));
    }
}
