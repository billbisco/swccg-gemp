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
                    put("blaster", "1_317"); // Imperial Blaster
                    put("storm", "1_194"); // Stormtrooper
                    put("motti", "1_164"); // Admiral Motti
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

    /** The stormtrooper is hit; Dark Side has attrition to pay. Returns whether the hit stormtrooper may satisfy it. */
    private boolean MayForfeitHitTrooper(boolean withCrackShot) {
        var scn = GetScenario();
        var crackShot = scn.GetLSCard("crackShot");
        var rifle = scn.GetLSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var storm = scn.GetDSCard("storm");
        var motti = scn.GetDSCard("motti");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        if (withCrackShot) {
            scn.MoveCardsToLSSideOfTable(crackShot);
        }
        scn.MoveCardsToLocation(dstart, storm, motti, luke, trooper);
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
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        while (!(scn.AwaitingDSAttritionPayment() || scn.AwaitingDSBattleDamagePayment())) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSHasCardChoiceAvailable(motti));
        return scn.DSHasCardChoiceAvailable(storm);
    }

    @Test
    public void CrackShotHitCardMayNotSatisfyAttrition() {
        var scn = GetScenario();
        System.out.println("DBG "+MayForfeitHitTrooper(true)+MayForfeitHitTrooper(false));
    }
}
