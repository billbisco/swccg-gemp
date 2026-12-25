package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Blaster Scope */
public class Card_1_199_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "1_199"); // Blaster Scope
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("rifle", "4_174"); //  4LOMs Concussion Rifle
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("camp", "1_292"); // Jawa Camp
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlasterScopeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blaster Scope", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BlasterScopeDeploysOnlyOnBlasterOrDagobah4LomsConcussionRifle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetDSCard("trooper2"), scn.GetDSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("blaster"), scn.GetDSCard("rifle")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("saber")));
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("blaster"), scn.GetDSCard("card")));
    }

    private VirtualTableScenario GetBattleAtAdjacentSite(boolean scope) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper2"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        if (scope)
            scn.AttachCardsTo(scn.GetDSCard("blaster"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void BlasterScopeAllowsBlasterToTargetAtAdjacentSite() {
        var scn = GetBattleAtAdjacentSite(true);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("rebel").isHit());
        scn = GetBattleAtAdjacentSite(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("blaster")));
    }
}
