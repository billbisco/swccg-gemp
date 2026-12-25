package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Disruptor Pistol */
public class Card_7_157_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_157"); // Disruptor Pistol
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                    put("pilot", "1_27"); // Rebel Pilot
                }},
                new HashMap<>() {{
                    put("target", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DisruptorPistolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Disruptor Pistol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The pistol is in hand; your unique warrior, non-unique warrior and non-warrior pilot are at a site with an opponent's character. */
    private VirtualTableScenario GetDeployed(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("trooper"), scn.GetLSCard("pilot"), scn.GetDSCard("target"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("trooper")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("pilot"), scn.GetDSCard("target")));
        scn.LSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void DisruptorPistolDeploysForTwoOnUniqueWarriorAndOneOnNonUniqueWarrior() {
        for (String target : new String[] {"leia", "trooper"}) {
            var scn = GetDeployed(target);
            assertTrue(scn.IsAttachedTo(scn.GetLSCard(target), scn.GetLSCard("card")));
            assertEquals(target.equals("trooper") ? 1 : 2, scn.GetLSUsedPileCount());
        }
    }

    /** Fires at opponent's character (defense value 3) in a battle, drawing the given destiny. */
    private VirtualTableScenario GetFired(String shooter, int destiny) {
        var scn = GetDeployed(shooter);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        if (scn.LSHasCardChoiceAvailable(scn.GetDSCard("target"))) scn.LSChooseCard(scn.GetDSCard("target"));
        scn.PassAllResponses();
        assertEquals(force - (shooter.equals("trooper") ? 0 : 2), scn.GetLSForcePileCount());
        return scn;
    }
    @Test
    public void DisruptorPistolMakesTargetLostWhenDestinyExceedsDefenseValue() {
        var scn = GetFired("leia", 4);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("target"));
    }
    @Test
    public void DisruptorPistolDoesNothingWhenDestinyOnlyEqualsDefenseValue() {
        var scn = GetFired("leia", 3);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("target"));
        assertFalse(scn.GetDSCard("target").isHit());
    }
    @Test
    public void DisruptorPistolFiresForFreeWhenOnNonUniqueWarrior() {
        var scn = GetFired("trooper", 4);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("target"));
    }
}
