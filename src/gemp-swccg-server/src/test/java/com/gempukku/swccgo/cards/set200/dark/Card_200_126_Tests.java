package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cloud City: Security Tower */
public class Card_200_126_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("pursuit", "5_37"); // Captive Pursuit
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "200_126"); // Cloud City: Security Tower
                    put("methods", "206_13"); // Any Methods Necessary
                    put("binders", "5_106"); // Binders
                    put("despair", "5_116"); // Despair
                    put("aiiii", "5_130"); // Aiiii! Aaa! Agggggggggg!
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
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
    public void SecurityTowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Cloud City: Security Tower", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.CLOUD_CITY);
        }});
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
            add(Keyword.PRISON);
        }});
    }

    @Test
    public void SecurityTowerLightSideReleasesCaptiveHereForThreeForceWhileControlling() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, luke, han);
        scn.gameState().imprisonCharacter(scn.game(), luke, card);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Release a captive");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.isCaptive());
        assertAtLocation(card, luke);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void SecurityTowerLightSideReleasesNobodyWithoutControl() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, luke, han, trooper);
        scn.gameState().imprisonCharacter(scn.game(), luke, card);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card, "Release"));
    }

    @Test
    public void SecurityTowerDarkSideMayTakeDespairIntoHandWhenAnyMethodsNecessaryIsPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var methods = scn.GetDSCard("methods");
        var binders = scn.GetDSCard("binders");
        var despair = scn.GetDSCard("despair");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToDSHand(methods);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(binders, despair);
        scn.DSPlayCard(methods);
        scn.LSPass();
        scn.DSUseCardAction(card, "Despair");
        scn.PassAllResponses();
        scn.DSChooseCard(despair);
        scn.PassAllResponses();
        assertInHand(despair);
    }

    @Test
    public void SecurityTowerCancelsAiiii() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var aiiii = scn.GetDSCard("aiiii");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, luke, trooper);
        scn.gameState().imprisonCharacter(scn.game(), luke, card);
        scn.MoveCardsToLocation(lsSite, leia);
        scn.MoveCardsToDSHand(aiiii);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSPlayCard(aiiii);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lost, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, aiiii);
    }

    @Test
    public void SecurityTowerCancelsCaptivePursuit() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var pursuit = scn.GetLSCard("pursuit");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(dsSite, vader, luke, han);
        scn.CaptureCardWith(vader, luke);
        scn.MoveCardsToLSHand(pursuit);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.LSPlayCard(pursuit);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(pursuit));
    }
}
