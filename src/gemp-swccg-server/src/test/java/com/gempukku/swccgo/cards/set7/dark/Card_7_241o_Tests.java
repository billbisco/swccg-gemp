package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

/** Sienar Fleet Systems (printed) */
public class Card_7_241o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("alter", "12_54"); // Alter
                }},
                new HashMap<>() {{
                    put("card", "7_241o"); // ?
                    put("wakeelmui", "7_295"); // Wakeelmui
                    put("tie", "1_304"); // TIE Fighter
                    put("lost1", "1_194"); // Stormtrooper
                    put("lost2", "1_194"); // Stormtrooper
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SienarFleetSystemsPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sienar Fleet Systems", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void SienarFleetSystemsPrintedDeploysOnWakeelmui() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("wakeelmui"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("wakeelmui"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("wakeelmui"), scn.GetDSCard("card")));
    }

    @Test
    public void SienarFleetSystemsPrintedRetrievesOneForceEachTimeTIEDeploys() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("wakeelmui"));
        scn.AttachCardsTo(scn.GetDSCard("wakeelmui"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost1"), scn.GetDSCard("lost2"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("tie"), scn.GetDSCard("wakeelmui"));
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void SienarFleetSystemsPrintedRelocatesJustLostTIEToUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("wakeelmui"));
        scn.AttachCardsTo(scn.GetDSCard("wakeelmui"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("wakeelmui"), scn.GetDSCard("tie"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("wakeelmui"));
        scn.SkipToDamageSegment(false);
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tie"));
    }

    @Test
    public void SienarFleetSystemsPrintedImmuneToAlterOnlyWhileOccupyingWakeelmui() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("wakeelmui"));
        scn.AttachCardsTo(scn.GetDSCard("wakeelmui"), scn.GetDSCard("card"));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), Title.Alter));
        scn.MoveCardsToLocation(scn.GetDSCard("wakeelmui"), scn.GetDSCard("tie"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), Title.Alter));
    }
}
