package com.gempukku.swccgo.cards.set11.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("anakin", "11_47");
                }},
                new HashMap<>() {{
                    put("card", "11_81");
                    put("bolt", "11_96");
                    put("arena", "11_94");
                    put("boonta", "11_79");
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
    public void HitRacerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Hit Racer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dud Bolt's Podracer has a race total of 6; Anakin's Podracer has the given one. */
    private VirtualTableScenario Race(int lsTotal) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("arena"));
        scn.MoveCardsToLocation(scn.GetDSCard("arena"), scn.GetDSCard("bolt"), scn.GetDSCard("boonta"), scn.GetLSCard("anakin"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("boonta"));
        scn.PassAllResponses();
        scn.StackCardsOn(scn.GetDSCard("bolt"), scn.GetDSDestiny(5));
        scn.GetDSDestiny(5).setRaceDestinyForPlayer(scn.DS);
        scn.StackCardsOn(scn.GetLSCard("anakin"), scn.GetLSDestiny(lsTotal));
        scn.GetLSDestiny(lsTotal).setRaceDestinyForPlayer(scn.LS);
        scn.LSPass();
        scn.DrainDSForcePileTo(0);
        scn.DSActivateForceCheat(2);
        assertEquals(6, scn.game().getModifiersQuerying().getPodracerRaceTotal(scn.gameState(), scn.GetDSCard("bolt")), scn.epsilon);
        assertEquals(lsTotal, scn.game().getModifiersQuerying().getPodracerRaceTotal(scn.gameState(), scn.GetLSCard("anakin")), scn.epsilon);
        return scn;
    }

    private VirtualTableScenario Play(int destiny) {
        var scn = Race(2);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("anakin")))
            scn.DSChooseCard(scn.GetLSCard("anakin"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void HitRacerDamagesPodracerAndStopsRaceDestinyWhenDestinyIsGreater() {
        var scn = Play(4);
        assertTrue(scn.GetLSCard("anakin").isDamaged());
        assertTrue(scn.game().getModifiersQuerying().mayNotDrawRaceDestiny(scn.gameState(), scn.LS));
        assertFalse(scn.game().getModifiersQuerying().mayNotDrawRaceDestiny(scn.gameState(), scn.DS));
    }

    @Test
    public void HitRacerDoesNothingWhenDestinyEqualsPodracersDestiny() {
        var scn = Play(3);
        assertFalse(scn.GetLSCard("anakin").isDamaged());
        assertFalse(scn.game().getModifiersQuerying().mayNotDrawRaceDestiny(scn.gameState(), scn.LS));
    }

    @Test
    public void HitRacerRequiresRaceTotalWithinFour() {
        var scn = Race(1);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn = Race(2);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
