package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("karie", "9_18");
                    put("gray1", "9_69");
                    put("gray2", "9_70");
                    put("cannon", "1_158");
                    put("telsij", "9_23");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KarieNethStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("karie").getBlueprint();

        assertEquals("Karie Neth", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GRAY_SQUADRON);
            add(Keyword.GUNNER);
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void KarieNethAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        var gray1 = scn.GetLSCard("gray1");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gray1);
        int power = gray1.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(gray1, scn.GetLSCard("karie"));
        assertEquals(power + 2, scn.GetPower(gray1));
    }

    /** The starship fires at a TIE of maneuver 3 and draws the destiny; says whether the TIE is hit. */
    private boolean Hits(String ship, boolean withTelsij, int destiny) {
        var scn = GetScenario();
        var starship = scn.GetLSCard(ship);
        var cannon = scn.GetLSCard("cannon");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), starship, tie);
        scn.BoardAsPilot(starship, scn.GetLSCard("karie"));
        if (withTelsij)
        scn.BoardAsPassenger(starship, scn.GetLSCard("telsij"));
        scn.AttachCardsTo(starship, cannon);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(cannon, "Fire");
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        return tie.isHit();
    }

    @Test
    public void KarieNethAddsToEachWeaponDestinyDrawOfYourStarshipSheIsAboard() {
        //test1: 1 on another starship; test2: 2 on Gray Squadron 2; test3: 2 with Telsij
        assertTrue(Hits("gray1", false, 3)); //test1
        assertFalse(Hits("gray1", false, 2));
        assertTrue(Hits("gray2", false, 2)); //test2
        assertFalse(Hits("gray2", false, 1));
        assertTrue(Hits("gray1", true, 2)); //test3
        assertFalse(Hits("gray1", true, 1));
    }
}
