package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tatooine: Bluffs */
public class Card_2_150_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "2_150"); // Tatooine: Bluffs
                    put("trooper", "1_194"); // Stormtrooper
                    put("alter", "1_234"); // Alter
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BluffsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tatooine: Bluffs", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.A_NEW_HOPE);
        }});
        assertEquals(List.of(0, 0), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetBluff(String bluff) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard(bluff));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "bluff card");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard(bluff)));
        return scn;
    }

    @Test
    public void BluffsPlacesOneBluffCardEachTurn() {
        var scn = GetBluff("trooper");
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.LSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "bluff card"));
    }

    @Test
    public void BluffsBluffCardAddsOneToForceDrainHere() {
        var scn = GetBluff("alter");
        scn.LSPass();
        scn.DSForceDrainAt(scn.GetDSCard("card"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void BluffsFlippedCharacterMayDeployHereForFree() {
        var scn = GetBluff("trooper");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("card"), "Flip");
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void BluffsFlippedCardThatCannotDeployIsLostWithTwoForce() {
        var scn = GetBluff("alter");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(scn.GetDSCard("card"), "Flip");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 3, scn.GetDSLostPileCount());
    }
}
