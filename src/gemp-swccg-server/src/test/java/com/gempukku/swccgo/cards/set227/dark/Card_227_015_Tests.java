package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
                    put("obi", "1_21");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("leia", "1_17");
            }},
            new HashMap<>() {{
                    put("pau", "227_16");
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("trooper", "1_194");
                    put("other", "1_290");
            }},
            10,
            10,
            StartingSetup.DefaultLSGroundLocation,
            new StartingSetup.StartingLocation("227_015"),
            StartingSetup.NoLSStartingInterrupts,
            StartingSetup.NoDSStartingInterrupts,
            StartingSetup.NoLSShields,
            StartingSetup.NoDSShields,
            VirtualTableScenario.Open
        );
    }

    @Test
    public void UtapauRepublicControlledStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("starting-location").getBlueprint();
        
        assertEquals("Utapau", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("starting-location"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("starting-location"), Icon.LIGHT_FORCE));
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_27);
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.CLONE_ARMY);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void UtapauRepublicControlledMayBeStartingLocationFrontSideUp() {
        //test1: Utapau (Republic Controlled) deploys as the starting location
        //test2: it starts front side up (not flipped)
        var scn = GetScenario();

        var system = scn.GetDSStartingLocation();

        scn.StartGame();

        assertEquals(Zone.LOCATIONS, system.getZone()); //test1
        assertEquals(Title.Utapau, system.getTitle()); //test1
        assertTrue(system.getBlueprint().isFrontOfDoubleSidedCard()); //test2
        assertFalse(system.isFlipped()); //test2
    }

    /** Force used to deploy the character to the site while an X-wing is, or is not, at Utapau. */
    private int ForceUsedToDeploy(String character, String site, boolean lightSideControlsUtapau) {
        var scn = GetScenario();
        var card = scn.GetLSCard(character);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("pau"));
        scn.MoveLocationToTable(scn.GetDSCard("other"));
        if (lightSideControlsUtapau)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(card);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.LSChooseCard(scn.GetDSCard(site));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(site), card);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void UtapauRepublicControlledMakesJediDeployForOneLessToUtapauSitesWhileLightSideControls() {
        //test1: Obi-Wan costs 1 less at Utapau: Pau City while Light Side controls Utapau
        //test2: not while Light Side does not control it
        //test3: not at a site of another planet
        //test4: not for Leia, who is no Jedi
        int normal = ForceUsedToDeploy("obi", "pau", false); //test2
        assertEquals(5, normal); //test2
        assertEquals(4, ForceUsedToDeploy("obi", "pau", true)); //test1
        assertEquals(5, ForceUsedToDeploy("obi", "other", true)); //test3
        assertEquals(3, ForceUsedToDeploy("leia", "pau", true)); //test4
    }

    @Test
    public void UtapauRepublicControlledIsConqueredByADarkSideForceDrainAtAnUtapauSite() {
        var scn = GetScenario();
        //test1: a drain at a site of another planet does not flip it
        //test2: a drain at an Utapau site does
        //test3: then a Light Side drain at an Utapau site flips it back

        var utapau = scn.GetDSStartingLocation();
        var pau = scn.GetDSCard("pau");
        var other = scn.GetDSCard("other");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(pau);
        scn.MoveLocationToTable(other);
        scn.MoveCardsToLocation(other, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(pau, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(other);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(utapau.isFlipped()); //test1
        scn.LSPass();
        scn.DSForceDrainAt(pau);
        scn.PassAllResponses();
        assertTrue(utapau.isFlipped()); //test2
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.BlueprintIconCheck(utapau.getBlueprint(), new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SEPARATIST);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_27);
        }});

        scn.MoveCardsToDSHand(trooper);
        scn.MoveCardsToLocation(pau, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(pau);
        scn.PassAllResponses();
        assertFalse(utapau.isFlipped()); //test3
    }

    @Test
    public void UtapauIsConqueredWhenDarkSideWinsABattleAtAnUtapauSiteAndThenGivesItABattleDestiny() {
        var scn = GetScenario();
        //test1: front side up, a TIE fighter alone draws no battle destiny at Utapau
        //test2: Dark Side wins a battle at Pau City: flipped
        //test3: back side up, the TIE fighter draws one battle destiny at Utapau, the X-wing none

        var utapau = scn.GetDSStartingLocation();
        var pau = scn.GetDSCard("pau");

        scn.StartGame();
        scn.MoveLocationToTable(pau);
        scn.MoveCardsToLocation(utapau, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(pau, scn.GetDSCard("vader"), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(utapau);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSBattleDestinyCount()); //test1
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSInitiateBattle(pau);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        assertTrue(utapau.isFlipped()); //test2
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(utapau);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount()); //test3
        assertEquals(0, scn.GetLSBattleDestinyCount()); //test3
    }
}
