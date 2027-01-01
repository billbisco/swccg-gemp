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
import static org.junit.Assert.assertTrue;

/** Karie Neth */
public class Card_9_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gray2", "9_70"); // Gray Squadron 2
                    put("ywing", "1_147"); // Y-wing
                    put("telsij", "9_23"); // Lieutenant Telsij
                    put("torp", "1_158"); // Proton Torpedoes
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "9_18"); // Karie Neth
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KarieNethStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Karie Neth", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.GRAY_SQUADRON);
            add(Keyword.GUNNER);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    @Test
    public void KarieNethAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        var ship = scn.GetLSCard("ywing");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ship);
        scn.BoardAsPilot(ship, scn.GetLSCard("card"));
        assertEquals(4, scn.GetPower(ship));
    }

    /** The lowest destiny with which the starship's Proton Torpedoes hit the Star Destroyer. */
    private int LowestHit(String ship, String pilot, boolean withTelsij) {
        for (int destiny = 0; destiny <= 7; ++destiny) {
            var scn = GetScenario();
            scn.StartGame();
            var system = scn.GetLSStartingLocation();
            var starfighter = scn.GetLSCard(ship);
            scn.MoveCardsToLocation(system, starfighter, scn.GetDSCard("isd"));
            scn.BoardAsPilot(starfighter, scn.GetLSCard(pilot));
            if (withTelsij)
                scn.BoardAsPassenger(starfighter, scn.GetLSCard("telsij"));
            scn.AttachCardsTo(starfighter, scn.GetLSCard("torp"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(4);
            scn.LSInitiateBattle(system);
            scn.PassAllResponses();
            scn.PrepareLSDestiny(destiny);
            scn.LSUseCardAction(scn.GetLSCard("torp"));
            scn.LSChooseCard(scn.GetDSCard("isd"));
            scn.PassAllResponses();
            if (scn.GetDSCard("isd").isHit())
                return destiny;
        }
        return 8;
    }

    @Test
    public void KarieNethAddsOneToWeaponDestinyOrTwoWithTelsijOrInGraySquadron2() {
        int without = LowestHit("ywing", "luke", false);
        assertTrue(without <= 7);
        assertEquals(without - 1, LowestHit("ywing", "card", false));
        assertEquals(without - 2, LowestHit("ywing", "card", true));
        assertEquals(without - 2, LowestHit("gray2", "card", false));
    }
}
