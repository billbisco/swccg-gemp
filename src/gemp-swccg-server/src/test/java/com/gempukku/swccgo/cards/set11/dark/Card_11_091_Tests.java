package com.gempukku.swccgo.cards.set11.dark;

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

/** You Swindled Me! */
public class Card_11_091_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "11_91"); // You Swindled Me!
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "3_91"); // Snowtrooper
                    put("tarkin", "1_179"); // Grand Moff Tarkin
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
    public void YouSwindledMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("You Swindled Me!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
    public void YouSwindledMeOpponentMayChooseThatPlayersActivateForce() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.CONTROL);
        int darkForce = scn.GetDSForcePileCount();
        int lightForce = scn.GetLSForcePileCount();
        scn.DSPlayCard(card);
        scn.PassAllResponses();
        scn.LSChooseOption("Activate up to 2 Force");
        assertEquals(2, scn.LSGetChoiceMax());
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertEquals(4, scn.DSGetChoiceMax());
        scn.DSDecided(4);
        scn.PassAllResponses();
        assertEquals(darkForce + 4, scn.GetDSForcePileCount());
        assertEquals(lightForce + 2, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }

    @Test
    public void YouSwindledMeOpponentMayChooseThatPlayersRetrieveForce() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.MoveCardsToTopOfDSLostPile(vader, trooper, tarkin, scn.GetDSFiller(1));
        scn.MoveCardsToTopOfLSLostPile(luke, han);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(card);
        scn.PassAllResponses();
        scn.LSChooseOption("Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(2 - 1, scn.GetLSLostPileCount());
        assertEquals(4 - 3 + 1, scn.GetDSLostPileCount()); // the Interrupt itself is lost
    }
}
