package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_177_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                    put("squadron", "7_150");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("missiles", "9_177");
                    put("bomber", "4_173");
                    put("defender", "7_308");
                    put("isd", "1_302");
                    put("tie", "1_304");
                    put("transport", "4_170");
                    put("freighter", "4_168");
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
    public void ConcussionMissilesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("missiles").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MISSILE);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void ConcussionMissilesDeploysForOneForceOnYourBomberTieDefenderFreighterOrTransportOnly() {
        var scn = GetScenario();
        //test1: not on a TIE Fighter or a Star Destroyer
        //test2: uses 1 Force
        var yavin = scn.GetLSCard("yavin");
        var missiles = scn.GetDSCard("missiles");
        var bomber = scn.GetDSCard("bomber");
        var defender = scn.GetDSCard("defender");
        var isd = scn.GetDSCard("isd");
        var tie = scn.GetDSCard("tie");
        var transport = scn.GetDSCard("transport");
        var freighter = scn.GetDSCard("freighter");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, bomber, defender, freighter, transport, tie, isd);
        scn.MoveCardsToDSHand(missiles);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(missiles);
        assertTrue(scn.DSHasCardChoicesAvailable(bomber, defender, freighter, transport));
        assertTrue(scn.DSHasCardChoicesNotAvailable(tie, isd)); //test1
        scn.DSChooseCard(bomber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bomber, missiles));
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
    }

    /** The TIE Bomber fires the missiles at the target in a battle Dark Side starts, for free, drawing this destiny. */
    private void BomberFires(VirtualTableScenario scn, PhysicalCardImpl target, int destiny) {
        var yavin = scn.GetLSCard("yavin");
        var missiles = scn.GetDSCard("missiles");
        var bomber = scn.GetDSCard("bomber");
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, bomber, target);
        scn.AttachCardsTo(bomber, missiles);
        scn.DSStartBattleAndSkipToWeaponsSegment(yavin);
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(missiles);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ConcussionMissilesHitStarfighterWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 4 + 1 against maneuver 4
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        BomberFires(scn, xwing, 4);
        assertTrue(xwing.isHit()); //test1
    }

    @Test
    public void ConcussionMissilesMissStarfighterWhenDestinyPlusOneEqualsDefenseValue() {
        var scn = GetScenario();
        //test1: 3 + 1 against maneuver 4
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        BomberFires(scn, xwing, 3);
        assertFalse(xwing.isHit()); //test1
    }

    @Test
    public void ConcussionMissilesAddNothingWhenTargetingCapitalStarship() {
        var scn = GetScenario();
        //test1: 4 against armor 4
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        BomberFires(scn, corvette, 4);
        assertFalse(corvette.isHit()); //test1
    }

    @Test
    public void ConcussionMissilesHitCapitalStarshipWhenDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        BomberFires(scn, corvette, 5);
        assertTrue(corvette.isHit());
    }

    @Test
    public void ConcussionMissilesHitSquadronWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        var squadron = scn.GetLSCard("squadron");

        scn.StartGame();
        BomberFires(scn, squadron, 4);
        assertTrue(squadron.isHit());
    }
}
