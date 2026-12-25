package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.IonizeStarshipEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r5", "2_15");
                    put("corvette", "1_140");
                    put("tantive", "2_73");
                    put("tatooine", "1_127");
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("gunship", "1_302");
                    put("cannon", "1_318");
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
    public void R5D4ArfiveDefourStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("r5").getBlueprint();

        assertEquals("R5-D4 (Arfive-Defour)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASTROMECH);
        }});
    }

    private float GetPower(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getPower(scn.gameState(), card);
    }

    private PhysicalCardImpl GetSystem(VirtualTableScenario scn) {
        return scn.GetLSCard("tatooine");
    }

    /** One of your starships with the droid aboard, and another without. */
    private VirtualTableScenario GetStarshipScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(GetSystem(scn));
        scn.MoveCardsToLocation(GetSystem(scn), scn.GetLSCard("corvette"), scn.GetLSCard("tantive"));
        scn.BoardAsPassenger(scn.GetLSCard("corvette"), scn.GetLSCard("r5"));
        return scn;
    }

    @Test
    public void R5D4ArfiveDefourAddsOneToPowerOnlyOfStarshipHeIsAboard() {
        var scn = GetStarshipScenario();
        assertEquals(scn.GetLSCard("corvette").getBlueprint().getPower() + 1, GetPower(scn, scn.GetLSCard("corvette")), scn.epsilon);
        assertEquals(scn.GetLSCard("tantive").getBlueprint().getPower(), GetPower(scn, scn.GetLSCard("tantive")), scn.epsilon);
    }

    @Test
    public void R5D4ArfiveDefourAddsOneToManeuverOfStarfighterHeIsAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(GetSystem(scn));
        var fighter = scn.GetLSCard("ywing");
        scn.MoveCardsToLocation(GetSystem(scn), fighter);
        var query = scn.game().getModifiersQuerying();
        assertEquals(3, query.getManeuver(scn.gameState(), fighter), scn.epsilon);
        scn.BoardAsPassenger(fighter, scn.GetLSCard("r5"));
        assertEquals(3 + 1, query.getManeuver(scn.gameState(), fighter), scn.epsilon);
    }

    private void Ionize(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var cannon = scn.GetDSCard("cannon");
        scn.LSExecuteAdHocEffect(cannon, new IonizeStarshipEffect(new TopLevelGameTextAction(cannon, scn.LS, cannon.getCardId()), starship, cannon, false, true, true));
        scn.PassAllResponses();
        // the other player's chance to act
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.IsIonized(starship));
    }

    @Test
    public void R5D4ArfiveDefourRestoresOnlyStarshipHeIsAboardDuringYourControlPhase() {
        var scn = GetStarshipScenario();
        var starship = scn.GetLSCard("corvette");
        var other = scn.GetLSCard("tantive");
        if (!scn.LS.equals(scn.GetCurrentPlayer()))
            scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.MOVE);
        scn.MoveCardsToLocation(GetSystem(scn), scn.GetDSCard("gunship"));
        scn.AttachCardsTo(scn.GetDSCard("gunship"), scn.GetDSCard("cannon"));
        Ionize(scn, starship);
        Ionize(scn, other);
        //test1: still damaged in opponent's control phase
        //test2: restored in yours, the other starship is not
        scn.SkipToNextTurn();
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsIonized(starship)); //test1
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.IsIonized(starship)); //test2
        assertTrue(scn.IsIonized(other));
        assertEquals(starship.getBlueprint().getArmor(), scn.GetDefense(starship), scn.epsilon);
    }
}
