package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_241_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_140");
                }},
                new HashMap<>() {{
                    put("sienar", "7_241");
                    put("wakeelmui", "7_295");
                    put("tie", "1_304");
                    put("dantooine", "1_282");
                    put("lost1", "1_194");
                    put("lost2", "1_194");
                    put("lost3", "1_194");
                    put("lost4", "1_194");
                    put("ship", "1_301");
                    put("emperorsShield", "9_172");
                }},
                40, 40,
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
    public void SienarFleetSystemsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sienar").getBlueprint();

        assertEquals("Sienar Fleet Systems", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void readyToDeploy(VirtualTableScenario scn, PhysicalCardImpl card) {
        var wakeelmui = scn.GetDSCard("wakeelmui");
        scn.StartGame();
        scn.MoveLocationToTable(wakeelmui);
        scn.AttachCardsTo(wakeelmui, scn.GetDSCard("sienar"));
        scn.MoveCardsToDSHand(card);
        scn.MoveCardsToTopOfOwnLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"), scn.GetDSCard("lost3"), scn.GetDSCard("lost4"));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
    }


    @Test
    public void SienarFleetSystemsDeploysOnlyOnWakeelmuiSystem() {
        var scn = GetScenario();
        var sienar = scn.GetDSCard("sienar");
        var wakeelmui = scn.GetDSCard("wakeelmui");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(wakeelmui);
        scn.MoveCardsToDSHand(sienar);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(sienar);
        assertTrue(scn.DSHasCardChoiceAvailable(wakeelmui));
        assertFalse(scn.DSHasCardChoiceAvailable(dantooine));
        scn.DSChooseCard(wakeelmui);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(wakeelmui, sienar));
    }

    @Test
    public void SienarFleetSystemsRetrievesOneForceWhenYouDeployATie() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var wakeelmui = scn.GetDSCard("wakeelmui");
        readyToDeploy(scn, tie);
        scn.DSDeployCardAndPassResponses(tie, wakeelmui);
        assertEquals(3, scn.GetDSLostPileCount());
    }

    @Test
    public void SienarFleetSystemsRetrievesNothingWhenYouDeployAnotherStarship() {
        var scn = GetScenario();
        var ship = scn.GetDSCard("ship");
        var wakeelmui = scn.GetDSCard("wakeelmui");
        readyToDeploy(scn, ship);
        scn.DSDeployCardAndPassResponses(ship, wakeelmui);
        assertEquals(4, scn.GetDSLostPileCount());
    }

    @Test
    public void SienarFleetSystemsRetrievesThreeForceWhenYouDeployATieSquadron() {
        var scn = GetScenario();
        var emperorsShield = scn.GetDSCard("emperorsShield");
        var wakeelmui = scn.GetDSCard("wakeelmui");
        readyToDeploy(scn, emperorsShield);
        scn.DSDeployCardAndPassResponses(emperorsShield, wakeelmui);
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void SienarFleetSystemsRelocatesAJustLostTieToUsedPileOncePerTurn() {
        var scn = GetScenario();
        var sienar = scn.GetDSCard("sienar");
        var tie = scn.GetDSCard("tie");
        var wakeelmui = scn.GetDSCard("wakeelmui");
        var dantooine = scn.GetDSCard("dantooine");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(wakeelmui);
        scn.AttachCardsTo(wakeelmui, sienar);
        scn.MoveCardsToLocation(dantooine, tie, falcon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dantooine);
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(tie);
        scn.LSPass();
        scn.DSUseCardAction(sienar, "Relocate TIE Fighter to Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, tie);
    }

    @Test
    public void SienarFleetSystemsIsImmuneToAlterOnlyWhileYouOccupyWakeelmui() {
        var scn = GetScenario();
        var sienar = scn.GetDSCard("sienar");
        var wakeelmui = scn.GetDSCard("wakeelmui");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(wakeelmui);
        scn.AttachCardsTo(wakeelmui, sienar);
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), sienar, Title.Alter));
        scn.MoveCardsToLocation(wakeelmui, tie);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), sienar, Title.Alter));
    }

    @Test
    public void SienarFleetSystemsMayLeaveAJustLostTieInLostPile() {
        var scn = GetScenario();
        var sienar = scn.GetDSCard("sienar");
        var tie = scn.GetDSCard("tie");
        var wakeelmui = scn.GetDSCard("wakeelmui");
        var dantooine = scn.GetDSCard("dantooine");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(wakeelmui);
        scn.AttachCardsTo(wakeelmui, sienar);
        scn.MoveCardsToLocation(dantooine, tie, falcon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dantooine);
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(tie);
        assertInZone(Zone.LOST_PILE, tie);
    }
}
