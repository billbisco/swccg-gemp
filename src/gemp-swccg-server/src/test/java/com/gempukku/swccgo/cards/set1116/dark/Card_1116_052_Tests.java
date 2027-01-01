package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1116_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("missiles", "1116_52");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
                    put("heroic", "1116_59");
                    put("destroyer", "1_302");
                }},
                20, 20,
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
    public void ConcussionMissilesStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("missiles").getBlueprint();
        assertEquals("Concussion Missiles", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.WEAPON); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MISSILE);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.WEAPON);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ConcussionMissilesDeployOnYourStarfighterForOneForce() {
        var scn = GetScenario();
        var missiles = scn.GetDSCard("missiles");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, tie, scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(missiles);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(1);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(missiles);
        assertTrue(scn.DSHasCardChoiceAvailable(tie));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("destroyer")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(tie, missiles));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    /** The missiles are fired at an X-wing (defense value 4). */
    private boolean fireAtXwing(VirtualTableScenario scn, String shipKey, int destiny) {
        var system = scn.GetDSCard("tatooine");
        var missiles = scn.GetDSCard("missiles");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard(shipKey), xwing);
        scn.AttachCardsTo(scn.GetDSCard(shipKey), missiles);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(3);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(missiles, "Fire");
        scn.DSChooseCard(xwing);
        return offered(scn, scn.DS, missiles, "add 3");
    }

    @Test
    public void ConcussionMissilesFireForFreeAndHitAboveTheDefenseValue() {
        var scn = GetScenario();
        assertFalse(fireAtXwing(scn, "tie", 5));
        assertTrue(scn.GetLSCard("xwing").isHit());
        // one Force was used to initiate the battle
        assertEquals(2, scn.GetDSForcePileCount());
    }

    @Test
    public void ConcussionMissilesDoNotHitAtTheDefenseValue() {
        var scn = GetScenario();
        assertFalse(fireAtXwing(scn, "tie", 4));
        assertFalse(scn.GetLSCard("xwing").isHit());
    }

    @Test
    public void ConcussionMissilesOnAHeroicStarfighterMayUseOneForceToAddThree() {
        var scn = GetScenario();
        assertTrue(fireAtXwing(scn, "heroic", 2));
        scn.DSUseCardAction(scn.GetDSCard("missiles"), "add 3");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("xwing").isHit());
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void ConcussionMissilesHeroicBonusIsOnlyThree() {
        var scn = GetScenario();
        assertTrue(fireAtXwing(scn, "heroic", 1));
        scn.DSUseCardAction(scn.GetDSCard("missiles"), "add 3");
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("xwing").isHit());
    }

    @Test
    public void ConcussionMissilesHeroicBonusMayBeDeclined() {
        var scn = GetScenario();
        assertTrue(fireAtXwing(scn, "heroic", 2));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("xwing").isHit());
        assertEquals(2, scn.GetDSForcePileCount());
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
