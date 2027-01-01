package com.gempukku.swccgo.cards.set5.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Into The Ventilation Shaft, Lefty */
public class Card_5_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_54"); // Into The Ventilation Shaft, Lefty
                    put("vane", "5_30"); // Weather Vane
                    put("quarters", "5_80"); // Cloud City: Guest Quarters
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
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
    public void IntoTheVentilationShaftLeftyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Into The Ventilation Shaft, Lefty", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void IntoTheVentilationShaftLeftyRelocatesYourCharacterFromCloudCitySiteToWeatherVane() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.MoveCardsToLocation(lsSite, luke);
        scn.MoveCardsToLocation(dsSite, han);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(card);
        assertTrue(scn.LSHasCardChoiceNotAvailable(han));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, luke) || scn.IsAttachedTo(vane, luke));
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }

    @Test
    public void IntoTheVentilationShaftLeftyMayBePlayedJustAfterBattleIsInitiated() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.MoveCardsToLocation(lsSite, luke, vader);
        scn.MoveCardsToLSHand(card);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(lsSite);
        scn.PassForceUseResponses();
        scn.LSPlayCard(card);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, luke) || scn.IsAttachedTo(vane, luke));
    }

    @Test
    public void IntoTheVentilationShaftLeftyRestoresHitCharacterToNormal() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var vane = scn.GetLSCard("vane");
        var quarters = scn.GetLSCard("quarters");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.MoveLocationToTable(quarters);
        scn.MoveCardsToLocation(quarters, luke, vader, han);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToLSHand(card);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(quarters);
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(saber, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        scn.LSPlayCard(card);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, luke) || scn.IsAttachedTo(vane, luke));
        assertFalse(luke.isHit());
    }

    @Test
    public void IntoTheVentilationShaftLeftyNeedsWeatherVaneOnTable() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(card));
    }
}
