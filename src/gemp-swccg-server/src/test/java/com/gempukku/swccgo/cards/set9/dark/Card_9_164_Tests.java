package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_9_164_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("saber", "9_164");
                    put("pilot", "9_107");
                    put("other", "9_108");
                    put("cannon", "2_158");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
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
    public void Saber3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Saber 3", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SABER_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_INTERCEPTOR);
        }});
    }

    @Test
    public void Saber3IsImmuneToAttritionLessThanThreeOnlyWhenDS1813Piloting() {
        for (String who : new String[]{"pilot", "other"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("saber"));
            scn.BoardAsPilot(scn.GetDSCard("saber"), scn.GetDSCard(who));
            assertEquals(who.equals("pilot") ? 3 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("saber")), scn.epsilon);
        }
    }

    @Test
    public void Saber3CannonsDeployForTwoLessAboard() {
        for (String ship : new String[]{"saber", "tie"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard(ship));
            if (ship.equals("saber"))
                scn.BoardAsPilot(scn.GetDSCard("saber"), scn.GetDSCard("pilot"));
            scn.MoveCardsToDSHand(scn.GetDSCard("cannon"));
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(scn.GetDSCard("cannon"));
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard(ship)))
                scn.DSChooseCard(scn.GetDSCard(ship));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetDSCard(ship), scn.GetDSCard("cannon")));
            assertEquals(force - (ship.equals("saber") ? 0 : 1), scn.GetDSForcePileCount());
        }
    }
}
