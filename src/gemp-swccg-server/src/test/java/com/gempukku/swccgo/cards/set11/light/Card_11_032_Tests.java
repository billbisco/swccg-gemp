package com.gempukku.swccgo.cards.set11.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Either Way, You Win */
public class Card_11_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_32"); // Either Way, You Win
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "3_91"); // Snowtrooper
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
    public void EitherWayYouWinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Either Way, You Win", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EitherWayYouWinOpponentMayChooseThatPlayersActivateForce() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        int darkForce = scn.GetDSForcePileCount();
        int lightForce = scn.GetLSForcePileCount();
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        scn.DSChooseOption("Activate up to 2 Force");
        assertEquals(2, scn.DSGetChoiceMax());
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(4, scn.LSGetChoiceMax());
        scn.LSDecided(4);
        scn.PassAllResponses();
        assertEquals(darkForce + 2, scn.GetDSForcePileCount());
        assertEquals(lightForce + 4, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }

    @Test
    public void EitherWayYouWinOpponentMayChooseThatPlayersRetrieveForce() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToTopOfDSLostPile(vader, trooper);
        scn.MoveCardsToTopOfLSLostPile(luke, han, leia, scn.GetLSFiller(1));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(card);
        scn.PassAllResponses();
        scn.DSChooseOption("Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(2 - 1, scn.GetDSLostPileCount());
        assertEquals(4 - 3 + 1, scn.GetLSLostPileCount()); // the Interrupt itself is lost
    }
}
