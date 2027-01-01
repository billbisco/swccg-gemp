package com.gempukku.swccgo.cards.set14.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Corporal Rushing */
public class Card_14_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("naboo", "12_80"); // Naboo: Swamp
                    put("blaster", "1_152"); // Blaster
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "14_8"); // Corporal Rushing
                }},
                new HashMap<>() {{
                    put("droid", "14_80"); // Infantry Battle Droid
                    put("droid2", "14_80"); // Infantry Battle Droid
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CorporalRushingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Corporal Rushing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.THEED_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_NABOO_SECURITY);
        }});
    }

    @Test
    public void CorporalRushingDeploysForOneLessToNaboo() {
        for (boolean naboo : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("naboo"));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(3);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), naboo ? scn.GetLSCard("naboo") : scn.GetLSStartingLocation());
            assertEquals(force - (naboo ? 1 : 2), scn.GetLSForcePileCount());
        }
    }

    private boolean IsMottiHit(String shooter, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(shooter), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        return scn.GetDSCard("motti").isHit();
    }

    @Test
    public void CorporalRushingAddsOneToWeaponDestinyWhenHeFiresABlaster() {
        int needed = 0;
        while (!IsMottiHit("luke", needed))
            ++needed;
        assertTrue(IsMottiHit("card", needed - 1));
        assertFalse(IsMottiHit("card", needed - 2));
    }

    @Test
    public void CorporalRushingABattleDroidHitByABlasterIsLostAndOpponentLosesOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetDSCard("droid"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetDSCard("droid"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("droid"));
        int life = scn.GetDSLifeForceRemaining();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }
}
