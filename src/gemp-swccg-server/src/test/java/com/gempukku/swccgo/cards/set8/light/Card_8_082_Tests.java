package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ewok Glider */
public class Card_8_082_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_82"); // Ewok Glider
                    put("ewok", "8_12"); // Ewok Spearman
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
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
    public void EwokGliderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ewok Glider", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.EWOK_VEHICLE);
        }});
    }

    @Test
    public void EwokGliderCarriesOnlyEwokDriver() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card);
        scn.MoveCardsToLSHand(rebel);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        assertTrue(scn.LSHasCardChoiceNotAvailable(card));
        assertEquals(1, card.getBlueprint().getPilotCapacity());
        assertEquals(0, card.getBlueprint().getPassengerCapacity());
    }

    @Test
    public void EwokGliderHitsCharacterWhenDestinyMinusOneExceedsDefenseValueOncePerTurn() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var trooper = scn.GetDSCard("trooper");

        DropRocks(scn, 3);
        assertTrue(trooper.isHit());
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(card, "Drop rocks"));
    }

    @Test
    public void EwokGliderMissesWhenDestinyMinusOneOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");

        DropRocks(scn, 2);
        assertFalse(trooper.isHit());
    }

    private void DropRocks(VirtualTableScenario scn, int destiny) {
        var card = scn.GetLSCard("card");
        var ewok = scn.GetLSCard("ewok");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, card, luke, trooper, vader);
        scn.BoardAsPilot(card, ewok);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(card, "Drop rocks");
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, vader));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
    }
}
