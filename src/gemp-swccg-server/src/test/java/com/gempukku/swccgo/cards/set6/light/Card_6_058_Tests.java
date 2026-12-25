package com.gempukku.swccgo.cards.set6.light;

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

/** Ultimatum */
public class Card_6_058_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_58"); // Ultimatum
                    put("core", "13_32"); // Naboo: Theed Palace Generator Core
                    put("home", "12_76"); // Coruscant: Jedi Council Chamber
                    put("tatooine", "1_127"); // Tatooine
                    put("yavin", "1_135"); // Yavin 4
                    put("kashyyyk", "2_64"); // Kashyyyk
                    put("ship0", "1_146"); // X-wing
                    put("ship1", "1_146"); // X-wing
                    put("ship2", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("drainer", "1_168"); // Darth Vader
                    put("high1", "1_186"); // LIN-V8M (Elleyein-Veeateemm)
                    put("high2", "1_186"); // LIN-V8M (Elleyein-Veeateemm)
                    put("insert", "4_114"); // 3,720 To 1
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void UltimatumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ultimatum", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        var sites = new String[]{"tatooine", "yavin", "kashyyyk"};
        for (int i = 0; i < 3; ++i) scn.MoveLocationToTable(scn.GetLSCard(sites[i]));
        for (int i = 0; i < battlegrounds; ++i) scn.MoveCardsToLocation(scn.GetLSCard(sites[i]), scn.GetLSCard("ship" + i));
        var target = drainAtBattleground ? scn.GetLSCard("core") : scn.GetLSCard("home");
        scn.MoveLocationToTable(target);
        scn.MoveCardsToLocation(target, scn.GetDSCard("drainer"));
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(target);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void UltimatumLosesNoMoreThanTwoForceFromForceDrainWhileYouOccupyThreeBattlegrounds() {
        assertEquals(2, GetForceLostToDrain(3, true));
        assertEquals(3, GetForceLostToDrain(2, true));
    }

    @Test
    public void UltimatumLosesNoMoreThanTwoForceFromForceDrainWhileOpponentOccupiesNoBattlegrounds() {
        assertEquals(2, GetForceLostToDrain(0, false));
    }

    private int GetForceLostToInsertCard(int battlegrounds) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        var sites = new String[]{"tatooine", "yavin", "kashyyyk"};
        for (int i = 0; i < 3; ++i) scn.MoveLocationToTable(scn.GetLSCard(sites[i]));
        for (int i = 0; i < battlegrounds; ++i) scn.MoveCardsToLocation(scn.GetLSCard(sites[i]), scn.GetLSCard("ship" + i));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("high1"), scn.GetDSCard("high2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetDSCard("insert"));
        scn.GetDSCard("insert").setInserted(true);
        int lost = scn.GetLSLostPileCount();
        for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment(); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPayRemainingForceLossFromReserveDeck();
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void UltimatumLosesNoMoreThanTwoForceFromInsertCard() {
        assertEquals(2, GetForceLostToInsertCard(3));
        assertEquals(6, GetForceLostToInsertCard(2));
    }

    @Test
    public void UltimatumDeploysForFreeAndIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(force, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }
}
