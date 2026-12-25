package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

public class Card_4_131o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("shot", "4_131o");
                    put("mynock", "4_110");
                    put("stormtrooper", "1_194");
                    put("stormtrooper2", "1_194");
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
    public void ShotInTheDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shot").getBlueprint();

        assertEquals("Shot In The Dark", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ShotInTheDarkDrawsTopCardOfReserveDeckForOneForceAsOftenAsYouLike() {
        var scn = GetScenario();
        var shot = scn.GetDSCard("shot");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var stormtrooper2 = scn.GetDSCard("stormtrooper2");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shot);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(stormtrooper2, stormtrooper);
        for (var card : new PhysicalCardImpl[]{stormtrooper, stormtrooper2}) {
            scn.DSUseCardAction(shot);
            scn.PassAllResponses();
            scn.DSPayForceLossFromForcePile();
            scn.PassAllResponses();
            assertInHand(card);
            scn.LSPass();
        }
        assertEquals(2, scn.GetDSLostPileCount());
    }

    private VirtualTableScenario DrawAMynock() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shot"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("mynock"));
        scn.DSUseCardAction(scn.GetDSCard("shot"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromForcePile();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ShotInTheDarkMayDeployADrawnSpaceCreatureForFree() {
        var scn = DrawAMynock();
        int force = scn.GetDSForcePileCount();
        scn.DSChooseYes();
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mynock"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ShotInTheDarkMayDeclineToDeployADrawnSpaceCreature() {
        var scn = DrawAMynock();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("mynock"));
    }
}
