package com.gempukku.swccgo.cards.set1113.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1113_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("otherbay", "1_136");
                    put("traveler", "1_19");
                    put("smuggler", "1_11");
                }},
                new HashMap<>() {{
                    put("bay", "1113_20");
                    put("traveler", "1_194");
                    put("smuggler", "1_172");
                }},
                20,
                20,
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
    public void KesselSpiceMinesDockingBayStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bay").getBlueprint();
        assertEquals("Kessel: Spice Mines - Docking Bay", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("Your docking bay transit from here requires 1 Force (free if your smuggler present).", card.getLocationDarkSideGameText());
        assertEquals("Your docking bay transit from here requires 3 Force (free if your smuggler present).", card.getLocationLightSideGameText());
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.HOTH);
            add(Icon.EXTERIOR_SITE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario MovePhase(String player, String smugglerOf, int force) {
        var scn = GetScenario();
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        if (player.equals("LS"))
            scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(scn.GetLSCard("otherbay"));
        scn.MoveCardsToLocation(bay, player.equals("LS") ? scn.GetLSCard("traveler") : scn.GetDSCard("traveler"));
        if (smugglerOf.equals("LS"))
            scn.MoveCardsToLocation(bay, scn.GetLSCard("smuggler"));
        if (smugglerOf.equals("DS"))
            scn.MoveCardsToLocation(bay, scn.GetDSCard("smuggler"));
        scn.SkipToPhase(Phase.MOVE);
        if (player.equals("LS")) {
            scn.DrainLSForcePileTo(0);
            scn.EnsureLSForcePile(force);
        }
        else {
            scn.DrainDSForcePileTo(0);
            scn.EnsureDSForcePile(force);
        }
        return scn;
    }

    private void DarkTransits(String smugglerOf, int force) {
        var scn = MovePhase("DS", smugglerOf, force);
        var traveler = scn.GetDSCard("traveler");
        scn.DSUseCardAction(scn.GetDSCard("bay"), "transit");
        scn.DSChooseCard(scn.GetLSCard("otherbay"));
        scn.DSChooseCard(traveler);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("otherbay"), traveler);
        assertEquals(0, scn.GetDSForcePileCount());
    }

    private void LightTransits(String smugglerOf, int force) {
        var scn = MovePhase("LS", smugglerOf, force);
        var traveler = scn.GetLSCard("traveler");
        scn.LSUseCardAction(scn.GetDSCard("bay"), "transit");
        scn.LSChooseCard(scn.GetLSCard("otherbay"));
        scn.LSChooseCard(traveler);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("otherbay"), traveler);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void KesselSpiceMinesDockingBayDarkTransitFromHereCostsOne() {
        DarkTransits("none", 1);
    }

    @Test
    public void KesselSpiceMinesDockingBayLightTransitFromHereCostsThree() {
        LightTransits("none", 3);
    }

    @Test
    public void KesselSpiceMinesDockingBayDarkCannotTransitWithoutForce() {
        var scn = MovePhase("DS", "none", 0);
        scn.DSUseCardAction(scn.GetDSCard("bay"), "transit");
        scn.DSChooseCard(scn.GetLSCard("otherbay"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("traveler")));
    }

    @Test
    public void KesselSpiceMinesDockingBayLightCannotTransitForTwoForce() {
        var scn = MovePhase("LS", "none", 2);
        scn.LSUseCardAction(scn.GetDSCard("bay"), "transit");
        scn.LSChooseCard(scn.GetLSCard("otherbay"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("traveler")));
    }

    @Test
    public void KesselSpiceMinesDockingBayDarkTransitIsFreeWithDarkSmugglerPresent() {
        DarkTransits("DS", 0);
    }

    @Test
    public void KesselSpiceMinesDockingBayLightTransitIsFreeWithLightSmugglerPresent() {
        LightTransits("LS", 0);
    }

    @Test
    public void KesselSpiceMinesDockingBayDarkTransitIsNotFreeWithOpponentsSmuggler() {
        DarkTransits("LS", 1);
    }

    @Test
    public void KesselSpiceMinesDockingBayLightTransitIsNotFreeWithOpponentsSmuggler() {
        LightTransits("DS", 3);
    }
}
