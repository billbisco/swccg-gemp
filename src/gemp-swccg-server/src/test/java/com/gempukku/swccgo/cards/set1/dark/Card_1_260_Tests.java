package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_260_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("triumph", "1_260");
                    put("tarkin", "1_179");
                    put("labria", "6_103");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("dantooine", "1_282");
                    put("tie", "1_300");
                }},
                40, 40,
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
    public void MomentOfTriumphStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("triumph").getBlueprint();

        assertEquals("Moment Of Triumph", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    private void battle(VirtualTableScenario scn, boolean opponentInitiates, PhysicalCardImpl... yours) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("triumph"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(site, yours);
        if (opponentInitiates) scn.SkipToPhase(Phase.BATTLE); else scn.SkipToDSTurn(Phase.BATTLE);
        if (opponentInitiates) scn.LSStartBattleAndSkipToWeaponsSegment(site); else scn.DSStartBattleAndSkipToWeaponsSegment(site);
        if (opponentInitiates) scn.LSPass();
    }


    @Test
    public void MomentOfTriumphAddsTwoBattleDestinyForTarkinDefendingAlone() {
        var scn = GetScenario();
        var triumph = scn.GetDSCard("triumph");
        var tarkin = scn.GetDSCard("tarkin");
        battle(scn, true, tarkin);
        int destinies = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(triumph, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 2, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, triumph);
    }

    @Test
    public void MomentOfTriumphAddsOneBattleDestinyForYourAlienDefendingAlone() {
        var scn = GetScenario();
        var triumph = scn.GetDSCard("triumph");
        var labria = scn.GetDSCard("labria");
        battle(scn, true, labria);
        int destinies = scn.GetDSBattleDestinyCount();
        assertFalse(scn.DSCardPlayAvailable(triumph, "Add two battle destiny"));
        scn.DSPlayCard(triumph, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void MomentOfTriumphCannotBePlayedForSomeoneElse() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        battle(scn, true, vader);
        assertFalse(scn.DSAnyActionsAvailable());
    }

    @Test
    public void MomentOfTriumphCannotBePlayedWhenTarkinIsNotAlone() {
        var scn = GetScenario();
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");
        battle(scn, true, tarkin, trooper);
        assertFalse(scn.DSAnyActionsAvailable());
    }

    @Test
    public void MomentOfTriumphCannotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var triumph = scn.GetDSCard("triumph");
        var tarkin = scn.GetDSCard("tarkin");
        battle(scn, false, tarkin);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(triumph));
    }

    @Test
    public void MomentOfTriumphMayBePlayedAtASystemToo() {
        var scn = GetScenario();
        var triumph = scn.GetDSCard("triumph");
        var labria = scn.GetDSCard("labria");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("dantooine");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToDSHand(triumph);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing);
        scn.MoveCardsToLocation(dantooine, tie);
        scn.BoardAsPilot(tie, labria);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dantooine);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(triumph, "Add one battle destiny"));
    }
}
