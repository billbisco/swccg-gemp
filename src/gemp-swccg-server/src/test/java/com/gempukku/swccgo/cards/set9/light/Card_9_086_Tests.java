package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cannon", "9_86");
                    put("awing", "9_62");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("vsd", "2_155");
                    put("squadron", "9_173");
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
    public void AWingCannonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cannon").getBlueprint();

        assertEquals("A-wing Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
            add(Keyword.CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void AWingCannonDeploysOnYourAWing() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");
        var awing = scn.GetLSCard("awing");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetLSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, awing, xwing);
        scn.MoveCardsToLSHand(cannon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(cannon);
        assertTrue(scn.LSHasCardChoiceAvailable(awing));
        assertFalse(scn.LSHasCardChoiceAvailable(xwing));
    }

    /** The A-wing (maneuver 5) fires at the TIE (defense value 3): destiny + 5 > 6 is needed. */
    private void FireAtTIE(VirtualTableScenario scn, int destiny) {
        var cannon = scn.GetLSCard("cannon");
        var awing = scn.GetLSCard("awing");
        var tatooine = scn.GetLSCard("tatooine");
        var tie = scn.GetDSCard("tie");
        var vsd = scn.GetDSCard("vsd");
        var squadron = scn.GetDSCard("squadron");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, awing, tie, vsd, squadron);
        scn.AttachCardsTo(awing, cannon);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(cannon);
        assertTrue(scn.LSHasCardChoicesAvailable(tie, squadron));
        assertTrue(scn.LSHasCardChoiceNotAvailable(vsd));
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void AWingCannonTargetsStarfighterOrSquadronForFreeAndHitsIfDestinyPlusManeuverIsMoreThanTwiceDefenseValue() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        //test1: 2 + 5 > 2 x 3
        FireAtTIE(scn, 2);
        assertTrue(tie.isHit()); //test1
    }

    @Test
    public void AWingCannonMissesIfDestinyPlusManeuverIsEqualToTwiceDefenseValue() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        //test1: 1 + 5 = 2 x 3
        FireAtTIE(scn, 1);
        assertFalse(tie.isHit()); //test1
    }
}
