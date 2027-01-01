package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("ric", "12_24");
                    put("panaka", "12_2");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("choke", "223_20");
                    put("hyperdrive", "221_18");
                    put("order", "14_67");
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
    public void PhysicalChokeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("choke").getBlueprint();

        assertEquals("Physical Choke", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_23);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void PhysicalChokeTakesDeactivatedHyperdriveOrAdmiralsOrderIntoHand() {
        var scn = GetScenario();
        var choke = scn.GetDSCard("choke");
        var hyperdrive = scn.GetDSCard("hyperdrive");
        var order = scn.GetDSCard("order");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToDSHand(choke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(hyperdrive, order, vader);
        scn.DSPlayCard(choke, "into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(order);
        scn.PassAllResponses();
        assertInHand(order);
        assertInZone(Zone.TOP_OF_USED_PILE, choke);
    }

    @Test
    public void PhysicalChokePlacesDeactivatedHyperdriveInUsedPile() {
        var scn = GetScenario();
        var choke = scn.GetDSCard("choke");
        var hyperdrive = scn.GetDSCard("hyperdrive");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(hyperdrive);
        scn.MoveCardsToDSHand(choke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(choke, "Place card in Used Pile");
        scn.DSChooseCard(hyperdrive);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, hyperdrive);
    }

    private VirtualTableScenario VaderBattles(String...opponents) {
        var scn = GetScenario();
        var choke = scn.GetDSCard("choke");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader);
        for (var name : opponents) scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        scn.MoveCardsToDSHand(choke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void PhysicalChokeAddsBattleDestinyAndChokesRebelTrooper() {
        var scn = VaderBattles("trooper", "ric");
        var choke = scn.GetDSCard("choke");
        var trooper = scn.GetLSCard("trooper");
        var ric = scn.GetLSCard("ric");
        var site = scn.GetDSStartingLocation();
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(choke, "choke a Rebel trooper");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper);
        assertAtLocation(site, ric);
    }

    @Test
    public void PhysicalChokeAddsBattleDestinyWithoutRebelTroopers() {
        var scn = VaderBattles("panaka", "ric");
        var choke = scn.GetDSCard("choke");
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(choke, "Add a battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void PhysicalChokeNeedsTwoOpponentsCharactersOfAbilityLessThanFour() {
        var scn = VaderBattles("ric", "luke");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("choke"), "battle destiny"));
    }
}
