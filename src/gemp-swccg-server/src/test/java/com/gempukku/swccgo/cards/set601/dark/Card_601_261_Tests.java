package com.gempukku.swccgo.cards.set601.dark;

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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_261_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("wedge", "15_16"); // Wedge
                    put("solo", "15_14"); // Solo
                }},
                new HashMap<>() {{
                    put("rumors", "601_261"); // Ominous Rumors (V)
                    put("bunker", "8_160"); // Endor: Bunker
                    put("dense", "8_162"); // Endor: Dense Forest
                    put("great", "8_165"); // Endor: Great Forest
                    put("door", "8_159"); // Endor: Back Door
                    put("biker", "8_92"); // Biker Scout Trooper
                    put("biker2", "8_92"); // Biker Scout Trooper
                    put("bike", "8_169"); // Speeder Bike
                    put("bike2", "8_169"); // Speeder Bike
                    put("igar", "8_94"); // Commander Igar, an [Endor] Imperial
                    put("fenson", "8_108"); // Navy Trooper Fenson
                    put("grond", "8_102"); // Lieutenant Grond
                    put("guard", "15_161"); // Emperor's Royal Guard, an Imperial without [Endor]
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OminousRumorsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rumors").getBlueprint();
        assertEquals("Ominous Rumors", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
            add(Icon.LEGACY_BLOCK_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private void PlaceOnEndor(VirtualTableScenario scn, String... names) {
        for (String name : names) {
            var site = scn.GetDSCard(name);
            scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Endor", null).getFirst());
        }
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceOnEndor(scn, "bunker", "door");
        return scn;
    }

    @Test
    public void OminousRumorsDeploysOnBunker() {
        var scn = GetPreparedScenario();
        var rumors = scn.GetDSCard("rumors");
        scn.MoveCardsToDSHand(rumors);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(rumors);
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("bunker"))) {
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("door")));
            scn.DSChooseCard(scn.GetDSCard("bunker"));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), rumors));
    }

    @Test
    public void OminousRumorsHelpsOnlyYourScoutsAboardSpeederBikes() {
        var scn = GetPreparedScenario();
        var door = scn.GetDSCard("door");
        var biker = scn.GetDSCard("biker");
        var onFoot = scn.GetDSCard("biker2");
        var other = scn.GetDSCard("igar");
        scn.MoveCardsToLocation(door, scn.GetDSCard("bike"), scn.GetDSCard("bike2"), onFoot);
        scn.BoardAsPilot(scn.GetDSCard("bike"), biker);
        scn.BoardAsPilot(scn.GetDSCard("bike2"), other);
        assertNotEquals(5, scn.GetDefense(biker));
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"));
        var query = scn.game().getModifiersQuerying();
        assertEquals(5, scn.GetDefense(biker));
        assertNotEquals(5, scn.GetDefense(onFoot));
        assertNotEquals(5, scn.GetDefense(other));
        assertTrue(query.isImmuneToCardTitle(scn.gameState(), biker, "Clash Of Sabers"));
        assertFalse(query.isImmuneToCardTitle(scn.gameState(), onFoot, "Clash Of Sabers"));
        assertFalse(query.isImmuneToCardTitle(scn.gameState(), other, "Clash Of Sabers"));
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

    /** Dark Side's deploy phase with the Effect on the Bunker, controlled or not, and these cards in Reserve Deck. */
    private VirtualTableScenario GetDeployPhase(boolean controls) {
        var scn = GetPreparedScenario();
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"));
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("biker"));
        if (!controls)
            scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("ben"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("igar"), scn.GetDSCard("fenson"), scn.GetDSCard("grond"), scn.GetDSCard("guard"), scn.GetDSCard("dense"), scn.GetDSCard("great"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void OminousRumorsDeploysEndorImperialHereFromReserveDeckOncePerTurn() {
        var scn = GetDeployPhase(true);
        //test1: an [Endor] Imperial except Fenson or Grond, or a forest
        //test2: here
        //test3: once per turn
        var rumors = scn.GetDSCard("rumors");
        scn.DSUseCardAction(rumors, "Deploy card from Reserve Deck");
        assertTrue(DSMayChoose(scn, scn.GetDSCard("igar"))); //test1
        assertTrue(DSMayChoose(scn, scn.GetDSCard("dense"))); //test1
        assertFalse(DSMayChoose(scn, scn.GetDSCard("fenson"))); //test1
        assertFalse(DSMayChoose(scn, scn.GetDSCard("grond"))); //test1
        assertFalse(DSMayChoose(scn, scn.GetDSCard("guard"))); //test1
        scn.DSChooseCard(scn.GetDSCard("igar"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("bunker")))
            assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("door"))); //test2
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("bunker")))
            scn.DSChooseCard(scn.GetDSCard("bunker"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("bunker"), scn.GetDSCard("igar")); //test2
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(rumors)); //test3
    }

    @Test
    public void OminousRumorsDeploysForestFromReserveDeck() {
        var scn = GetDeployPhase(true);
        var great = scn.GetDSCard("great");
        scn.DSUseCardAction(scn.GetDSCard("rumors"), "Deploy card from Reserve Deck");
        scn.DSChooseCard(great);
        for (int i = 0; i < 3 && scn.DSAnyDecisionsAvailable() && !scn.DSDecisionAvailable("optional") && great.getZone() != Zone.LOCATIONS; ++i) {
            if (scn.DSDecisionAvailable("side"))
                scn.DSChoose("Left");
            else
                scn.DSChooseAnyCard();
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, great);
    }

    @Test
    public void OminousRumorsDeploysNothingUnlessYouControlBunker() {
        var scn = GetDeployPhase(false);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("rumors")));
    }

    @Test
    public void OminousRumorsIsCanceledWhenOpponentControlsThreeEndorSites() {
        var scn = GetPreparedScenario();
        var rumors = scn.GetDSCard("rumors");
        PlaceOnEndor(scn, "dense");
        scn.AttachCardsTo(scn.GetDSCard("bunker"), rumors);
        scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(scn.GetDSCard("door"), scn.GetLSCard("wedge"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), rumors));
        scn.MoveCardsToLocation(scn.GetDSCard("dense"), scn.GetLSCard("solo"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, rumors);
    }
}
