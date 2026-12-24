package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_3_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dack", "3_4");
                    put("rogue1", "3_66");
                    put("rogue3", "3_68");
                    put("laser", "3_74");
                    put("luke", "1_19");
                    put("pilot", "2_23");
                }},
                new HashMap<>() {{
                    put("walker", "3_157");
                    put("ridge", "3_149");
                    put("pilot2", "1_165");
                }},
                40, 40,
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
    public void DackRalterStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dack").getBlueprint();

        assertEquals("Dack Ralter", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.GUNNER);
        }});
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    private boolean hitsWalker(VirtualTableScenario scn, String speeder, String driver, boolean dackAboard, int destiny) {
        var ridge = scn.GetDSCard("ridge");
        var walker = scn.GetDSCard("walker");
        var vehicle = scn.GetLSCard(speeder);
        var laser = scn.GetLSCard("laser");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, walker, vehicle);
        scn.BoardAsPilot(walker, scn.GetDSCard("pilot2"));
        scn.BoardAsPilot(vehicle, scn.GetLSCard(driver));
        if (dackAboard) scn.BoardAsPassenger(vehicle, scn.GetLSCard("dack"));
        scn.AttachCardsTo(vehicle, laser);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(ridge);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(laser, "Fire");
        scn.LSChooseCard(walker);
        scn.PassAllResponses();
        return walker.isHit();
    }


    @Test
    public void WithoutDackRalterADestinyOfFiveMisses() {
        var scn = GetScenario();
        assertFalse(hitsWalker(scn, "rogue3", "pilot", false, 5)); //5 +2 against armor 7
    }

    @Test
    public void DackRalterAsAPassengerAddsOneToWeaponDestinyDraws() {
        var scn = GetScenario();
        assertTrue(hitsWalker(scn, "rogue3", "pilot", true, 5));
    }

    @Test
    public void DackRalterAddsNoMoreThanOneWithoutLukeOrRogue1() {
        var scn = GetScenario();
        assertFalse(hitsWalker(scn, "rogue3", "pilot", true, 4));
    }

    @Test
    public void DackRalterAddsThreeWithLuke() {
        var scn = GetScenario();
        assertTrue(hitsWalker(scn, "rogue3", "luke", true, 3));
    }

    @Test
    public void DackRalterAddsNoMoreThanThreeWithLuke() {
        var scn = GetScenario();
        assertFalse(hitsWalker(scn, "rogue3", "luke", true, 2));
    }

    @Test
    public void DackRalterAddsThreeAboardRogue1() {
        var scn = GetScenario();
        assertTrue(hitsWalker(scn, "rogue1", "pilot", true, 3));
    }
}
