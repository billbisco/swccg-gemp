package com.gempukku.swccgo.cards.set202.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_202_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "3_69");
                    put("speeder2", "3_69");
                    put("cannon", "3_74");
                    put("cannon2", "3_74");
                    put("trooper", "1_28");
                    put("roll", "8_47");
                }},
                new HashMap<>() {{
                    put("scout", "202_15");
                    put("blizzardScout", "3_156");
                    put("mosEisley", "1_295");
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
    public void TempestScout3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scout").getBlueprint();

        assertEquals("Tempest Scout 3", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(1, card.getPilotCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_2);
            add(Icon.VEHICLE);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void TempestScout3ProtectsYourOtherVehiclesHereFromVehicleWeaponsUntilHit() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        var speeder2 = scn.GetLSCard("speeder2");
        var cannon = scn.GetLSCard("cannon");
        var cannon2 = scn.GetLSCard("cannon2");
        var roll = scn.GetLSCard("roll");
        var scout = scn.GetDSCard("scout");
        var blizzardScout = scn.GetDSCard("blizzardScout");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder, speeder2, scout, blizzardScout);
        scn.AttachCardsTo(speeder, cannon);
        scn.AttachCardsTo(speeder2, cannon2);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertFalse(scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), blizzardScout, roll));
        assertTrue(scn.game().getModifiersQuerying().canBeTargetedBy(scn.gameState(), scout, roll));
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(cannon, "Fire");
        assertTrue(scn.LSHasCardChoiceNotAvailable(blizzardScout));
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
        assertTrue(scout.isHit());
        scn.DSPass();
        scn.LSUseCardAction(cannon2, "Fire");
        assertTrue(scn.LSHasCardChoiceAvailable(blizzardScout));
    }

    @Test
    public void TempestScout3MovesAsReact() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var scout = scn.GetDSCard("scout");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(mosEisley, scout);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.DSUseCardAction(scout, "react");
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, scout);
    }
}
