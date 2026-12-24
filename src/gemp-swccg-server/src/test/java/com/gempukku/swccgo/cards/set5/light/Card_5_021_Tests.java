package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Crack Shot */
public class Card_5_021_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("crackShot", "5_21");
                    put("rifle", "1_152"); // Blaster
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("storm2", "1_194"); // Stormtrooper
                    put("guard", "6_105"); // Gamorrean Guard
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
    public void CrackShotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("crackShot").getBlueprint();
        
        assertEquals("Crack Shot", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CrackShotUsesThreeForceToDeploy() {
        var scn = GetScenario();
        var crackShot = scn.GetLSCard("crackShot");
        scn.StartGame();
        scn.MoveCardsToLSHand(crackShot);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(crackShot);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, crackShot);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    /** The stormtrooper is hit; Dark Side has attrition to pay. Returns the attrition left after forfeiting the hit stormtrooper. */
    private int GetAttritionAfterForfeitingHitTrooper(boolean withCrackShot) {
        var scn = GetScenario();
        var crackShot = scn.GetLSCard("crackShot");
        var rifle = scn.GetLSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var storm = scn.GetDSCard("storm");
        var storm2 = scn.GetDSCard("storm2");
        var guard = scn.GetDSCard("guard");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        if (withCrackShot) {
            scn.MoveCardsToLSSideOfTable(crackShot);
        }
        scn.MoveCardsToLocation(dstart, storm, storm2, guard, luke, trooper);
        scn.AttachCardsTo(luke, rifle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dstart);
        while (!(scn.LSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(rifle);
        scn.LSChooseCard(storm);
        scn.PassAllResponses();
        assertTrue(storm.isHit());
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(2);
        scn.SkipToDamageSegment(true);
        while (!(scn.AwaitingDSAttritionPayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(0, scn.GetUnpaidDSBattleDamage());
        assertEquals(2, scn.GetUnpaidDSAttrition());
        scn.DSChooseCard(storm);
        while (!(storm.getZone() != Zone.AT_LOCATION)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void CrackShotHitCardMayNotSatisfyAttrition() {
        var scn = GetScenario();
        assertEquals(2, GetAttritionAfterForfeitingHitTrooper(true));
        assertEquals(0, GetAttritionAfterForfeitingHitTrooper(false));
    }
}
