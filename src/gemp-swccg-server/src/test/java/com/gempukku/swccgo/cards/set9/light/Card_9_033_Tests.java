package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("honor", "9_33");
                    put("luke", "1_19");
                    put("corridor", "3_58");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("cantina", "1_290");
                    put("alter", "1_234");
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
    public void HonorOfTheJediStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("honor").getBlueprint();

        assertEquals("Honor Of The Jedi", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int forceLostToDrainAt(VirtualTableScenario scn, PhysicalCardImpl site, boolean opponentOccupiesThreeBattlegrounds) {
        var honor = scn.GetLSCard("honor");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        if (site.getZone() != Zone.LOCATIONS) {
            scn.MoveLocationToTable(site);
        }
        scn.MoveCardsToLSSideOfTable(honor);
        scn.MoveCardsToLocation(site, vader);
        if (opponentOccupiesThreeBattlegrounds) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
            scn.MoveCardsToLocation(cantina, scn.GetDSCard("stormtrooper"));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        return scn.AwaitingLSForceLossPayment() ? scn.GetForceDrainRemaining() : 0;
    }

    @Test
    public void HonorOfTheJediReducesForceDrainAtNonbattlegroundByTwo() {
        var scn = GetScenario();
        assertEquals(0, forceLostToDrainAt(scn, scn.GetLSCard("corridor"), false));
    }

    @Test
    public void HonorOfTheJediDoesNotReduceForceDrainAtBattleground() {
        var scn = GetScenario();
        assertEquals(2, forceLostToDrainAt(scn, scn.GetDSCard("cantina"), false));
    }

    @Test
    public void HonorOfTheJediDoesNothingWhileOpponentOccupiesThreeBattlegrounds() {
        var scn = GetScenario();
        assertEquals(1, forceLostToDrainAt(scn, scn.GetLSCard("corridor"), true));
    }

    @Test
    public void HonorOfTheJediIsImmuneToAlterOnlyWhileYouOccupyABattleground() {
        var scn = GetScenario();
        var honor = scn.GetLSCard("honor");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(honor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(alter));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
