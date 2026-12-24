package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_225_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("landing", "225_44");
                    put("yutani", "8_1"); // Captain Yutani (scout, deploy 2, ability 1)
                    put("leia", "8_8"); // Daughter Of Skywalker (scout, ability 5)
                    put("madine", "8_14"); // General Crix Madine (no scout, deploy 3)
                }},
                new HashMap<>() {{
                    put("bast", "1_165"); // (deploy 2)
                    put("biker", "8_95"); // Corporal Avarik (scout, deploy 2)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EndorRebelLandingSiteForestStatsAreCorrect() {
        /**
         * Title: Endor: Rebel Landing Site (Forest)
         * Side: Light
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Icons: Light Force, Dark Force, Endor, Exterior Site, Planet, Virtual Set 25
         * Keywords: Forest
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("landing").getBlueprint();

        assertEquals("Endor: Rebel Landing Site (Forest)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.ENDOR);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_25);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("landing"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("landing"), Icon.DARK_FORCE));
        assertEquals("Your scouts of ability < 5 are deploy -1 and defense value +2 here.", card.getLocationLightSideGameText());
        assertEquals("Unless you occupy, you must first use 1 Force to deploy a non-scout character here.", card.getLocationDarkSideGameText());
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FOREST);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int LightPays(String card, boolean landing) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("landing"));
        scn.MoveCardsToHand(scn.GetLSCard(card));
        LSReady(scn, 10);
        return LSPays(scn, card, landing ? scn.GetLSCard("landing") : scn.GetLSStartingLocation());
    }

    @Test
    public void EndorRebelLandingSiteMakesYourScoutsOfAbilityLessThanFiveDeployMinusOneHere() {
        assertEquals(2 - 1, LightPays("yutani", true));
        assertEquals(2, LightPays("yutani", false));
        assertEquals(3, LightPays("madine", true));
    }

    @Test
    public void EndorRebelLandingSiteAddsTwoToDefenseValueOfYourScoutsOfAbilityLessThanFiveHere() {
        for (String card : List.of("yutani", "leia", "madine")) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("landing"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(card));
            int elsewhere = scn.GetDefense(scn.GetLSCard(card));
            scn.MoveCardsToLocation(scn.GetLSCard("landing"), scn.GetLSCard(card));
            assertEquals(elsewhere + (card.equals("yutani") ? 2 : 0), scn.GetDefense(scn.GetLSCard(card)));
        }
    }

    @Test
    public void EndorRebelLandingSiteDoesNotHelpOpponentsScouts() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("landing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("biker"));
        int elsewhere = scn.GetDefense(scn.GetDSCard("biker"));
        scn.MoveCardsToLocation(scn.GetLSCard("landing"), scn.GetDSCard("biker"));
        assertEquals(elsewhere, scn.GetDefense(scn.GetDSCard("biker")));
    }

    private int DarkPays(String card, boolean occupied) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("landing"));
        if (occupied) scn.MoveCardsToLocation(scn.GetLSCard("landing"), scn.GetDSCard("storm"));
        scn.MoveCardsToHand(scn.GetDSCard(card));
        DSReady(scn, 6);
        return DSPays(scn, card, scn.GetLSCard("landing"));
    }

    @Test
    public void EndorRebelLandingSiteMakesDarkSideFirstUseOneForceToDeployNonScoutCharacterUnlessOccupying() {
        assertEquals(2 + 1, DarkPays("bast", false));
        assertEquals(2, DarkPays("bast", true));
        assertEquals(DarkPays("biker", true), DarkPays("biker", false));
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    private int DSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }
}
