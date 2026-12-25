package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Max Rebo */
public class Card_6_028_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_28"); // Max Rebo
                    put("doikk", "2_7"); // Doikk Na'ts
                    put("shuffle", "1_115"); // The Bith Shuffle
                    put("plaza", "5_84"); // Cloud City: Upper Plaza Corridor
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("chamber", "6_81"); // Jabba's Palace: Audience Chamber
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MaxReboStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Max Rebo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
            add(Keyword.GAMBLER);
        }});
        assertEquals(Species.ORTOLAN, card.getSpecies());
    }

    @Test
    public void MaxReboPowerPlusTwoOnHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetLSCard("card")));
    }

    /** Vader drains at Upper Plaza Corridor, next to Max Rebo's site; Light Side holds The Bith Shuffle. */
    private VirtualTableScenario IsShufflePlayable(boolean otherMusicianWithMax) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(otherMusicianWithMax ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard("doikk"));
        scn.MoveCardsToLSHand(scn.GetLSCard("shuffle"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("plaza"));
        return scn;
    }

    private boolean IsCancelOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("shuffle"), "Cancel Force drain")) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void MaxReboLetsBithShuffleCancelForceDrainAtAdjacentSiteWhenWithAnotherMusician() {
        var scn = IsShufflePlayable(true);
        int lost = scn.GetLSLostPileCount();
        assertTrue(IsCancelOffered(scn));
        scn.LSPlayCard(scn.GetLSCard("shuffle"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost, scn.GetLSLostPileCount());
    }
    @Test
    public void MaxReboDoesNotLetBithShuffleCancelForceDrainWithoutAnotherMusicianAtSameSite() {
        assertFalse(IsCancelOffered(IsShufflePlayable(false)));
    }
    @Test
    public void MaxReboReducesDeployCostAndAddsForfeitForYourOtherMusiciansWhileAtAudienceChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("doikk"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("doikk"), scn.GetLSStartingLocation());
        assertEquals(force - (2 - 1), scn.GetLSForcePileCount());
        assertEquals(3 + 3, scn.GetForfeit(scn.GetLSCard("doikk")));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("doikk")));
    }
}
