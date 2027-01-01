package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** How Did We Get Into This Mess? */
public class Card_1_087_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_87"); // How Did We Get Into This Mess?
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                    put("bantha", "1_32"); // WED-9-M1 'Bantha' Droid
                    put("dune", "1_130"); // Tatooine: Dune Sea
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HowDidWeGetIntoThisMessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("How Did We Get Into This Mess?", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side plays the Interrupt from a hand with three other cards. */
    private void PlayWithThreeCardsInHand(VirtualTableScenario scn, PhysicalCardImpl droid) {
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSFiller(1));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("luke")));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSFiller(1)));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSFiller(2)));
    }

    @Test
    public void HowDidWeGetIntoThisMessReplacesHandWithSameNumberOfCardsWhenDroidIsAtScompLink() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bantha"));
        PlayWithThreeCardsInHand(scn, scn.GetLSCard("bantha"));
        assertEquals(3, scn.GetLSHandCount());
    }

    @Test
    public void HowDidWeGetIntoThisMessDrawsOneExtraCardWhenDroidIsC3POAtDuneSea() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveCardsToLocation(scn.GetLSCard("dune"), scn.GetLSCard("threepio"));
        PlayWithThreeCardsInHand(scn, scn.GetLSCard("threepio"));
        assertEquals(3 + 1, scn.GetLSHandCount());
    }

    @Test
    public void HowDidWeGetIntoThisMessMayNotBePlayedWithDroidAtSiteWithoutScompLink() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("threepio"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
