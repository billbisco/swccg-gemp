package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.Icon;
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

/** Send A Detachment Down */
public class Card_1_229_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("cell", "1_286"); // Death Star: Level 4 Military Corridor
                    put("bay", "1_291"); // Tatooine: Docking Bay 94
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("card", "1_229"); // Send A Detachment Down
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SendADetachmentDownStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Send A Detachment Down", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void SendADetachmentDownUsesTwoForceToDeployOnATatooineSiteTargetingATrooperOnDeathStar() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(scn.GetDSCard("cell"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("cell"), scn.GetDSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("bay")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("cell")));
        scn.DSChooseCard(site);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper2")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, scn.GetDSCard("card")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** Attrition against Light Side for a battle destiny of 3 at Tatooine: Docking Bay 94, with the target at this place. */
    private int Attrition(boolean reached) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var bay = scn.GetDSCard("bay");
        var trooper = scn.GetDSCard("trooper");
        scn.MoveLocationToTable(scn.GetDSCard("cell"));
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(scn.GetDSCard("cell"), trooper);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(site);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(bay, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (reached)
            scn.MoveCardsToLocation(site, trooper);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(bay);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void SendADetachmentDownAddsOneToAttritionInTatooineBattlesWhenTheTargetHasReachedIt() {
        // Vader adds 1 to his battle destiny
        assertEquals(3 + 1, Attrition(false));
        assertEquals(3 + 1 + 1, Attrition(true));
    }
}
