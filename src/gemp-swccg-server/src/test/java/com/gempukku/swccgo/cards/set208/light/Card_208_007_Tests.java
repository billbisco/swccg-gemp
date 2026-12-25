package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ilco Munica */
public class Card_208_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_7"); // Ilco Munica
                    put("villager", "204_13"); // Tuanul Villager
                    put("luke", "1_19"); // Luke Skywalker
                    put("graveyard", "204_14"); // Graveyard Of Giants
                    put("shipyard", "204_27"); // Niima Outpost Shipyard
                    put("encampment", "204_29"); // Reys Encampment
                    put("stacked", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("lost", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IlcoMunicaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ilco Munica", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_VII);
            add(Icon.RESISTANCE);
            add(Icon.VIRTUAL_SET_8);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCAVENGER);
        }});
        assertEquals(Species.ABEDNEDO, card.getSpecies());
    }

    @Test
    public void IlcoMunicaMayTakeNonUniqueResistanceCharacterIntoHandWhenDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("villager"), scn.GetLSCard("luke"));
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("into hand")); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("villager"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("villager"));
    }

    private boolean MayRetrieveAfterForceDrain(boolean adjacent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("shipyard"));
        scn.MoveLocationToTable(scn.GetLSCard("encampment"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("graveyard"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("graveyard"), scn.GetLSCard("stacked"));
        scn.MoveCardsToLocation(adjacent ? scn.GetLSCard("encampment") : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("shipyard"), scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("shipyard"));
        while (!(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetLSCard("graveyard")))) {
            if (scn.AwaitingLSForceLossPayment())
                scn.LSPayForceLossFromReserveDeck();
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(scn.GetLSCard("graveyard"));
        scn.PassAllResponses();
        return scn.GetDSCard("lost").getZone() != Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void IlcoMunicaStopsOpponentFromRetrievingForceWithGraveyardOfGiantsAfterForceDrainAtAdjacentSite() {
        assertTrue(MayRetrieveAfterForceDrain(false));
        assertFalse(MayRetrieveAfterForceDrain(true));
    }
}
