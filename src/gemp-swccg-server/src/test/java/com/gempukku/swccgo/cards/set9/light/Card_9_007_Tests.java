package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("verrack", "9_7");
                    put("liberty", "9_76");
                    put("homeone", "9_74");
                    put("battery", "9_89");
                    put("xwing", "1_146");
                    put("torpedoes", "9_88");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("destroyer", "1_302");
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
    public void CaptainVerrackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("verrack").getBlueprint();

        assertEquals("Captain Verrack", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.MON_CALAMARI, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUNNER);
            add(Keyword.CAPTAIN);
        }});
    }

    private void Setup(VirtualTableScenario scn, boolean verrackAboard) {
        var verrack = scn.GetLSCard("verrack");
        var liberty = scn.GetLSCard("liberty");
        var battery = scn.GetLSCard("battery");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, liberty);
        if (verrackAboard)
            scn.BoardAsPassenger(liberty, verrack);
        scn.MoveCardsToLSHand(battery);
    }

    @Test
    public void CaptainVerrackStarshipWeaponsAtSameLocationDeployAndFireForOneLessForce() {
        var scn = GetScenario();
        //test1: Heavy Turbolaser Battery deploys for 3 instead of 4
        //test2: fires for 1 instead of 2
        for (var aboard : new boolean[] {false, true}) {
            scn = GetScenario();
        var battery = scn.GetLSCard("battery");
        var liberty = scn.GetLSCard("liberty");
        var destroyer = scn.GetDSCard("destroyer");
            Setup(scn, aboard);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), destroyer);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(10);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCard(battery);
            scn.LSChooseCard(liberty);
            scn.PassAllResponses();
            assertEquals(aboard ? 3 : 4, force - scn.GetLSForcePileCount()); //test1
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
            force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(battery);
            scn.LSChooseCard(destroyer);
            scn.PassAllResponses();
            assertEquals(aboard ? 1 : 2, force - scn.GetLSForcePileCount()); //test2
        }
    }

    @Test
    public void CaptainVerrackDoesNotDiscountStarshipWeaponsElsewhere() {
        var scn = GetScenario();
        var verrack = scn.GetLSCard("verrack");
        var liberty = scn.GetLSCard("liberty");
        var battery = scn.GetLSCard("battery");
        Setup(scn, false);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("homeone"));
        scn.BoardAsPassenger(scn.GetLSCard("homeone"), verrack);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(battery);
        scn.LSChooseCard(liberty);
        scn.PassAllResponses();
        assertEquals(4, force - scn.GetLSForcePileCount());
    }

    /** Liberty fires the battery at the target with the two destinies; is the target hit? */
    private boolean Hits(VirtualTableScenario scn, String target, int first, int second, boolean verrackAboard) {
        var battery = scn.GetLSCard("battery");
        var liberty = scn.GetLSCard("liberty");
        var system = scn.GetLSStartingLocation();
        var enemy = scn.GetDSCard(target);
        Setup(scn, verrackAboard);
        scn.AttachCardsTo(liberty, battery);
        scn.MoveCardsToLocation(system, enemy);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(first);
        scn.PrepareLSDestiny(second);
        scn.LSUseCardAction(battery);
        scn.LSChooseCard(enemy);
        scn.PassAllResponses();
        return enemy.isHit();
    }

    @Test
    public void CaptainVerrackAddsTwoToEachWeaponDestinyDrawAgainstCapitalStarship() {
        var scn = GetScenario();
        //test1: 1 + 2 - 1 = 2; with 2 added to each draw 6, not more than the Star Destroyer's armor 6
        //test2: 2 + 2 - 1 = 3; with 2 added to each draw 7
        //test3: the same draws miss without him
        assertFalse(Hits(scn, "destroyer", 1, 2, true)); //test1
        assertTrue(Hits(GetScenario(), "destroyer", 2, 2, true)); //test2
        assertFalse(Hits(GetScenario(), "destroyer", 2, 2, false)); //test3
    }

    @Test
    public void CaptainVerrackAddsOneToEachWeaponDestinyDrawAgainstOtherStarship() {
        var scn = GetScenario();
        //test1: 4 + 4 - 6 = 2; with 1 added to each draw 4, more than the TIE's defense value 3
        //test2: 3 + 4 - 6 = 1; with 1 added to each draw 3, which misses
        assertTrue(Hits(scn, "tie", 4, 4, true)); //test1
        assertFalse(Hits(GetScenario(), "tie", 3, 4, true)); //test2
    }
}
