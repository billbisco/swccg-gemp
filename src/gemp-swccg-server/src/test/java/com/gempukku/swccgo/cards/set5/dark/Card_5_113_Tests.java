package com.gempukku.swccgo.cards.set5.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.CaptureCharacterOnTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bounty */
public class Card_5_113_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("droid", "1_24"); // R2-X2 (Artoo-Extoo)
                }},
                new HashMap<>() {{
                    put("card", "5_113"); // Bounty
                    put("bossk", "4_92"); // Bossk
                    put("trooper", "1_194"); // Stormtrooper
                    put("corridor", "1_284"); // Detention Block Corridor
                    put("lost1", "1_168"); // Darth Vader
                    put("stormtrooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BountyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Bounty", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void BountyDeploysOnlyOnOpponentsNonDroidCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("droid"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("droid")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetDSCard("card")));
    }

    private void Capture(VirtualTableScenario scn, String escort) {
        var action = new TopLevelGameTextAction(scn.GetDSCard(escort), VirtualTableScenario.DS, scn.GetDSCard(escort).getCardId());
        scn.carryOutEffectInPhaseActionByPlayer(VirtualTableScenario.DS, scn.GetDSCard(escort), new CaptureCharacterOnTableEffect(action, scn.GetLSCard("luke")));
        scn.PassAllResponses();
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(escort), scn.GetLSCard("luke")));
    }

    private VirtualTableScenario GetCapturedBy(String escort) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(8).toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard(escort), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        Capture(scn, escort);
        return scn;
    }

    private void Deliver(VirtualTableScenario scn, String escort) {
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scn.GetDSCard(escort), "Deliver captive to prison");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("corridor"), scn.GetLSCard("luke")));
    }

    @Test
    public void BountyRetrievesForfeitMinusTwoWhenBountyHunterTransfersCaptiveToPrison() {
        var scn = GetCapturedBy("bossk");
        assertEquals(8, scn.GetDSLostPileCount());
        Deliver(scn, "bossk");
        assertEquals(8 - (7 - 2), scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void BountyDoesNothingWhenSeizedByAnotherCharacter() {
        var scn = GetCapturedBy("trooper");
        Deliver(scn, "trooper");
        assertEquals(8, scn.GetDSLostPileCount());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetDSCard("card")));
    }

    @Test
    public void BountyDoesNothingWhenTheBountyHunterThatSeizedTheCharacterDoesNotDeliverIt() {
        var scn = GetCapturedBy("bossk");
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("trooper"));
        scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        Deliver(scn, "trooper");
        assertEquals(8, scn.GetDSLostPileCount());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetDSCard("card")));
    }
}
