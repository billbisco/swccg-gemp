package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hope", "4_44");
                    put("yoda", "4_2");
                    put("luke", "1_19");
                    put("jungle", "4_86");
                    put("test1", "4_77");
                    put("levitation", "4_54");
                    put("starshipLevitation", "4_60");
                    put("momaw", "1_20");
                }},
                new HashMap<>(),
                20,
                20,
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
    public void YodasHopeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hope").getBlueprint();

        assertEquals("Yoda's Hope", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private boolean JediTestCompletedByDestinyOfSeven(boolean hopeOnMentor) {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var test1 = scn.GetLSCard("test1");
        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLSHand(test1);
        scn.MoveCardsToLocation(jungle, yoda, luke);
        scn.AttachCardsTo(hopeOnMentor ? yoda : luke, scn.GetLSCard("hope"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(test1);
        scn.LSChooseCard(jungle);
        scn.LSChooseCard(yoda);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(7);
        scn.LSChooseAction("Attempt Jedi Test #1");
        scn.PassAllResponses();
        return test1.getJediTestStatus() == JediTestStatus.COMPLETED;
    }

    @Test
    public void YodasHopeAddsOneToTrainingDestinyWhenOnMentor() {
        //test1: 7 + 1 (Yoda) + ability 4 is not more than 12 with Yoda's Hope on the apprentice; test2: on the mentor it is
        assertFalse(JediTestCompletedByDestinyOfSeven(false)); //test1
        assertTrue(JediTestCompletedByDestinyOfSeven(true)); //test2
    }

    @Test
    public void YodasHopeOnYodaMayBeLostToTakeCardWithLevitationInTitleIntoHand() {
        var scn = GetScenario();
        var hope = scn.GetLSCard("hope");
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var levitation = scn.GetLSCard("levitation");
        var starshipLevitation = scn.GetLSCard("starshipLevitation");
        var lsSite = scn.GetLSStartingLocation();

        //test1: both cards with levitation in the title and no other; test2: Effect lost
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, yoda);
        scn.AttachCardsTo(yoda, hope);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(levitation, starshipLevitation, luke);
        scn.LSUseCardAction(hope);
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(starshipLevitation);
        scn.PassAllResponses();
        assertInHand(starshipLevitation);
        assertInZone(Zone.LOST_PILE, hope); //test2
    }

    @Test
    public void YodasHopeOnAnotherMentorMayNotSearchForLevitation() {
        var scn = GetScenario();
        var hope = scn.GetLSCard("hope");
        var momaw = scn.GetLSCard("momaw");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, momaw);
        scn.AttachCardsTo(momaw, hope);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExpectDecision("ontrol");
        assertFalse(scn.LSCardActionAvailable(hope));
    }
}
