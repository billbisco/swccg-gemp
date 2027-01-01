package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** Sergeant Narthax With E-web Blaster */
public class Card_211_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                    put("speeder", "1_149"); // Lukes X34 Landspeeder
                }},
                new HashMap<>() {{
                    put("card", "211_7"); // Sergeant Narthax With E-web Blaster
                    put("xizor", "10_45"); // Xizor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SergeantNarthaxWithEWebBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Sergeant Narthax With E-web Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SNOWTROOPER);
        }});
    }

    private VirtualTableScenario GetFired(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("xizor"), scn.GetLSCard("speeder"), scn.GetLSCard("jedi"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    private float GetImmunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("jedi"));
    }

    private float GetAttritionAgainstLS(VirtualTableScenario scn) {
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(0);
        scn.SkipToEndOfPowerSegment(true);
        while (!scn.AwaitingLSAttritionPayment())
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void SergeantNarthaxWithEWebBlasterSubtractsThreeFromImmunityToAttritionOfTargetedCharacterUntilEndOfTurn() {
        var scn = GetFired("jedi");
        assertEquals(6 - 3, GetImmunity(scn), scn.epsilon);
        assertEquals(2, GetAttritionAgainstLS(scn), scn.epsilon);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.LSPayAttritionFromCardInPlay(scn.GetLSCard("speeder"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jedi"));
        assertEquals(6 - 3, GetImmunity(scn), scn.epsilon);
        while (scn.GetCurrentPlayer().equals(VirtualTableScenario.DS))
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(6, GetImmunity(scn), scn.epsilon);
    }

    @Test
    public void SergeantNarthaxWithEWebBlasterAddsOneDestinyToAttritionIfTargetingVehicle() {
        var scn = GetFired("speeder");
        assertEquals(6, GetImmunity(scn), scn.epsilon);
        assertEquals(2 + 3, GetAttritionAgainstLS(scn), scn.epsilon);
    }
}
