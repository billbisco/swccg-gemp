package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** TD-110 */
public class Card_223_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "223_23"); // TD-110
                    put("detachment", "1_229"); // Send A Detachment Down
                    put("support", "3_136"); // Tactical Support
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TD110StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("TD-110", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.SANDTROOPER);
        }});
    }

    private int GetDestinyOfTD110(boolean detachment) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (detachment) scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("detachment"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("card"));
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void TD110IsDestinyPlusTwoWhenDrawnWithSendADetachmentDownOnTable() {
        assertEquals(2 + 1, GetDestinyOfTD110(false));
        assertEquals(2 + 2 + 1, GetDestinyOfTD110(true));
    }

    private VirtualTableScenario GetAttrition(boolean tatooine) {
        var scn = GetScenario();
        scn.StartGame();
        var site = tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("support"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        scn.LSPass();
        return scn;
    }

    @Test
    public void TD110PlacesTacticalSupportOutOfPlayToAddTwoToAttritionAtTatooineSite() {
        var scn = GetAttrition(true);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Add 2");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("support"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("support"));
        assertEquals(4 + 2, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void TD110MayNotAddToAttritionAwayFromTatooine() {
        var scn = GetAttrition(false);
        scn.DSExpectDecision("INITIAL_ATTRITION_CALCULATED");
        assertFalse(scn.DSAnyActionsAvailable());
    }
}
