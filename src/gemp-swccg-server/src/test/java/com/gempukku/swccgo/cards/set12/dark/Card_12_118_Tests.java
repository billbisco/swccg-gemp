package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_12_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("camp", "1_131");
                }},
                new HashMap<>() {{
                    put("droid", "12_118");
                    put("droid2", "12_118");
                    put("stormtrooper", "1_194");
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
    public void SecurityBattleDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("droid").getBlueprint();

        assertEquals("Security Battle Droid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.DROID);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SECURITY_BATTLE_DROID);
        }});
    }

    @Test
    public void SecurityBattleDroidAddsOneToLandspeedMoveCostOfOpponentsCharactersFromSameSite() {
        var scn = GetScenario();
        var droid = scn.GetDSCard("droid");
        var trooper = scn.GetLSCard("trooper");
        var camp = scn.GetLSCard("camp");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, droid, trooper);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(trooper, camp);
        scn.PassAllResponses();
        assertAtLocation(camp, trooper);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void SecurityBattleDroidDoesNotAffectOwnersCharacters() {
        var scn = GetScenario();
        var droid = scn.GetDSCard("droid");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var camp = scn.GetLSCard("camp");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, droid, stormtrooper);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(stormtrooper, camp);
        scn.PassAllResponses();
        assertAtLocation(camp, stormtrooper);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    private int BattleDestinyBeside(String companion) {
        var scn = GetScenario();
        var droid = scn.GetDSCard("droid");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, droid, scn.GetDSCard(companion));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void SecurityBattleDroidDrawsOneBattleDestinyWithAnotherBattleDroid() {
        assertEquals(1, BattleDestinyBeside("droid2"));
        assertEquals(0, BattleDestinyBeside("stormtrooper"));
    }
}
