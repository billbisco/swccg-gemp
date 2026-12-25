package com.gempukku.swccgo.cards.set9.dark;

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

/** Force Pike */
public class Card_9_179_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "9_179"); // Force Pike
                    put("guard", "9_119"); // Royal Guard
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
    public void ForcePikeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Force Pike", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FORCE_PIKE);
        }});
    }

    private VirtualTableScenario GetDeployed(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"), scn.GetDSCard("trooper"), scn.GetDSCard("pilot"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("guard"), scn.GetDSCard("trooper")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("pilot")));
        scn.DSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(target), scn.GetDSCard("card")));
        assertEquals(force - (target.equals("guard") ? 0 : 3), scn.GetDSForcePileCount());
        return scn;
    }

    /** Fires at Luke, whose defense value is 4, drawing the given destiny. */
    private VirtualTableScenario GetFired(String shooter, int destiny) {
        var scn = GetDeployed(shooter);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }
    @Test
    public void ForcePikeDeploysFreeOnRoyalGuardAndForThreeOnOtherWarriorAndAddsOneToDefenseValue() {
        for (String target : new String[] {"guard", "trooper"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(target));
            int defense = scn.GetDefense(scn.GetDSCard(target));
            scn = GetDeployed(target);
            assertEquals(defense + 1, scn.GetDefense(scn.GetDSCard(target)));
        }
    }
    @Test
    public void ForcePikeHitsWhenDestinyPlusOneExceedsDefenseValueAndPowerIsZeroIfHitByRoyalGuard() {
        var scn = GetFired("guard", 4);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(0, scn.GetPower(scn.GetLSCard("luke")));
    }
    @Test
    public void ForcePikeDoesNotReducePowerWhenHitByOtherWarrior() {
        var scn = GetFired("trooper", 4);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
    }
    @Test
    public void ForcePikeDoesNotHitWhenDestinyPlusOneOnlyEqualsDefenseValue() {
        var scn = GetFired("guard", 3);
        assertFalse(scn.GetLSCard("luke").isHit());
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
    }
}
