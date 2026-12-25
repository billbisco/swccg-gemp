package com.gempukku.swccgo.cards.set2.dark;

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

public class Card_2_101_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gunship", "1_147");
                    put("cannon", "2_81");
                }},
                new HashMap<>() {{
                    put("r5", "2_101");
                    put("imperialClass", "1_302");
                    put("victory", "2_155");
                    put("carida", "8_156");
                    put("slave", "5_177");
                    put("bossk", "4_92");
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
    public void R5A2ArfiveAytooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("r5").getBlueprint();

        assertEquals("R5-A2 (Arfive-Aytoo)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        return scn.GetDSCard("carida");
    }

    /** One of your starships with the droid aboard, and another without. */
    private VirtualTableScenario GetStarshipScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(GetSystem(scn));
        scn.MoveCardsToLocation(GetSystem(scn), scn.GetDSCard("imperialClass"), scn.GetDSCard("victory"));
        scn.BoardAsPassenger(scn.GetDSCard("imperialClass"), scn.GetDSCard("r5"));
        return scn;
    }

    @Test
    public void R5A2ArfiveAytooAddsOneToPowerOnlyOfStarshipHeIsAboard() {
        var scn = GetStarshipScenario();
        assertEquals(scn.GetDSCard("imperialClass").getBlueprint().getPower() + 1, GetPower(scn, scn.GetDSCard("imperialClass")), scn.epsilon);
        assertEquals(scn.GetDSCard("victory").getBlueprint().getPower(), GetPower(scn, scn.GetDSCard("victory")), scn.epsilon);
    }

    @Test
    public void R5A2ArfiveAytooAddsOneToManeuverOfStarfighterHeIsAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(GetSystem(scn));
        var fighter = scn.GetDSCard("slave");
        scn.MoveCardsToLocation(GetSystem(scn), fighter);
        scn.BoardAsPilot(fighter, scn.GetDSCard("bossk"));
        var query = scn.game().getModifiersQuerying();
        assertEquals(4, query.getManeuver(scn.gameState(), fighter), scn.epsilon);
        scn.BoardAsPassenger(fighter, scn.GetDSCard("r5"));
        assertEquals(4 + 1, query.getManeuver(scn.gameState(), fighter), scn.epsilon);
    }

    private void Ionize(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var cannon = scn.GetLSCard("cannon");
        scn.DSExecuteAdHocEffect(cannon, new IonizeStarshipEffect(new TopLevelGameTextAction(cannon, scn.DS, cannon.getCardId()), starship, cannon, false, true, true));
        scn.PassAllResponses();
        // the other player's chance to act
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.IsIonized(starship));
    }

    @Test
    public void R5A2ArfiveAytooRestoresOnlyStarshipHeIsAboardDuringYourControlPhase() {
        var scn = GetStarshipScenario();
        var starship = scn.GetDSCard("imperialClass");
        var other = scn.GetDSCard("victory");
        if (!scn.DS.equals(scn.GetCurrentPlayer()))
            scn.SkipToDSTurn();
        scn.SkipToPhase(Phase.MOVE);
        scn.MoveCardsToLocation(GetSystem(scn), scn.GetLSCard("gunship"));
        scn.AttachCardsTo(scn.GetLSCard("gunship"), scn.GetLSCard("cannon"));
        Ionize(scn, starship);
        Ionize(scn, other);
        //test1: still damaged in opponent's control phase
        //test2: restored in yours, the other starship is not
        scn.SkipToNextTurn();
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsIonized(starship)); //test1
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.IsIonized(starship)); //test2
        assertTrue(scn.IsIonized(other));
        assertEquals(starship.getBlueprint().getArmor(), scn.GetDefense(starship), scn.epsilon);
    }
}
