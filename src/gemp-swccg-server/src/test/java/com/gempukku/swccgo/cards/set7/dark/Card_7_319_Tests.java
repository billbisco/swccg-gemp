package com.gempukku.swccgo.cards.set7.dark;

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
public class Card_7_319_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("target", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "7_319"); // Disruptor Pistol
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("pilot", "1_180"); // Imperial Pilot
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
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Disruptor Pistol", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetDSCard("pilot"), scn.GetLSCard("target"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("vader"), scn.GetDSCard("trooper")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("pilot"), scn.GetLSCard("target")));
        scn.DSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void DisruptorPistolDeploysForTwoOnUniqueWarriorAndOneOnNonUniqueWarrior() {
        for (String target : new String[] {"vader", "trooper"}) {
            var scn = GetDeployed(target);
            assertTrue(scn.IsAttachedTo(scn.GetDSCard(target), scn.GetDSCard("card")));
            assertEquals(target.equals("trooper") ? 1 : 2, scn.GetDSUsedPileCount());
        }
    }

    /** Fires at opponent's character (defense value 3) in a battle, drawing the given destiny. */
    private VirtualTableScenario GetFired(String shooter, int destiny) {
        var scn = GetDeployed(shooter);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("target"))) scn.DSChooseCard(scn.GetLSCard("target"));
        scn.PassAllResponses();
        assertEquals(force - (shooter.equals("trooper") ? 0 : 2), scn.GetDSForcePileCount());
        return scn;
    }
    @Test
    public void DisruptorPistolMakesTargetLostWhenDestinyExceedsDefenseValue() {
        var scn = GetFired("vader", 4);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("target"));
    }
    @Test
    public void DisruptorPistolDoesNothingWhenDestinyOnlyEqualsDefenseValue() {
        var scn = GetFired("vader", 3);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("target"));
        assertFalse(scn.GetLSCard("target").isHit());
    }
    @Test
    public void DisruptorPistolFiresForFreeWhenOnNonUniqueWarrior() {
        var scn = GetFired("trooper", 4);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("target"));
    }
}
