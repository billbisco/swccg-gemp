package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Resistance */
public class Card_6_147_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("drainer", "1_146"); // X-wing
                    put("high1", "1_12"); // Jawa
                    put("high2", "1_12"); // Jawa
                    put("insert", "4_27"); // Never Tell Me The Odds
                }},
                new HashMap<>() {{
                    put("card", "6_147"); // Resistance
                    put("core", "13_77"); // Naboo: Theed Palace Generator Core
                    put("home", "2_143"); // Death Star
                    put("tatooine", "1_289"); // Tatooine
                    put("yavin", "1_296"); // Yavin 4
                    put("kashyyyk", "1_282"); // Dantooine
                    put("ship0", "1_304"); // TIE Fighter
                    put("ship1", "1_304"); // TIE Fighter
                    put("ship2", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ResistanceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Resistance", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceLostToDrain(int battlegrounds, boolean drainAtBattleground) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        var sites = new String[]{"tatooine", "yavin", "kashyyyk"};
        for (int i = 0; i < 3; ++i) scn.MoveLocationToTable(scn.GetDSCard(sites[i]));
        for (int i = 0; i < battlegrounds; ++i) scn.MoveCardsToLocation(scn.GetDSCard(sites[i]), scn.GetDSCard("ship" + i));
        var target = drainAtBattleground ? scn.GetDSCard("core") : scn.GetDSCard("home");
        scn.MoveLocationToTable(target);
        scn.MoveCardsToLocation(target, scn.GetLSCard("drainer"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(target);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void ResistanceLosesNoMoreThanTwoForceFromForceDrainWhileYouOccupyThreeBattlegrounds() {
        assertEquals(2, GetForceLostToDrain(3, true));
        assertEquals(3, GetForceLostToDrain(2, true));
    }

    @Test
    public void ResistanceLosesNoMoreThanTwoForceFromForceDrainWhileOpponentOccupiesNoBattlegrounds() {
        assertEquals(2, GetForceLostToDrain(0, false));
    }

    private int GetForceLostToInsertCard(int battlegrounds) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        var sites = new String[]{"tatooine", "yavin", "kashyyyk"};
        for (int i = 0; i < 3; ++i) scn.MoveLocationToTable(scn.GetDSCard(sites[i]));
        for (int i = 0; i < battlegrounds; ++i) scn.MoveCardsToLocation(scn.GetDSCard(sites[i]), scn.GetDSCard("ship" + i));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("high1"), scn.GetLSCard("high2"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetLSCard("insert"));
        scn.GetLSCard("insert").setInserted(true);
        int lost = scn.GetDSLostPileCount();
        for (int i = 0; i < 10 && !scn.AwaitingDSForceLossPayment(); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPayRemainingForceLossFromReserveDeck();
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void ResistanceLosesNoMoreThanTwoForceFromInsertCard() {
        assertEquals(2, GetForceLostToInsertCard(3));
        assertEquals(6, GetForceLostToInsertCard(2));
    }

    @Test
    public void ResistanceDeploysForFreeAndIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        assertEquals(force, scn.GetDSForcePileCount());
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }
}
