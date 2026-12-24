package com.gempukku.swccgo.cards.set1.dark;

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

public class Card_1_251_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("reinforcements", "1_251");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("tie", "1_304");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                }},
                40, 40,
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
    public void ImperialReinforcementsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("reinforcements").getBlueprint();

        assertEquals("Imperial Reinforcements", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
    }

    @Test
    public void ImperialReinforcementsRetrievesStormtroopersAndTiesEqualToDestinyForOneForce() {
        var scn = GetScenario();
        var reinforcements = scn.GetDSCard("reinforcements");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var tie = scn.GetDSCard("tie");
        var vader = scn.GetDSCard("vader");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han, luke);
        scn.MoveCardsToTopOfOwnLostPile(trooper, trooper2, tie, vader);
        scn.MoveCardsToDSHand(reinforcements);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(2);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(reinforcements, "Draw destiny to retrieve cards");
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount()); //not Vader
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, trooper, tie);
        assertInZone(Zone.LOST_PILE, trooper2, vader, reinforcements);
    }

    @Test
    public void ImperialReinforcementsCannotBePlayedWithEqualNumbers() {
        var scn = GetScenario();
        var reinforcements = scn.GetDSCard("reinforcements");
        var tarkin = scn.GetDSCard("tarkin");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tarkin);
        scn.MoveCardsToDSHand(reinforcements);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(reinforcements));
    }
}
