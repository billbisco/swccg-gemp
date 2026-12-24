package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Bron Burs */
public class Card_7_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bronBurs", "7_8");
                    put("r2", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("trooper", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                    put("radio", "1_24"); // R2-X2 (Artoo-Extoo)
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("storm2", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                    put("klaatu", "6_112"); // Klaatu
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
    public void BronBursStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bronBurs").getBlueprint();
        
        assertEquals("Bron Burs", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int GetBattleDestinies(boolean alone) {
        var scn = GetScenario();
        var bronBurs = scn.GetLSCard("bronBurs");
        var r2 = scn.GetLSCard("r2");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, bronBurs, storm);
        if (!alone) {
            scn.MoveCardsToLocation(dstart, r2);
        }
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void BronBursDrawsOneBattleDestinyWhenAloneAtASiteIfNotAbleToOtherwise() {
        var scn = GetScenario();
        //test1: alone
        //test2: not with a droid (ability 3 alone may not draw)
        assertEquals(1, GetBattleDestinies(true)); //test1
        assertEquals(0, GetBattleDestinies(false)); //test2
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void BronBursIsImmuneToAttritionLessThanNumberOfImperialsPresent() {
        var scn = GetScenario();
        //test1: two stormtroopers, an alien does not count
        //test2: a third Imperial
        var bronBurs = scn.GetLSCard("bronBurs");
        var storm = scn.GetDSCard("storm");
        var storm2 = scn.GetDSCard("storm2");
        var klaatu = scn.GetDSCard("klaatu");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, bronBurs, storm, klaatu);
        assertEquals(1, GetImmunity(scn, bronBurs), scn.epsilon);
        scn.MoveCardsToLocation(dstart, storm2);
        assertEquals(2, GetImmunity(scn, bronBurs), scn.epsilon); //test1
        scn.MoveCardsToLocation(lstart, storm2);
        assertEquals(1, GetImmunity(scn, bronBurs), scn.epsilon);
    }

    /** The shooter fires a blaster at Vader (defense value 6) with a destiny of 6; returns whether Vader is hit. */
    private boolean HitsVader(String shooter) {
        var scn = GetScenario();
        var bronBurs = scn.GetLSCard("bronBurs");
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var vader = scn.GetDSCard("vader");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, bronBurs, trooper, vader);
        scn.AttachCardsTo(scn.GetLSCard(shooter), blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        while (!(scn.AwaitingLSWeaponsSegmentActions())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(blaster);
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        return vader.isHit();
    }

    @Test
    public void BronBursAddsOneToEachOfHisWeaponDestinyDraws() {
        var scn = GetScenario();
        assertTrue(HitsVader("bronBurs"));
        assertFalse(HitsVader("trooper"));
    }
}
