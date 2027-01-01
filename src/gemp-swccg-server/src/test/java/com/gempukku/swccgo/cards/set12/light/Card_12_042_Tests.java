package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_12_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_42");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("junkyard", "12_178");
                    put("tk", "1_194");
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
    public void CreditsWillDoFineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Credits Will Do Fine", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CreditsWillDoFineDeploysForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("card").getZone().isInPlay());
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void CreditsWillDoFineMakesOpponentLoseAndStackOneForceWhenYouInitiateForceDrainAtJunkyard() {
        for (boolean junkyard : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("junkyard"));
            var site = junkyard ? scn.GetDSCard("junkyard") : scn.GetDSStartingLocation();
            scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(site);
            scn.PassAllResponses();
            if (junkyard)
                scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(junkyard ? 1 : 0, scn.GetStackedCards(scn.GetLSCard("card")).size());
        }
    }

    @Test
    public void CreditsWillDoFineMakesOpponentLoseAndStackOneForceWhenYouWinBattleAtJunkyard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("junkyard"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("junkyard"), scn.GetLSCard("luke"), scn.GetDSCard("tk"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("junkyard"));
        scn.PrepareLSDestiny(0);
        scn.SkipToEndOfPowerSegment(true);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        var stacked = scn.GetStackedCards(scn.GetLSCard("card"));
        assertEquals(1, stacked.size());
        assertEquals(Zone.STACKED_FACE_DOWN, stacked.get(0).getZone());
    }
}
