package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_208_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("village", "208_23");
                    put("prophecy", "208_14"); // Prophecy Of The Force
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("ben", "15_9");
                    put("landspeeder", "1_149"); // Luke's X-34 Landspeeder
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EndorEwokVillageStatsAreCorrect() {
        /**
         * Title: Endor: Ewok Village
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Icons: Dark Force x1, Light Force x2, Endor, Interior Site, Exterior Site, Planet, Virtual Set 8
         * Set: Virtual Set 8
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("village").getBlueprint();

        assertEquals("Endor: Ewok Village", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("village"), Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("village"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.ENDOR);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("village"));
        return scn;
    }

    @Test
    public void EndorEwokVillageLetsNoVehiclesBeHere() {
        var scn = Table();
        scn.MoveCardsToLSHand(scn.GetLSCard("landspeeder"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("landspeeder"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("village")));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("han"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("village")));
    }

    private VirtualTableScenario AfterDrain(String companion) {
        var scn = Table();
        scn.AttachCardsTo(scn.GetLSCard("village"), scn.GetLSCard("prophecy"));
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard(companion));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        DSDrain(scn, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void EndorEwokVillageKeepsProphecyOfTheForceHereWhileLukeHere() {
        var scn = AfterDrain("luke");
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("village"), scn.GetLSCard("prophecy")));
        scn = AfterDrain("han");
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("prophecy")));
    }

    @Test
    public void EndorEwokVillageDarkSideForceDrainIsMinusOneHere() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetDSCard("vader"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("village"), VirtualTableScenario.DS), scn.epsilon);
        scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard("ben"));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("village"), VirtualTableScenario.LS), scn.epsilon);
    }

    private int DarkGeneration(String companion, boolean effectHere) {
        var scn = Table();
        scn.AttachCardsTo(effectHere ? scn.GetLSCard("village") : scn.GetLSStartingLocation(), scn.GetLSCard("prophecy"));
        scn.MoveCardsToLocation(scn.GetLSCard("village"), scn.GetLSCard(companion));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn();
        return Math.round(scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("village"), VirtualTableScenario.DS));
    }

    @Test
    public void EndorEwokVillageDarkSideForceGenerationIsMinusOneHereWhileSetEightEffectWithLuke() {
        int full = DarkGeneration("han", true);
        assertEquals(full - 1, DarkGeneration("luke", true));
        assertEquals(DarkGeneration("han", false), DarkGeneration("luke", false));
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }
}
