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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("torpedoes", "1_158");
                    put("precise", "7_99");
                }},
                new HashMap<>() {{
                    put("alert", "1220_25");
                    put("devastator", "1_301");
                    put("tarkin", "1_179");
                    put("tatooine", "1_289");
                    put("praji", "1_167");
                    put("star", "1_302");
                    put("bast", "1_165");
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
    public void AlertMyStarDestroyerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("alert").getBlueprint();

        assertEquals("Alert My Star Destroyer!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AlertMyStarDestroyerDeploysOnTable() {
        var scn = GetScenario();
        var alert = scn.GetDSCard("alert");

        scn.StartGame();
        scn.MoveCardsToDSHand(alert);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(alert));
        scn.DSDeployCard(alert);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, alert);
    }

    @Test
    public void AlertMyStarDestroyerPreventsPowerReductionOnStarDestroyersPilotedByAnImperial() {
        var scn = GetScenario();
        var alert = scn.GetDSCard("alert");
        var devastator = scn.GetDSCard("devastator");
        var tarkin = scn.GetDSCard("tarkin");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        scn.BoardAsPilot(devastator, tarkin);
        scn.MoveCardsToDSSideOfTable(alert);
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromHavingPowerReduced(
                scn.gameState(), devastator, scn.DS));
    }

    private void deployPhaseWithInHand(VirtualTableScenario scn, String handKey, String deckKey) {
        var system = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("alert"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToDSHand(scn.GetDSCard(handKey));
        scn.SkipToDSTurn(Phase.DEPLOY);
        for (int i = 1; i <= 12; i++) {
            scn.MoveCardsToTopOfDSForcePile(scn.GetDSFiller(i));
        }
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("bast"), scn.GetDSCard(deckKey));
    }

    @Test
    public void AlertMyStarDestroyerRevealsACapitalStarshipToDeployItsMatchingPilotWithIt() {
        var scn = GetScenario();
        var alert = scn.GetDSCard("alert");
        var devastator = scn.GetDSCard("devastator");
        var praji = scn.GetDSCard("praji");
        deployPhaseWithInHand(scn, "devastator", "praji");
        scn.DSUseCardAction(alert, "Reveal");
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("bast")));
        scn.DSChooseCard(praji);
        scn.PassAllResponses();
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), devastator);
        assertTrue(scn.IsAboardAsPilot(devastator, praji));
    }

    @Test
    public void AlertMyStarDestroyerRevealsAPilotToDeployHisMatchingCapitalStarship() {
        var scn = GetScenario();
        var alert = scn.GetDSCard("alert");
        var devastator = scn.GetDSCard("devastator");
        var praji = scn.GetDSCard("praji");
        deployPhaseWithInHand(scn, "praji", "devastator");
        scn.DSUseCardAction(alert, "Reveal");
        scn.DSChooseCard(praji);
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("star")));
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(devastator, praji));
        scn.LSPass();
        scn.MoveCardsToDSHand(scn.GetDSCard("star"));
        assertFalse(scn.DSCardActionAvailable(alert, "Reveal"));
    }

    @Test
    public void AlertMyStarDestroyerIsOnlyUsedDuringYourDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("alert"));
        scn.MoveCardsToDSHand(scn.GetDSCard("devastator"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("alert"), "Reveal"));
    }

    /** Precise Hit reduces the Star Destroyer's power by 4 during a battle. */
    private int powerAfterPreciseHit(VirtualTableScenario scn, boolean imperialPilot) {
        var system = scn.GetDSCard("tatooine");
        var star = scn.GetDSCard("star");
        var precise = scn.GetLSCard("precise");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("alert"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, star, scn.GetLSCard("xwing"));
        if (imperialPilot) {
            scn.BoardAsPilot(star, scn.GetDSCard("bast"));
        }
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        scn.MoveCardsToLSHand(precise);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        int before = scn.GetPower(star);
        scn.LSPlayCard(precise);
        for (var choice : new PhysicalCardImpl[]{scn.GetLSCard("torpedoes"), star}) {
            if (scn.LSHasCardChoiceAvailable(choice)) {
                scn.LSChooseCard(choice);
            }
        }
        scn.PassAllResponses();
        return scn.GetPower(star) - before;
    }

    @Test
    public void AlertMyStarDestroyerPowerOfADestroyerPilotedByAnImperialIsNotReduced() {
        var scn = GetScenario();
        assertEquals(0, powerAfterPreciseHit(scn, true));
    }

    @Test
    public void AlertMyStarDestroyerPowerOfADestroyerWithoutAnImperialPilotIsReduced() {
        var scn = GetScenario();
        assertEquals(-4, powerAfterPreciseHit(scn, false));
    }

    /** The card search shows the whole Reserve Deck; is this card one that may be chosen? */
    private boolean selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; i++) {
            if (shown[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }
}
