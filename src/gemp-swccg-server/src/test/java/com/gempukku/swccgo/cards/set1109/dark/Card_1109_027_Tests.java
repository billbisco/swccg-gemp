package com.gempukku.swccgo.cards.set1109.dark;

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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsBike", "8_83");
                }},
                new HashMap<>() {{
                    put("aratech", "1109_27");
                    put("atst", "8_171");
                    put("watts", "8_104");
                    put("marquand", "8_106");
                    put("biker", "8_92");
                    put("bike", "8_169");
                    put("vader", "1_168");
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
    public void AratechCorporationStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("aratech").getBlueprint();
        assertEquals("Aratech Corporation", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AratechCorporationMakesAtStsPowerPlusOne() {
        var scn = GetScenario();
        var aratech = scn.GetDSCard("aratech");
        var atst = scn.GetDSCard("atst");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(aratech);
        scn.MoveCardsToLocation(site, atst);
        assertEquals(4, scn.game().getModifiersQuerying().getPower(scn.gameState(), atst), scn.epsilon);
    }

    @Test
    public void AratechCorporationAtStsAndSpeederBikesOfBothPlayersArePowerAndForfeitPlusOne() {
        var scn = GetScenario();
        var bike = scn.GetDSCard("bike");
        var atst = scn.GetDSCard("atst");
        var lsBike = scn.GetLSCard("lsBike");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, bike, atst, lsBike, scn.GetDSCard("biker"));
        scn.BoardAsPilot(bike, scn.GetDSCard("biker"));
        int power = scn.GetPower(bike);
        int trooper = scn.GetForfeit(scn.GetDSCard("biker"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("aratech"));
        scn.SkipToDSTurn();
        assertEquals(power + 1, scn.GetPower(bike));
        assertEquals(4, scn.GetForfeit(bike));
        assertEquals(5, scn.GetForfeit(atst));
        assertEquals(4, scn.GetForfeit(lsBike));
        assertEquals(trooper, scn.GetForfeit(scn.GetDSCard("biker")));
    }

    private void deployPhaseWithInHand(VirtualTableScenario scn, PhysicalCardImpl... hand) {
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("aratech"));
        scn.MoveCardsToDSHand(hand);
        scn.SkipToDSTurn(Phase.DEPLOY);
        for (int i = 0; i < 6; i++) {
            scn.MoveCardsToTopOfDSForcePile(scn.GetDSFiller(i + 1));
        }
        for (String key : new String[]{"atst", "bike", "biker", "watts", "marquand", "vader"}) {
            if (scn.GetDSCard(key).getZone() != Zone.HAND) {
                scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(key));
            }
        }
    }

    @Test
    public void AratechCorporationRevealsAnAtStToDeployAPilotWithIt() {
        var scn = GetScenario();
        var aratech = scn.GetDSCard("aratech");
        var atst = scn.GetDSCard("atst");
        var watts = scn.GetDSCard("watts");
        var site = scn.GetDSStartingLocation();
        deployPhaseWithInHand(scn, atst);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(aratech);
        scn.DSChooseCard(atst);
        scn.PassAllResponses();
        assertTrue(selectable(scn, scn.DS, watts));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("biker")));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("vader")));
        scn.DSChooseCard(watts);
        scn.PassAllResponses();
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertAtLocation(site, atst);
        assertTrue(scn.IsAboardAsPilot(atst, watts));
        assertEquals(force - 3 - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.MoveCardsToDSHand(scn.GetDSCard("bike"));
        assertFalse(scn.DSCardActionAvailable(aratech));
    }

    @Test
    public void AratechCorporationRevealsAPilotToDeployASpeederBikeWithHim() {
        var scn = GetScenario();
        var aratech = scn.GetDSCard("aratech");
        var bike = scn.GetDSCard("bike");
        var watts = scn.GetDSCard("watts");
        deployPhaseWithInHand(scn, watts);
        scn.DSUseCardAction(aratech);
        scn.DSChooseCard(watts);
        scn.PassAllResponses();
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("atst")));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("marquand")));
        scn.DSChooseCard(bike);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(bike, watts));
    }

    @Test
    public void AratechCorporationIsNotOfferedForANonUniquePilotOrOutsideYourDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("aratech"));
        scn.MoveCardsToDSHand(scn.GetDSCard("biker"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("aratech")));
        scn.MoveCardsToDSHand(scn.GetDSCard("atst"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("aratech")));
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
