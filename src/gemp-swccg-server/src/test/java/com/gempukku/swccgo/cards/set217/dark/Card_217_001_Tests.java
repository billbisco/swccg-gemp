package com.gempukku.swccgo.cards.set217.dark;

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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** An Effective Demonstration */
public class Card_217_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                }},
                new HashMap<>() {{
                    put("card", "217_1"); // An Effective Demonstration
                    put("ignition", "2_130"); // Commence Primary Ignition
                    put("deathstar", "2_143"); // Death Star
                    put("laser", "2_161"); // Superlaser
                    put("alderaan", "1_281"); // Alderaan
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("bay", "1_285"); // Death Star: Docking Bay 327
                    put("warroom", "1_287"); // Death Star: War Room
                    put("core", "1_283"); // Death Star: Central Core
                    put("trooper", "1_194"); // Stormtrooper
                    put("copy", "217_1"); // An Effective Demonstration
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AnEffectiveDemonstrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("An Effective Demonstration", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Death Star, with four sites, fires at the given system (no sites) with destiny 0: total 4. */
    private VirtualTableScenario FireSuperlaser(boolean effect, String target) {
        var scn = GetScenario();
        var system = target.equals(Title.Alderaan) ? scn.GetDSCard("alderaan") : scn.GetLSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(system);
        for (String name : List.of("corridor", "bay", "warroom", "core"))
            scn.MoveLocationToTable(scn.GetDSCard(name));
        scn.AttachCardsTo(scn.GetDSCard("deathstar"), scn.GetDSCard("laser"));
        scn.GetDSCard("deathstar").setSystemOrbited(target);
        if (effect)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertEquals(0, scn.GetIconCount(scn.GetDSCard("deathstar"), Icon.LIGHT_FORCE));
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void AnEffectiveDemonstrationAddsFiveToAttemptsToBlowAwayAlderaanAndThenOneLightSideIconAtDeathStar() {
        //test1: 0 + 4 sites + 5; test2: without the Effect; test3: another system
        var scn = FireSuperlaser(true, Title.Alderaan);
        assertTrue(scn.GetDSCard("alderaan").isBlownAway()); //test1
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("deathstar"), Icon.LIGHT_FORCE)); //test1
        scn = FireSuperlaser(false, Title.Alderaan);
        assertFalse(scn.GetDSCard("alderaan").isBlownAway()); //test2
        scn = FireSuperlaser(true, Title.Kessel);
        assertFalse(scn.GetLSCard("kessel").isBlownAway()); //test3
        assertEquals(0, scn.GetIconCount(scn.GetDSCard("deathstar"), Icon.LIGHT_FORCE)); //test3
    }

    @Test

    public void AnEffectiveDemonstrationTakesSuperlaserIntoHandFromReserveDeckOncePerGame() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("trooper"), scn.GetDSCard("laser"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take Superlaser");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("laser"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("laser"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void AnEffectiveDemonstrationSecondCopyMayNotDeployWhileOneIsOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("copy"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        scn.LSPass();
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("copy")));
    }
}
