package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Stun Blaster */
public class Card_112_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("stunBlaster", "112_8");
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("compactor", "1_125"); // Trash Compactor
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("dianoga", "2_110"); // Dianoga
                    put("sarlacc", "107_5"); // Sarlacc
                    put("pit", "6_170"); // Great Pit Of Carkoon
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
    public void StunBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("stunBlaster").getBlueprint();
        
        assertEquals("Stun Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    /** Luke fires at the target with the given destiny. */
    private void Fires(VirtualTableScenario scn, PhysicalCardImpl target, PhysicalCardImpl site, int destiny) {
        var stunBlaster = scn.GetLSCard("stunBlaster");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(site, luke, target);
        scn.AttachCardsTo(luke, stunBlaster);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        if (target == vader) {
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
        }
        else {
            scn.LSUseCardAction(site, "Initiate attack");
            scn.PassAllResponses();
        }
        while (!(scn.LSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(stunBlaster);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void StunBlasterReturnsCharacterAndCardsDeployedOnItToHandIfDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 6 + 1 > 6
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, vader);
        scn.AttachCardsTo(vader, saber);
        Fires(scn, vader, dstart, 6);
        assertInHand(vader, saber); //test1
    }

    @Test
    public void StunBlasterDoesNothingToCharacterIfDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, vader);
        scn.AttachCardsTo(vader, saber);
        Fires(scn, vader, dstart, 5);
        assertAtLocation(dstart, vader);
        assertTrue(scn.IsAttachedTo(vader, saber));
    }

    @Test
    public void StunBlasterCreatureIsLostIfDestinyPlusThreeExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 3 + 3 > 5
        var compactor = scn.GetLSCard("compactor");
        var dianoga = scn.GetDSCard("dianoga");
        scn.StartGame();
        scn.MoveLocationToTable(compactor);
        Fires(scn, dianoga, compactor, 3);
        assertInZone(Zone.LOST_PILE, dianoga); //test1
    }

    @Test
    public void StunBlasterCreatureIsNotLostIfDestinyPlusThreeEqualsDefenseValue() {
        var scn = GetScenario();
        var compactor = scn.GetLSCard("compactor");
        var dianoga = scn.GetDSCard("dianoga");
        scn.StartGame();
        scn.MoveLocationToTable(compactor);
        Fires(scn, dianoga, compactor, 2);
        assertAtLocation(compactor, dianoga);
    }

    @Test
    public void StunBlasterDeploysOnYourWarriorForFree() {
        var scn = GetScenario();
        //test1: no Force needed
        var stunBlaster = scn.GetLSCard("stunBlaster");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(stunBlaster);
        scn.MoveCardsToLocation(lstart, luke, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(stunBlaster);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, stunBlaster)); //test1
    }

    @Test
    public void StunBlasterMayNotTargetTheSarlacc() {
        var scn = GetScenario();
        var stunBlaster = scn.GetLSCard("stunBlaster");
        var luke = scn.GetLSCard("luke");
        var sarlacc = scn.GetDSCard("sarlacc");
        var pit = scn.GetDSCard("pit");
        scn.StartGame();
        scn.MoveLocationToTable(pit);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(pit, luke, sarlacc);
        scn.AttachCardsTo(luke, stunBlaster);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(pit, "Initiate attack");
        scn.PassAllResponses();
        while (!(scn.LSDecisionAvailable("weapons segment action"))) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertFalse(scn.LSCardActionAvailable(stunBlaster));
    }
}
