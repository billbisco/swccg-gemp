package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speak", "6_55");
                    put("luke", "1_19");
                    put("sonluke", "4_1");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("dungeon", "6_164");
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
    public void IMustBeAllowedToSpeakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("speak").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void IMustBeAllowedToSpeakIsImmuneToAlter() {
        var scn = GetScenario();
        var speak = scn.GetLSCard("speak");
        assertTrue(speak.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void IMustBeAllowedToSpeakDeploysOnAJabbasPalaceSite() {
        var scn = GetScenario();
        var speak = scn.GetLSCard("speak");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLSHand(speak);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(speak);
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.LSChooseCard(dungeon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dungeon, speak));
    }

    /** The Dungeon, without Light Side Force icons, is on table; Light Side has the cards in hand and 10 Force. */
    private void DungeonOnTable(VirtualTableScenario scn, boolean withEffect, PhysicalCardImpl... hand) {
        var speak = scn.GetLSCard("speak");
        var dungeon = scn.GetDSCard("dungeon");
        scn.MoveLocationToTable(dungeon);
        if (withEffect)
            scn.AttachCardsTo(dungeon, speak);
        scn.MoveCardsToLSHand(hand);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    @Test
    public void IMustBeAllowedToSpeakLetsLukeDeployThereRegardlessOfPresence() {
        var scn = GetScenario();
        //test1: Luke may deploy there
        //test2: Obi-Wan may not
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        DungeonOnTable(scn, true, luke, obiwan);
        scn.LSDeployCard(obiwan);
        assertTrue(scn.LSHasCardChoiceNotAvailable(dungeon)); //test2
        scn.LSPass();
        scn.LSDeployCard(luke);
        assertTrue(scn.LSHasCardChoiceAvailable(dungeon)); //test1
    }

    @Test
    public void IMustBeAllowedToSpeakIsWhatLetsLukeDeployThere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        DungeonOnTable(scn, false, luke);
        scn.LSDeployCard(luke);
        assertTrue(scn.LSHasCardChoiceNotAvailable(dungeon));
    }

    @Test
    public void IMustBeAllowedToSpeakLetsLukeDeployThereRegardlessOfLocationDeploymentRestrictions() {
        var scn = GetScenario();
        //test1: this Luke deploys only on Dagobah or Cloud City
        var sonluke = scn.GetLSCard("sonluke");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        DungeonOnTable(scn, true, sonluke);
        scn.LSDeployCard(sonluke);
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation())); //test1
        scn.LSChooseCard(dungeon);
        scn.PassAllResponses();
        assertAtLocation(dungeon, sonluke);
    }

    private boolean ImmuneToAllAttrition(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }

    @Test
    public void IMustBeAllowedToSpeakRelocatesToLukeDeployedThereAndMakesHimImmuneToAttritionWhileOnTatooine() {
        var scn = GetScenario();
        //test1: the Effect is now on Luke
        //test2: immune to attrition on Tatooine
        //test3: elsewhere only his own immunity to attrition < 3
        var speak = scn.GetLSCard("speak");
        var luke = scn.GetLSCard("luke");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        DungeonOnTable(scn, true, luke);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(dungeon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, speak)); //test1
        assertTrue(ImmuneToAllAttrition(scn, luke)); //test2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        assertTrue(ImmuneToAllAttrition(scn, luke));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        assertFalse(ImmuneToAllAttrition(scn, luke)); //test3
    }

    @Test
    public void IMustBeAllowedToSpeakStaysWhenLukeDeploysToAnotherSite() {
        var scn = GetScenario();
        var speak = scn.GetLSCard("speak");
        var luke = scn.GetLSCard("luke");
        var dungeon = scn.GetDSCard("dungeon");
        scn.StartGame();
        DungeonOnTable(scn, true, luke);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dungeon, speak));
        assertFalse(ImmuneToAllAttrition(scn, luke));
    }
}
