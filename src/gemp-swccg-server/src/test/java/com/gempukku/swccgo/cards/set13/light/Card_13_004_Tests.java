package com.gempukku.swccgo.cards.set13.light;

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

public class Card_13_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "13_4");
                }},
                new HashMap<>() {{
                    put("imperial", "1_194");
                    put("lost", "1_194");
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
    public void AimHighStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shield").getBlueprint();

        assertEquals("Aim High", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side pays 3 Force at Tatooine: Marketplace to retrieve 1 Force. */
    private VirtualTableScenario GetRetrieval(int extraForce) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("shield"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("imperial"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3 + extraForce);
        scn.DrainDSForcePileTo(3 + extraForce);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Retrieve 1 Force");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void AimHighLetsOpponentUseForceToRetrieve() {
        var scn = GetRetrieval(1);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void AimHighCancelsRetrievalIfOpponentDeclinesToUseForce() {
        var scn = GetRetrieval(1);
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("lost"));
    }

    @Test
    public void AimHighCancelsRetrievalIfOpponentCannotUseEnoughForce() {
        var scn = GetRetrieval(0);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("lost"));
    }
}
