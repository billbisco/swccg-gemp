package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import java.util.ArrayList;
import java.util.HashMap;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_090_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("cube", "11_90");
                    put("watto", "11_65");
                    put("vader", "1_168");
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
    public void WattosChanceCubeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cube").getBlueprint();
        assertEquals("Watto's Chance Cube", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side's battle at a site, in the weapons segment; Vader draws one battle destiny by himself. */
    private VirtualTableScenario Battle(boolean wattoInBattle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("cube"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(wattoInBattle ? site : scn.GetLSStartingLocation(), scn.GetDSCard("watto"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private void DrawBattleDestinies(VirtualTableScenario scn, int dark) {
        for (int i = 0; i < scn.GetDSBattleDestinyCount(); i++) {
            scn.PrepareDSDestiny(dark);
        }
        scn.PrepareLSDestiny(0);
        scn.SkipToEndOfPowerSegment(true);
    }

    private void PlayCube(VirtualTableScenario scn) {
        scn.DSPlayCard(scn.GetDSCard("cube"), "Draw destiny");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("cube"));
    }

    @Test
    public void WattosChanceCubeEvenDestinyAddsTwoBattleDestiny() {
        var scn = Battle(true);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.PrepareDSDestiny(2);
        PlayCube(scn);
        assertEquals(1 + 2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void WattosChanceCubeOddDestinyMakesTotalBattleDestinyZero() {
        var scn = Battle(true);
        scn.PrepareDSDestiny(3);
        PlayCube(scn);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        DrawBattleDestinies(scn, 4);
        assertEquals(1, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.DS));
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void WattosChanceCubeFailedDestinyMakesTotalBattleDestinyZero() {
        var scn = Battle(true);
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        assertEquals(0, scn.GetDSReserveDeckCount());
        PlayCube(scn);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        DrawBattleDestinies(scn, 4);
        assertEquals(1, scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.DS));
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void WattosChanceCubeNotPlayedLeavesTotalBattleDestiny() {
        var scn = Battle(true);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("cube")));
        DrawBattleDestinies(scn, 4);
        assertEquals(4 + 1, scn.GetDSTotalDestiny()); // Vader adds 1 to each of your battle destiny draws
    }

    @Test
    public void WattosChanceCubeMayNotBePlayedWhenWattoIsNotInBattle() {
        var scn = Battle(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("cube")));
    }
}
