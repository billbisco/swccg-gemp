package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Impressive, Most Impressive */
public class Card_601_167_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_167"); // Impressive, Most Impressive
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("beaten", "5_163"); // You Are Beaten
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("barrier", "1_249"); // Imperial Barrier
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
    public void ImpressiveMostImpressiveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Impressive, Most Impressive", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ImpressiveMostImpressiveCancelsYouAreBeaten() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke, vader);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(beaten);
        scn.MoveCardsToLSHand(card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(beaten);
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(beaten));
        assertTrue(scn.GetLSLostPile().contains(card));
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), luke) > 0);
    }

    @Test
    public void ImpressiveMostImpressiveCancelsImperialBarrierTargetingYourJedi() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var barrier = scn.GetDSCard("barrier");

        assertTrue(ImperialBarrierMayBeCanceled(scn, "obi"));
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(barrier));
    }

    @Test
    public void ImpressiveMostImpressiveDoesNotCancelImperialBarrierTargetingNonJedi() {
        var scn = GetScenario();


        assertFalse(ImperialBarrierMayBeCanceled(scn, "luke"));
    }

    @Test
    public void ImpressiveMostImpressiveTakesFirstWeaponsSegmentActionWhenOpponentInitiates() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke, vader);
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToLSHand(card);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(lsSite);
        scn.PassForceUseResponses();
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    private boolean ImperialBarrierMayBeCanceled(VirtualTableScenario scn, String characterName) {
        var character = scn.GetLSCard(characterName);
        var barrier = scn.GetDSCard("barrier");
        scn.StartGame();
        scn.MoveCardsToLSHand(character, scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(barrier);
        scn.EnsureLSForcePile(8);
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(character);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        scn.DSPlayCard(barrier);
        scn.PassForceUseResponses();
        return scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"));
    }
}
