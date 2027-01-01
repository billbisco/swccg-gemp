package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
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

public class Card_9_168_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("scimitar", "9_168");
                    put("scimitar2", "9_168");
                    put("bomber", "4_173");
                    put("fighter", "1_303");
                    put("missiles", "9_177");
                    put("run", "4_117");
                    put("tatooine", "1_289");
                }},
                20,
                20,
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
    public void ScimitarSquadronTIEStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scimitar").getBlueprint();

        assertEquals("Scimitar Squadron TIE", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCIMITAR_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_SA);
        }});
    }

    @Test
    public void ScimitarSquadronTIEPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var scimitar = scn.GetDSCard("scimitar");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scimitar);
        assertEquals(2, scn.GetDSAbilityAtLocation(tatooine));
    }

    @Test
    public void ScimitarSquadronTIEAddsThreeToPowerDuringBombingRunBattle() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var scimitar = scn.GetDSCard("scimitar");
        var run = scn.GetDSCard("run");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        //test1: before the battle; test2: during it
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(dsSite, run);
        scn.MoveCardsToLocation(tatooine, scimitar);
        scn.MoveCardsToLocation(dsSite, han);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(scimitar, "Start Bombing Run");
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, scimitar);
        assertEquals(1, scn.GetPower(scimitar)); //test1
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassAllResponses();
        assertEquals(4, scn.GetPower(scimitar)); //test2
    }

    private boolean MissilesHitXwing(String shooter, int otherScimitars, int destiny) {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        var missiles = scn.GetDSCard("missiles");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard(shooter), xwing);
        if (otherScimitars > 0) {
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("scimitar"));
        }
        if (otherScimitars > 1) {
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("scimitar2"));
        }
        scn.AttachCardsTo(scn.GetDSCard(shooter), missiles);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(missiles);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        return xwing.isHit();
    }

    @Test
    public void ScimitarSquadronTIEAddsOneCumulativelyToTotalWeaponDestinyOfOtherTiesFiringConcussionMissiles() {
        //test1: destiny 3 + 1 does not exceed 4 alone; test2: one Scimitar adds 1
        //test3: destiny 2 + 1 + 1 does not exceed 4; test4: two Scimitars add 2
        //test5: does not add to its own missiles
        assertFalse(MissilesHitXwing("bomber", 0, 3)); //test1
        assertTrue(MissilesHitXwing("bomber", 1, 3)); //test2
        assertFalse(MissilesHitXwing("bomber", 1, 2)); //test3
        assertTrue(MissilesHitXwing("bomber", 2, 2)); //test4
        assertFalse(MissilesHitXwing("scimitar", 0, 3)); //test5
    }
}
