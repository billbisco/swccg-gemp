package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_081_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mine", "3_81");
                    put("droid", "1_18");
                    put("speeder", "3_69");
                    put("xwing", "1_146");
                    put("bay", "1_129");
                    put("luke", "1_19");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("perimeter", "3_144");
                    put("ridge", "3_149");
                    put("plains", "3_148");
                }}
        );
    }

    @Test
    public void VehicleMineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mine").getBlueprint();

        assertEquals("Vehicle Mine", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MINE);
        }});
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
    }

    @Test
    public void VehicleMineDeploysAtSameExteriorSiteAsYourMiningDroid() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var droid = scn.GetLSCard("droid");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, droid);
        scn.MoveCardsToLSHand(mine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(mine);
        assertFalse(scn.LSHasCardChoiceAvailable(lsSite));
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dsSite, mine));
    }

    @Test
    public void VehicleMineDoesNotDeployAtInteriorSiteWithMiningDroid() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var droid = scn.GetLSCard("droid");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, droid);
        scn.MoveCardsToLSHand(mine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(mine));
    }

    @Test
    public void VehicleMineDestroysDeployingVehicleWhenDestinyPlusTwoExceedsManeuver() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(dsSite, mine);
        scn.MoveCardsToLSHand(speeder);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(3);
        scn.LSDeployCard(speeder);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, speeder, mine);
    }

    @Test
    public void VehicleMineIsLostWithoutEffectWhenDestinyPlusTwoEqualsManeuver() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(dsSite, mine);
        scn.MoveCardsToLSHand(speeder);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(2);
        scn.LSDeployCard(speeder);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, speeder);
        assertInZone(Zone.TOP_OF_LOST_PILE, mine);
    }

    @Test
    public void VehicleMineDestroysDeployingStarfighterWithDestinyOfFour() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var xwing = scn.GetLSCard("xwing");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.AttachCardsTo(bay, mine);
        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(4);
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, xwing, mine);
    }

    @Test
    public void VehicleMineDoesNotDestroyStarfighterWithDestinyOfThree() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var xwing = scn.GetLSCard("xwing");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.AttachCardsTo(bay, mine);
        scn.MoveCardsToLSHand(xwing);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(3);
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertAtLocation(bay, xwing);
        assertInZone(Zone.TOP_OF_LOST_PILE, mine);
    }

    @Test
    public void VehicleMineExplodesWhenVehicleMovesAcross() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var speeder = scn.GetLSCard("speeder");
        var perimeter = scn.GetDSCard("perimeter");
        var ridge = scn.GetDSCard("ridge");
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(plains);
        scn.AttachCardsTo(ridge, mine);
        scn.MoveCardsToLocation(perimeter, speeder);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(5);
        scn.LSMoveCard(speeder, plains);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, speeder, mine);
    }

    @Test
    public void VehicleMineIgnoresCharacters() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(dsSite, mine);
        scn.MoveCardsToLSHand(luke);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, luke);
        assertTrue(scn.IsAttachedTo(dsSite, mine));
    }
}
