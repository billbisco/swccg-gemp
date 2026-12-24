package com.gempukku.swccgo.cards.set3.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_132_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("pilot", "1_27");
                    put("tech", "2_19");
                    put("bolt", "1_38");
                    put("caller", "1_34");
                }},
                new HashMap<>() {{
                    put("telemetry", "3_132");
                    put("probe", "3_90");
                    put("probe2", "3_90");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("eisley", "1_295");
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
    public void ProbeTelemetryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("telemetry").getBlueprint();

        assertEquals("Probe Telemetry", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String SEARCH = "Search a Lost Pile";
    private static final String DEPLOY = "Make cards deploy -1";

    private VirtualTableScenario lostPileOfOpponent(int force, String... probes) {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("telemetry"));
        scn.StartGame();
        for (var probe : probes) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(probe));
        }
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("rebel"), scn.GetLSCard("pilot"), scn.GetLSCard("tech"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.PassControlActions();
        return scn;
    }

    @Test
    public void ProbeTelemetryPlacesAsManyNonUniqueCardsOutOfPlayAsProbeDroidsOnTable() {
        var scn = lostPileOfOpponent(2, "probe", "probe2");
        scn.DSPlayCard(scn.GetDSCard("telemetry"), SEARCH);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetChoiceMin());
        assertEquals(2, scn.DSGetChoiceMax());
        //not unique Luke
        assertEquals(3, scn.DSGetSelectableCount());
        scn.ChooseCardBPFromSelection(scn.DS, scn.GetLSCard("pilot"), scn.GetLSCard("tech"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("pilot"), scn.GetLSCard("tech"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
        assertEquals(0, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("telemetry"));
    }

    @Test
    public void ProbeTelemetryMaySearchYourOwnLostPile() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.MoveCardsToDSHand(scn.GetDSCard("telemetry"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probe"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("rebel"));
        scn.MoveCardsToTopOfDSLostPile(stormtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("telemetry"), SEARCH);
        scn.DSChooseCard(stormtrooper);
        scn.PassAllResponses();
        scn.ChooseCardBPFromSelection(scn.DS, stormtrooper);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, stormtrooper);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("rebel"));
    }

    @Test
    public void ProbeTelemetryCountsProbeDroidStolenByOpponent() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var probe = scn.GetDSCard("probe");
        scn.MoveCardsToDSHand(scn.GetDSCard("telemetry"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, probe, scn.GetLSCard("luke"));
        scn.AttachCardsTo(probe, scn.GetLSCard("bolt"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("caller"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("caller"));
        scn.LSChooseCard(probe);
        scn.PassAllResponses();
        assertEquals(scn.LS, probe.getOwner());
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("rebel"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("telemetry"), SEARCH);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetChoiceMin());
        scn.ChooseCardBPFromSelection(scn.DS, scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("rebel"));
    }

    @Test
    public void ProbeTelemetryMayNotSearchWithoutProbeDroidOrWithOneForce() {
        var withoutProbe = lostPileOfOpponent(2);
        assertFalse(withoutProbe.DSCardPlayAvailable(withoutProbe.GetDSCard("telemetry"), SEARCH));
        var withOneForce = lostPileOfOpponent(1, "probe");
        assertFalse(withOneForce.DSCardPlayAvailable(withOneForce.GetDSCard("telemetry"), SEARCH));
    }

    private VirtualTableScenario probeOnTatooine() {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("telemetry"), scn.GetDSCard("vader"), scn.GetDSCard("stormtrooper"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("probe"));
        //your characters on another planet and opponent's characters do not matter
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetLSCard("luke"));
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void ProbeTelemetryMakesYourCardsDeployMinusOneToRelatedSitesForRemainderOfTurn() {
        var scn = probeOnTatooine();
        var telemetry = scn.GetDSCard("telemetry");
        scn.DSPlayCard(telemetry, DEPLOY);
        scn.DSChooseCard(scn.GetDSCard("probe"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, telemetry);
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("vader"), scn.GetDSCard("eisley"));
        assertEquals(force - 5, scn.GetDSForcePileCount());
        scn.LSPass();
        //not at an unrelated site
        force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("stormtrooper"), scn.GetLSStartingLocation());
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ProbeTelemetryDeployBonusEndsAtEndOfTurn() {
        var scn = probeOnTatooine();
        scn.DSPlayCard(scn.GetDSCard("telemetry"), DEPLOY);
        scn.DSChooseCard(scn.GetDSCard("probe"));
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("vader"), scn.GetDSCard("eisley"));
        assertEquals(force - 6, scn.GetDSForcePileCount());
    }

    @Test
    public void ProbeTelemetryNeedsProbeDroidToBeYourOnlyCharacterOnThePlanet() {
        var scn = probeOnTatooine();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("telemetry"), DEPLOY));
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("vader"), scn.GetDSCard("eisley"));
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("telemetry"), DEPLOY));
    }
}
