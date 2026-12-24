package com.gempukku.swccgo.cards.set14.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** We're Hit, Artoo */
public class Card_14_110_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "14_110"); // We're Hit, Artoo
                    put("card2", "14_110"); // We're Hit, Artoo
                    put("droid", "14_115"); // DFS Squadron Starfighter
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WereHitArtooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("We're Hit, Artoo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your starfighter battles two X-wings (defense value 4) with both copies in hand. */
    private VirtualTableScenario GetBattleScenario(String starfighter) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard(starfighter), scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("card2"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassBattleStartResponses();
        scn.LSPass();
        return scn;
    }

    private VirtualTableScenario TargetXwing(int destiny) {
        var scn = GetBattleScenario("droid");
        if (destiny >= 0)
            scn.PrepareDSDestiny(destiny);
        else
            scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        scn.DSPlayCard(scn.GetDSCard("card"), "Target starfighter");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        return scn;
    }

    private void PassUntilDarkMayPlay(VirtualTableScenario scn, String card) {
        for (int i = 0; i < 40 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard(card))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void WereHitArtooHitsTargetOnlyWhenDestinyExceedsDefenseValue() {
        var hit = TargetXwing(5);
        hit.PassAllResponses();
        assertTrue(hit.GetLSCard("xwing").isHit());
        assertFalse(hit.GetLSCard("xwing2").isHit());
        assertInZone(Zone.USED_PILE, hit.GetDSCard("card"));

        var equal = TargetXwing(4);
        equal.PassAllResponses();
        assertFalse(equal.GetLSCard("xwing").isHit());

        var failed = TargetXwing(-1);
        failed.PassAllResponses();
        assertFalse(failed.GetLSCard("xwing").isHit());
    }

    @Test
    public void WereHitArtooNeedsYourDroidStarfighterPresent() {
        var droid = GetBattleScenario("droid");
        assertTrue(droid.DSCardPlayAvailable(droid.GetDSCard("card")));
        var scn = GetBattleScenario("tie");
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    /** The first copy hits an X-wing; the second copy responds, activating this much Force. */
    private int GetForceActivated(int amount) {
        var scn = TargetXwing(5);

        PassUntilDarkMayPlay(scn, "card2");
        assertTrue(scn.GetLSCard("xwing").isHit());
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card2"), "Activate up to 4 Force");
        scn.PassAllResponses();
        scn.DSDecided(amount);
        scn.PassAllResponses();
        return scn.GetDSForcePileCount() - force;
    }

    @Test
    public void WereHitArtooActivatesUpToFourForceWhenOpponentsStarfighterWasJustHit() {
        assertEquals(4, GetForceActivated(4));
        assertEquals(2, GetForceActivated(2));
    }

    @Test
    public void WereHitArtooDoesNotActivateForceWhenTheTargetIsMissed() {
        var scn = TargetXwing(4);
        for (int i = 0; i < 40 && !scn.AwaitingLSWeaponsSegmentActions(); ++i) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card2"), "Activate up to 4 Force"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }
}
