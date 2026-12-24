package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1230_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("countMeIn", "1230_86");
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("door", "8_69");
                    put("forest", "8_74");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("countMeIn").getBlueprint();
        assertEquals("Count Me In", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("countMeIn");
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        assertEquals("Count Me In", card.getTitle());
        assertTrue(card.getBlueprint().hasVirtualSuffix());
    }

    private void DeployFrom(VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSCard("countMeIn"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseForceCheat(scn.GetLSForcePileCount() - 2);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("countMeIn")));
        scn.LSDeployCard(scn.GetLSCard("countMeIn"));
    }

    @Test
    public void CountMeInDeploysForTwoForceOnLeiaOrBackDoorOnly() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var door = scn.GetLSCard("door");
        var forest = scn.GetLSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(door);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, leia, luke);
        DeployFrom(scn);
        assertTrue(scn.LSHasCardChoicesAvailable(leia, door));
        assertTrue(scn.LSHasCardChoicesNotAvailable(luke, forest));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertEquals(leia, scn.GetLSCard("countMeIn").getAttachedTo());
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void CountMeInDeploysOnCaptiveLeia() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.CaptureCardWith(vader, leia);
        DeployFrom(scn);
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertTrue(leia.isCaptive());
        assertEquals(leia, scn.GetLSCard("countMeIn").getAttachedTo());
    }

    private int DSAttritionWith(boolean effectOnTable) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (effectOnTable) {
            scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("countMeIn"));
        }
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.SkipBattleDestinyDraws(true);
        // Darth Vader adds 1 to the Dark Side's destiny
        assertEquals(3 + 1, (int) scn.gameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS));
        return (int) scn.gameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.DS);
    }

    @Test
    public void CountMeInAttritionAgainstOpponentIsPlusOne() {
        assertEquals(3, DSAttritionWith(false));
        assertEquals(4, DSAttritionWith(true));
    }

    private VirtualTableScenario DrainAt(String drainSite) {
        var scn = GetScenario();
        var door = scn.GetLSCard("door");
        var effect = scn.GetLSCard("countMeIn");
        scn.StartGame();
        scn.MoveLocationToTable(door);
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.AttachCardsTo(door, effect);
        var site = drainSite == null ? scn.GetLSStartingLocation() : scn.GetLSCard(drainSite);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return scn;
    }

    @Test
    public void CountMeInPlacedOutOfPlayToCancelForceDrainAtRelatedSite() {
        var scn = DrainAt("forest");
        var effect = scn.GetLSCard("countMeIn");
        int lifeForce = scn.GetLSLifeForceRemaining();
        assertTrue(scn.LSCardActionAvailable(effect));
        scn.LSUseCardAction(effect);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, effect);
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lifeForce, scn.GetLSLifeForceRemaining());
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void CountMeInCancelsForceDrainAtSameSite() {
        var scn = DrainAt("door");
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("countMeIn")));
    }

    @Test
    public void CountMeInDoesNotCancelForceDrainAtUnrelatedSite() {
        var scn = DrainAt(null);
        assertTrue(scn.IsActiveForceDrain());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("countMeIn")));
    }
}
