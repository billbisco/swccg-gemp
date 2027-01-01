package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("duo", "10_2");
                    put("falcon", "1_143");
                    put("corvette", "1_140");
                    put("droid", "3_1");
                    put("luke", "1_19");
                    put("feeling", "1_91");
                    put("tatooine", "1_127");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("suspended", "4_116");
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
    public void ArtooAndThreepioStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("duo").getBlueprint();

        assertEquals("Artoo & Threepio", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.REFLECTIONS_II);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASTROMECH);
            add(ModelType.PROTOCOL);
        }});
    }

    @Test
    public void ArtooAndThreepioMayPilotOnlyFalcon() {
        for (String starship : new String[]{"falcon", "corvette"}) {
            var scn = GetScenario();
            var duo = scn.GetLSCard("duo");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard(starship));
            scn.MoveCardsToLSHand(duo);
            scn.EnsureLSForcePile(5);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSDeployCard(duo);
            scn.LSChooseCard(scn.GetLSCard(starship));
            if (starship.equals("falcon"))
                scn.LSChoose("Pilot");
            scn.PassAllResponses();
            assertEquals(starship.equals("falcon"), scn.IsAboardAsPilot(scn.GetLSCard(starship), duo));
            assertEquals(starship.equals("corvette"), scn.IsAboardAsPassenger(scn.GetLSCard(starship), duo));
        }
    }

    @Test
    public void ArtooAndThreepioLetsAllDroidsBeBattled() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("droid"), scn.GetDSCard("vader"));
            if (onTable)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("duo"));
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(onTable, scn.DSCanInitiateBattle(site));
        }
    }

    @Test
    public void ArtooAndThreepioPreventsBattleDamageOnlyForPlayerWithoutAbility() {
        for (boolean ability : new boolean[]{false, true}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("duo"), scn.GetDSCard("vader"));
            if (ability)
                scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"));
            scn.SkipToPhase(Phase.BATTLE);
            int lost = scn.GetLSLostPileCount();
            scn.DSInitiateBattle(site);
            scn.SkipToDamageSegment(false);
            scn.PassAllResponses();
            // Vader's power 6 against 2, or 3 with the trooper
            if (ability)
                assertEquals(3, scn.GetUnpaidLSBattleDamage());
            else
                assertFalse(scn.IsActiveBattle());
            assertEquals(lost, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void ArtooAndThreepioTakesBadFeelingCardIntoHandOncePerTurn() {
        var scn = GetScenario();
        var duo = scn.GetLSCard("duo");
        var feeling = scn.GetLSCard("feeling");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), duo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(feeling, scn.GetLSCard("luke"));
        scn.LSUseCardAction(duo, "Take card into hand");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(feeling);
        scn.PassAllResponses();
        assertInHand(feeling);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(duo, "Take card into hand"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(duo, "Take card into hand"));
    }

    @Test
    public void ArtooAndThreepioSuspendsBadFeelingHaveI() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToSideOfTable(scn.DS, scn.GetDSCard("suspended"));
            if (onTable)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("duo"));
            scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
            scn.EnsureLSForcePile(6);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("luke"), scn.GetLSStartingLocation());
            assertEquals(force - (onTable ? 3 : 5), scn.GetLSForcePileCount());
        }
    }
}
