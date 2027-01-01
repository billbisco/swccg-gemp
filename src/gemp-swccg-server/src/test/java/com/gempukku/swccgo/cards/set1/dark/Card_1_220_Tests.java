package com.gempukku.swccgo.cards.set1.dark;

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

public class Card_1_220_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kabe", "1_14");
                    put("talz", "1_31");
                    put("skiff", "6_88");
                    put("rebel", "1_28");
                    put("mosEisley", "1_133");
                }},
                new HashMap<>() {{
                    put("juice", "1_220");
                    put("cantina", "1_290");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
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
    public void JuriJuiceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("juice").getBlueprint();

        assertEquals("Juri Juice", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void JuriJuiceDeploysOnAlienOnlyWithCantinaMosEisleyOrSailBargeOnTable() {
        var scn = GetScenario();
        var talz = scn.GetLSCard("talz");
        var rebel = scn.GetLSCard("rebel");
        var juice = scn.GetDSCard("juice");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, talz, rebel);
        scn.MoveCardsToDSHand(juice);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(juice));
        scn.SkipToLSTurn();
        scn.MoveLocationToTable(cantina);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(juice);
        assertTrue(scn.DSHasCardChoiceNotAvailable(rebel));
        scn.DSChooseCard(talz);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(talz, juice));
    }

    @Test
    public void JuriJuiceStopsAlienFromApplyingAbilityTowardBattleDestiny() {
        var scn = GetScenario();
        var talz = scn.GetLSCard("talz");
        var juice = scn.GetDSCard("juice");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(dsSite, talz);
        assertEquals(1, scn.GetBattleDestinyAbility(talz), scn.epsilon);
        scn.AttachCardsTo(talz, juice);
        assertEquals(0, scn.GetBattleDestinyAbility(talz), scn.epsilon);
        assertEquals(1, scn.GetAbility(talz), scn.epsilon);
    }

    @Test
    public void JuriJuiceStopsKabeFromStealing() {
        var scn = GetScenario();
        var kabe = scn.GetLSCard("kabe");
        var juice = scn.GetDSCard("juice");
        var cantina = scn.GetDSCard("cantina");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(dsSite, kabe, trooper);
        scn.AttachCardsTo(trooper, blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(kabe));
        scn.AttachCardsTo(kabe, juice);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(kabe));
    }

    @Test
    public void JuriJuiceIsCanceledWhenAlienMovesToMosEisley() {
        var scn = GetScenario();
        var talz = scn.GetLSCard("talz");
        var mosEisley = scn.GetLSCard("mosEisley");
        var juice = scn.GetDSCard("juice");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        assertTrue(scn.IsAdjacentTo(dsSite, mosEisley));
        scn.MoveCardsToLocation(dsSite, talz);
        scn.AttachCardsTo(talz, juice);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(talz, mosEisley);
        scn.PassAllResponses();
        assertAtLocation(mosEisley, talz);
        assertInZone(Zone.LOST_PILE, juice);
    }

    @Test
    public void JuriJuiceIsNotCanceledWhenDeployedOnAlienAlreadyAtMosEisley() {
        var scn = GetScenario();
        var talz = scn.GetLSCard("talz");
        var mosEisley = scn.GetLSCard("mosEisley");
        var juice = scn.GetDSCard("juice");

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, talz);
        scn.MoveCardsToDSHand(juice);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(juice);
        scn.DSChooseCard(talz);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(talz, juice));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(talz, juice));
    }

    @Test
    public void JuriJuiceIsNotCanceledByDrivingToMosEisleyButIsByWalkingThereLater() {
        var scn = GetScenario();
        var talz = scn.GetLSCard("talz");
        var skiff = scn.GetLSCard("skiff");
        var mosEisley = scn.GetLSCard("mosEisley");
        var juice = scn.GetDSCard("juice");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, skiff);
        scn.BoardAsPilot(skiff, talz);
        scn.AttachCardsTo(talz, juice);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(skiff, mosEisley);
        scn.PassAllResponses();
        assertAtLocation(mosEisley, skiff);
        scn.DSPass();
        scn.LSUseCardAction(talz, "Disembark");
        scn.PassAllResponses();
        assertAtLocation(mosEisley, talz);
        assertTrue(scn.IsAttachedTo(talz, juice));

        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(talz, dsSite);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(talz, juice));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(talz, mosEisley);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, juice);
    }

    @Test
    public void JuriJuiceIsCanceledWhenAlienRidesToMosEisleyAsPassenger() {
        var scn = GetScenario();
        var talz = scn.GetLSCard("talz");
        var skiff = scn.GetLSCard("skiff");
        var rebel = scn.GetLSCard("rebel");
        var mosEisley = scn.GetLSCard("mosEisley");
        var juice = scn.GetDSCard("juice");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(dsSite, skiff);
        scn.BoardAsPilot(skiff, rebel);
        scn.BoardAsPassenger(skiff, talz);
        scn.AttachCardsTo(talz, juice);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(skiff, mosEisley);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, juice);
    }
}
