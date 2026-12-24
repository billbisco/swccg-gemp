package com.gempukku.swccgo.cards.set1230.dark;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("missiles", "1230_58");
                    put("tie", "1_304");
                    put("black3", "1210_74");
                    put("vader", "1_168");
                    put("star", "1_302");
                }},
                10, 10,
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
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ConcussionMissilesGameplay() {
        var scn = GetScenario();
        var missiles = scn.GetDSCard("missiles");
        var tie = scn.GetDSCard("tie");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, tie);
        scn.MoveCardsToDSHand(missiles);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(missiles));
        scn.DSPlayCard(missiles);
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertEquals(tie, missiles.getAttachedTo());
    }

    private static final String ADD = "Use 1 Force to add 3 to total";

    /** Your starfighter fires the missiles at an X-wing (maneuver 4). */
    private VirtualTableScenario fires(boolean heroic, int destiny) {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        var fighter = scn.GetDSCard(heroic ? "black3" : "tie");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, fighter, scn.GetLSCard("xwing"));
        if (heroic) {
            scn.BoardAsPilot(fighter, scn.GetDSCard("vader"));
        }
        scn.AttachCardsTo(fighter, scn.GetDSCard("missiles"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("missiles"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        return scn;
    }

    private boolean mayAdd(VirtualTableScenario scn) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.DSDecisionAvailable("response") && scn.DSActionAvailable(ADD)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSDecisionAvailable("response") && scn.DSActionAvailable(ADD);
    }

    @Test
    public void ConcussionMissilesFireForFreeAndHitIfTotalDestinyIsMoreThanDefenseValue() {
        var scn = fires(false, 5);
        assertFalse(mayAdd(scn));
        assertTrue(scn.GetLSCard("xwing").isHit());
        assertEquals(1, scn.GetDSForcePileCount());
        scn = fires(false, 4);
        assertFalse(mayAdd(scn));
        assertFalse(scn.GetLSCard("xwing").isHit());
    }

    @Test
    public void ConcussionMissilesOnAHeroicStarfighterMayUseOneForceToAddThree() {
        var scn = fires(true, 2);
        assertTrue(mayAdd(scn));
        scn.DSChooseAction(ADD);
        assertFalse(mayAdd(scn));
        assertTrue(scn.GetLSCard("xwing").isHit());
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void ConcussionMissilesAddingThreeMayBeDeclined() {
        var scn = fires(true, 2);
        assertTrue(mayAdd(scn));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("xwing").isHit());
        assertEquals(1, scn.GetDSForcePileCount());
    }

    @Test
    public void ConcussionMissilesDeployOnYourStarfighterForOneForce() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        var missiles = scn.GetDSCard("missiles");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("tie"), scn.GetDSCard("star"));
        scn.MoveCardsToDSHand(missiles);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(missiles);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("star")));
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tie"), missiles));
        assertEquals(0, scn.GetDSForcePileCount());
    }
}
