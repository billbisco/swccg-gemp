package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Hyperdrive Generator's Gone / We'll Need A New One (V) */
public class Card_210_025_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("outskirts", "11_42"); // Tatooine: City Outskirts
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                    put("credits", "12_42"); // Credits Will Do Fine
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("falcon", "1_143"); // Millennium Falcon
                    put("destiny", "1_19"); // Luke Skywalker
                    put("naboo", "12_78"); // Naboo (Light)
                    put("yavin", "1_135"); // Yavin 4
                    put("jarjar", "11_4"); // Jar Jar Binks
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "210_25"); // The Hyperdrive Generator's Gone (V) / We'll Need A New One (V)
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("maulship", "1_301"); // Devastator
                    put("driver", "1_180"); // Imperial Pilot
                }},
                20, 20,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("card", "210_25");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                        scn.LSChoose("Left"); // Watto's Junkyard next to the Marketplace
                        scn.LSChooseCard(scn.GetLSCard("junkyard"));
                        scn.LSChoose("Left"); // City Outskirts next to Watto's Junkyard
                    }
                }, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheHyperdriveGeneratorsGoneWellNeedANewOneVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("The Hyperdrive Generator's Gone", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetStarted() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void TheHyperdriveGeneratorsGoneWellNeedANewOneVDeploysItsTwoSitesAndCreditsWillDoFine() {
        var scn = GetStarted();
        assertTrue(scn.GetLSCard("outskirts").getZone().isInPlay());
        assertTrue(scn.GetLSCard("junkyard").getZone().isInPlay());
        assertTrue(scn.GetLSCard("credits").getZone().isInPlay());
    }

    /** "Unless present with Qui-Gon": Qui-Gon aboard the Falcon at the same site is not present with Maul. */
    @Test
    public void TheHyperdriveGeneratorsGoneWellNeedANewOneVMaulIsImmuneToAttritionUnlessPresentWithQuiGon() {
        var scn = GetStarted();
        var maul = scn.GetDSCard("maul");
        var site = scn.GetLSCard("outskirts");
        scn.MoveCardsToLocation(site, maul);
        assertTrue(scn.IsImmuneToAttrition(maul));
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"));
        assertFalse(scn.IsImmuneToAttrition(maul));
        scn.MoveCardsToLocation(site, scn.GetLSCard("falcon"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("quigon"));
        assertTrue(scn.IsImmuneToAttrition(maul));
    }

    @Test
    public void TheHyperdriveGeneratorsGoneWellNeedANewOneVTakesAnEpisodeISystemIntoHandOncePerGame() {
        var scn = GetStarted();
        scn.SkipToLSTurn(Phase.CONTROL);
        var objective = scn.GetLSCard("card");
        scn.LSUseCardAction(objective, "Take Episode I system");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("naboo"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("naboo"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(objective, "Take Episode I system"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(objective, "Take Episode I system"));
    }

    @Test
    public void TheHyperdriveGeneratorsGoneWellNeedANewOneVAllowsAliensAndEpisodeIJediButNoRebelsWithAbility() {
        var scn = GetStarted();
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("jarjar"), scn.GetLSCard("quigon"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(12);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("jarjar")));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("luke")));
    }

    @Test
    public void TheHyperdriveGeneratorsGoneWellNeedANewOneVFlipsWithFourCardsBeneathCreditsWillDoFine() {
        var scn = GetStarted();
        var credits = scn.GetLSCard("credits");
        scn.StackCardsOn(credits, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetLSCard("card").isFlipped());
        scn.StackCardsOn(credits, scn.GetLSFiller(4));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.GetLSCard("card").isFlipped());
    }
}
