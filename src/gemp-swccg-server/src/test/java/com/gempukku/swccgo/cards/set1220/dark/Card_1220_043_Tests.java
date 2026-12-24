package com.gempukku.swccgo.cards.set1220.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("targeting", "1220_43");
                    put("star", "1_302");
                    put("turbo", "1_323");
                    put("turbo2", "1_323");
                    put("tie", "1_304");
                    put("tielaser", "2_158");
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

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void PrecisionTargetingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("targeting").getBlueprint();

        assertEquals("Precision Targeting", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness()); // no dot on the PC image or the VB2 sheet slip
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
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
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

    @org.junit.Test
    public void PrecisionTargetingHasTheLatestText() {
        var scn = new com.gempukku.swccgo.framework.VirtualTableScenario(
                new java.util.HashMap<String, String>() {{  }},
                new java.util.HashMap<String, String>() {{ put("latest", "1220_43"); }},
                10, 10,
                com.gempukku.swccgo.framework.StartingSetup.DefaultLSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields,
                com.gempukku.swccgo.framework.VirtualTableScenario.Open);
        var card = scn.GetDSCard("latest").getBlueprint();
        org.junit.Assert.assertEquals("Deploy on table. Your capital starship weapon destiny draws are +1. During your deploy phase, may use 1 Force to [download] a starship weapon (for free) on your capital starship. If a starship was just hit, may place this Effect in Lost Pile to make that starship forfeit = 0.",
                card.getGameText());
        org.junit.Assert.assertNull(card.getLegacyVersion());
        // batch R8: the current text is the Master List wording again
        org.junit.Assert.assertTrue(card.getGameText().contains("on your capital"));
    }

    /** A battle at the system between your Star Destroyer with a Turbolaser Battery and a Corellian Corvette (armor 4). */
    private VirtualTableScenario fired(boolean withTargeting) {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        scn.StartGame();
        if (withTargeting) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("targeting"));
        }
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("star"), scn.GetLSCard("corvette"));
        scn.AttachCardsTo(scn.GetDSCard("star"), scn.GetDSCard("turbo"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        scn.DSUseCardAction(scn.GetDSCard("turbo"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        return scn;
    }

    private boolean mayUse(VirtualTableScenario scn) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.DSDecisionAvailable("response") && scn.DSActionAvailable("forfeit = 0")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSDecisionAvailable("response") && scn.DSActionAvailable("forfeit = 0");
    }

    @Test
    public void PrecisionTargetingAddsOneToEachCapitalStarshipWeaponDestinyDraw() {
        //two destinies of 3, minus 2, against armor 4: a hit only with the bonus
        var scn = fired(false);
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("corvette").isHit());
        scn = fired(true);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("corvette").isHit());
    }

    @Test
    public void PrecisionTargetingMayBeLostToMakeAJustHitStarshipForfeitZero() {
        var scn = fired(true);
        assertTrue(mayUse(scn));
        scn.DSUseCardAction(scn.GetDSCard("targeting"), "forfeit = 0");
        scn.PassAllResponses();
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("corvette")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("targeting")));
    }

    @Test
    public void PrecisionTargetingMayStayOnTableAfterAHit() {
        var scn = fired(true);
        assertTrue(mayUse(scn));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("targeting"));
        assertEquals(8, scn.GetForfeit(scn.GetLSCard("corvette")));
    }

    @Test
    public void PrecisionTargetingDeploysAStarshipWeaponOnYourCapitalStarshipForOneForce() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        var star = scn.GetDSCard("star");
        var turbo2 = scn.GetDSCard("turbo2");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("targeting"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, star, scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("turbo"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(turbo2, scn.GetDSCard("tielaser"), scn.GetDSCard("blaster"));
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("targeting"), "Deploy starship weapon");
        scn.PassForceUseResponses();
        assertTrue(selectable(scn, scn.DS, turbo2));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("tielaser")));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("blaster")));
        scn.DSChooseCard(turbo2);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(star, turbo2));
        assertEquals(0, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("targeting"), "Deploy starship weapon"));
    }
}
