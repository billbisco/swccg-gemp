package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Ten Numb */
public class Card_9_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blue5", "9_63"); // Blue Squadron 5
                    put("luke", "1_19"); // Luke Skywalker
                    put("bwing", "7_140"); // B-wing Attack Fighter
                    put("xwing", "1_146"); // X-wing
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("kessel", "1_126"); // Kessel
                    put("card", "9_29"); // Ten Numb
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TenNumbStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ten Numb", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLUE_SQUADRON);
            add(Keyword.GUNNER);
        }});
    }

    private int Cost(boolean aboard) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("blue5"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(aboard ? scn.GetLSCard("blue5") : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void TenNumbDeploysForTwoLessAboardBlueSquadronFive() {
        assertEquals(2, Cost(false));
        assertEquals(2 - 2, Cost(true));
    }

    /** Blue Squadron 5 (2 for each of its destinies) fires Proton Torpedoes at a Star Destroyer with armor 6 and a destiny of 3. */
    private boolean Hits(boolean ten) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSCard("kessel");
        var blue5 = scn.GetLSCard("blue5");
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, blue5, scn.GetLSCard("xwing"), destroyer);
        scn.AttachCardsTo(blue5, scn.GetLSCard("torpedoes"));
        scn.BoardAsPilot(blue5, ten ? scn.GetLSCard("card") : scn.GetLSCard("luke"));
        if (ten)
            assertEquals(4 + 2, scn.GetPower(blue5));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"), "Fire");
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
        return destroyer.isHit();
    }

    @Test
    public void TenNumbAddsTwoToPowerAndToTotalWeaponDestinyOfABWing() {
        assertTrue(Hits(true));
        assertFalse(Hits(false));
    }
}
