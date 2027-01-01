package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mando", "216_30");
                    put("trooper", "1_28");
                    put("mosEisley", "1_133");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                    put("imperial", "1_194");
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
    public void HeavyInfantryMandalorianStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mando").getBlueprint();

        assertEquals("Heavy Infantry Mandalorian", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean HitsTarkinWithDestiny(int destiny) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("mando"), scn.GetDSCard("tarkin"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("mando"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn.GetDSCard("tarkin").isHit();
    }

    @Test
    public void HeavyInfantryMandalorianFlamethrowerHitsForFreeWhenDestinyPlusOneExceedsDefenseValue() {
        //Tarkin's defense value is an ability of 3
        assertTrue(HitsTarkinWithDestiny(3));
        assertFalse(HitsTarkinWithDestiny(2));
    }

    @Test
    public void HeavyInfantryMandalorianHasLandspeedThreeAndMovesAsReact() {
        var scn = GetScenario();
        var mando = scn.GetLSCard("mando");
        var mosEisley = scn.GetLSCard("mosEisley");
        var imperial = scn.GetDSCard("imperial");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, mando);
        scn.MoveCardsToLocation(dsSite, imperial);
        assertEquals(3, scn.GetLandspeed(mando));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        scn.LSUseCardAction(mando, "react");
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, mando);
    }
}
