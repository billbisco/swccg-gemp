package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_213_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi, a Jedi
                    put("wedge", "15_16"); // Wedge
                }},
                new HashMap<>() {{
                    put("closely", "213_22"); // Working Much More Closely
                    put("maul", "213_10"); // Maul, [Set 13]
                    put("oldMaul", "11_54"); // Darth Maul, not [Set 13]
                    put("qira", "217_19"); // Qi'ra, Top Lieutenant
                    put("visage", "200_107"); // Image Of The Dark Lord (V), a hologram without [Dagobah]
                    put("emperor", "4_135"); // Visage Of The Emperor, a [Dagobah] hologram
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WorkingMuchMoreCloselyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("closely").getBlueprint();
        assertEquals("Working Much More Closely", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    /** May the pending Dark Side choice from a card pile be made with this card? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    private void Place(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("closely"));
    }

    @Test
    public void WorkingMuchMoreCloselyCancelsYourHologramsExceptDagobah() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("visage"), scn.GetDSCard("emperor"));
        scn.MoveCardsToDSHand(scn.GetDSCard("closely"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("closely"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("closely"), scn.GetDSCard("emperor"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("visage"));
    }

    @Test
    public void WorkingMuchMoreCloselyCancelsHologramBeingDeployed() {
        var scn = GetScenario();
        var visage = scn.GetDSCard("visage");
        Place(scn);
        scn.MoveCardsToDSHand(visage);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(visage);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, visage);
    }

    /** The attrition below which the character is immune. */
    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void WorkingMuchMoreCloselyHelpsMaulOnlyWhilePresentWithOpponentsJedi() {
        var scn = GetScenario();
        var maul = scn.GetDSCard("maul");
        var site = scn.GetDSStartingLocation();
        Place(scn);
        scn.MoveCardsToLocation(site, maul, scn.GetLSCard("wedge"));
        assertEquals(6, scn.GetDefense(maul));
        assertEquals(5, AttritionImmunity(scn, maul), scn.epsilon);
        scn.MoveCardsToLocation(site, scn.GetLSCard("ben"));
        assertEquals(8, scn.GetDefense(maul));
        assertEquals(Float.MAX_VALUE, AttritionImmunity(scn, maul), scn.epsilon);
    }

    @Test
    public void WorkingMuchMoreCloselyDeploysQiraOncePerGameWithSetThirteenMaul() {
        var scn = GetScenario();
        //test1: not with another Maul
        //test2: Qi'ra is deployed from Reserve Deck for her cost
        //test3: once per game
        var closely = scn.GetDSCard("closely");
        var qira = scn.GetDSCard("qira");
        var site = scn.GetDSStartingLocation();
        Place(scn);
        scn.MoveCardsToLocation(site, scn.GetDSCard("oldMaul"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(qira);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(closely)); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("oldMaul"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(qira);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(closely);
        assertTrue(DSMayChoose(scn, qira));
        assertFalse(DSMayChoose(scn, scn.GetDSFiller(1)));
        scn.DSChooseCard(qira);
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(site))
            scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, qira); //test2
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(closely)); //test3
    }

    @Test
    public void WorkingMuchMoreCloselyIsPlacedInUsedPileWhenMaulIsLost() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var maul = scn.GetDSCard("oldMaul");
        Place(scn);
        scn.MoveCardsToLocation(site, maul, scn.GetLSCard("ben"), scn.GetLSCard("wedge"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("Choose Force to lose or a card from battle to forfeit"); ++i) {
            if (scn.LSDecisionAvailable("battle destiny?"))
                scn.LSChooseNo();
            else if (scn.DSDecisionAvailable("battle destiny?"))
                scn.DSChooseNo();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("closely"));
        scn.DSChooseCard(maul);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, maul);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("closely"));
    }
}
