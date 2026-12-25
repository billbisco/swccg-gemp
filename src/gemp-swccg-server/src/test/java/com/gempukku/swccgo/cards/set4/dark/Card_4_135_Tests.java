package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_4_135_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("visage", "4_135");
                    put("theatre", "4_161");
                    put("stormtrooper", "1_194");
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
    public void VisageOfTheEmperorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("visage").getBlueprint();

        assertEquals("Visage Of The Emperor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void VisageOfTheEmperorLosesTwoForceToDeployOnHolotheatre() {
        var scn = GetScenario();
        var visage = scn.GetDSCard("visage");
        var theatre = scn.GetDSCard("theatre");
        scn.StartGame();
        scn.MoveLocationToTable(theatre);
        scn.MoveCardsToDSHand(visage);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(visage);
        scn.DSChooseCard(theatre);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(theatre, visage));
        assertEquals(2, scn.GetDSLostPileCount());
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void VisageOfTheEmperorMayNotDeployAtAnotherSite() {
        var scn = GetScenario();
        var visage = scn.GetDSCard("visage");
        scn.StartGame();
        scn.MoveCardsToDSHand(visage);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(visage));
    }

    @Test
    public void VisageOfTheEmperorMakesEachPlayerLoseOneForceAtEndOfEachTurn() {
        var scn = GetScenario();
        var visage = scn.GetDSCard("visage");
        var theatre = scn.GetDSCard("theatre");
        scn.StartGame();
        scn.MoveLocationToTable(theatre);
        scn.AttachCardsTo(theatre, visage);
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
        assertEquals(1, scn.GetDSLostPileCount());

        assertEquals(VirtualTableScenario.LS, scn.GetCurrentPlayer());
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void VisageOfTheEmperorIsCanceledWhenOpponentControlsSite() {
        var scn = GetScenario();
        var visage = scn.GetDSCard("visage");
        var theatre = scn.GetDSCard("theatre");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(theatre);
        scn.AttachCardsTo(theatre, visage);
        scn.MoveCardsToLocation(theatre, trooper, stormtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(theatre, visage));
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.TOP_OF_LOST_PILE, visage);
    }
}
