package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_1105_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("targeting", "1105_45");
                    put("devastator", "1_301");
                    put("turbo", "1_323");
                    put("tatooine", "1_289");
                    put("tie", "1_304");
                    put("laser", "2_158");
                    put("blaster", "1_317");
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
    public void PrecisionTargetingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("targeting").getBlueprint();

        assertEquals("Precision Targeting", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void PrecisionTargetingDeploysOnTable() {
        var scn = GetScenario();
        var targeting = scn.GetDSCard("targeting");

        scn.StartGame();
        scn.MoveCardsToDSHand(targeting);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(targeting));
        scn.DSPlayCard(targeting);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, targeting);
    }

    /** Devastator with a Turbolaser Battery fires at the Light Side starship; the destinies add up to the given total. */
    private VirtualTableScenario Fire(String target, int total, boolean targeting) {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        if (targeting) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("targeting"));
        }
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("devastator"), scn.GetLSCard(target));
        scn.AttachCardsTo(scn.GetDSCard("devastator"), scn.GetDSCard("turbo"));
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(total / 2);
        scn.PrepareDSDestiny(total - total / 2);
        scn.DSUseCardAction(scn.GetDSCard("turbo"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    private boolean Hits(int total, boolean targeting) {
        var scn = Fire("corvette", total, targeting);
        scn.PassAllResponses();
        return scn.GetLSCard("corvette").isHit();
    }

    @Test
    public void PrecisionTargetingAddsOneToEachCapitalStarshipWeaponDestinyDraw() {
        // Turbolaser Battery: two destiny, -2 against a capital starship, must exceed the corvette's armor of 4
        assertFalse(Hits(6, false));
        assertTrue(Hits(7, false));
        assertFalse(Hits(4, true));
        assertTrue(Hits(5, true));
    }

    @Test
    public void PrecisionTargetingDeploysAStarshipWeaponFreeOnYourCapitalStarshipForOneForce() {
        var scn = GetScenario();
        var targeting = scn.GetDSCard("targeting");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(targeting);
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"), scn.GetDSCard("tie"));
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("blaster"), scn.GetDSCard("laser"), scn.GetDSCard("turbo"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(targeting, "Deploy starship weapon");
        scn.PassAllResponses();
        var selectable = scn.DSGetADParamAsList("selectable");
        assertEquals(1, selectable.stream().filter("true"::equals).count());
        scn.DSChooseCard(scn.GetDSCard("turbo"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("devastator"), scn.GetDSCard("turbo")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(targeting, "Deploy starship weapon"));
    }

    private VirtualTableScenario JustHit() {
        var scn = Fire("xwing", 14, true);
        while (!(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("targeting"), "forfeit = 0"))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    @Test
    public void PrecisionTargetingMayGoToLostPileToMakeAStarshipJustHitForfeitZero() {
        var scn = JustHit();
        scn.DSUseCardAction(scn.GetDSCard("targeting"), "forfeit = 0");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("targeting"));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("xwing")));
    }

    @Test
    public void PrecisionTargetingMayStayOnTableWhenAStarshipIsHit() {
        var scn = JustHit();
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("targeting"));
        assertTrue(scn.GetForfeit(scn.GetLSCard("xwing")) > 0);
    }
}
