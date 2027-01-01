package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("corvette", "1_140");
                    put("trooper", "1_28");
                    put("nabrun", "1_97");
                }},
                new HashMap<>() {{
                    put("meteor", "3_107");
                    put("jundland", "1_293");
                    put("pit", "6_170");
                    put("tatooine", "1_289");
                    put("cantina", "1_290");
                }},
                10,
                10,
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
    public void MeteorImpactStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("meteor").getBlueprint();

        assertEquals("Meteor Impact?", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MeteorImpactCostsTwoForceAndTargetsCharacterOnSamePlanet() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var meteor = scn.GetDSCard("meteor");
        var cantina = scn.GetDSCard("cantina");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, luke);
        scn.MoveCardsToDSHand(meteor);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(meteor);
        assertFalse(scn.DSHasCardChoiceAvailable(cantina));
        assertFalse(scn.DSHasCardChoiceAvailable(lsSite));
        scn.DSChooseCard(dsSite);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dsSite, meteor));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void MeteorImpactCannotTargetCharacterOnAnotherPlanet() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var meteor = scn.GetDSCard("meteor");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke);
        scn.MoveCardsToDSHand(meteor);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(meteor));
    }

    @Test
    public void MeteorImpactTargetMayMoveTowardItButNotAway() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var meteor = scn.GetDSCard("meteor");
        var jundland = scn.GetDSCard("jundland");
        var pit = scn.GetDSCard("pit");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(jundland);
        scn.MoveLocationToTable(pit);
        assertTrue(scn.IsAdjacentTo(dsSite, jundland));
        assertTrue(scn.IsAdjacentTo(jundland, pit));
        scn.MoveCardsToLocation(jundland, luke, trooper);
        scn.MoveCardsToDSHand(meteor);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(meteor);
        scn.DSChooseCard(dsSite);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(trooper, "Move");
        assertTrue(scn.LSHasCardChoicesAvailable(dsSite, pit));
        scn.LSChooseCard(pit);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(luke, "Move");
        assertTrue(scn.LSHasCardChoiceNotAvailable(pit));
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, luke);
        assertInZone(Zone.LOST_PILE, meteor);
    }

    @Test
    public void MeteorImpactTargetMayNotLeaveThePlanet() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var corvette = scn.GetLSCard("corvette");
        var trooper = scn.GetLSCard("trooper");
        var nabrun = scn.GetLSCard("nabrun");
        var meteor = scn.GetDSCard("meteor");
        var jundland = scn.GetDSCard("jundland");
        var tatooine = scn.GetDSCard("tatooine");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(jundland);
        scn.MoveCardsToLocation(jundland, luke, trooper);
        scn.MoveCardsToLocation(tatooine, corvette);
        scn.MoveCardsToDSHand(meteor);
        scn.MoveCardsToLSHand(nabrun);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(meteor);
        scn.DSChooseCard(dsSite);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSCardActionAvailable(trooper, "Shuttle"));
        assertFalse(scn.LSCardActionAvailable(luke, "Shuttle"));
        scn.LSPlayCard(nabrun);
        scn.LSChooseCard(jundland);
        scn.LSChooseCard(lsSite);
        assertTrue(scn.LSHasCardChoiceAvailable(trooper));
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
    }
}
